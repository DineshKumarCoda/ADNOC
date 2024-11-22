package com.jigpc.istock.view_model

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.cachedIn
import com.jigpc.istock.api.iStockService
import com.jigpc.istock.commonApplication.Constant
import com.jigpc.istock.commonApplication.iStockApplication
import com.jigpc.istock.database.ProjectDeo
import com.jigpc.istock.model.PVData
import com.jigpc.istock.ui.verification.adapter.MyPvDataSource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class PVDataPagingViewModel @Inject constructor(private val database: ProjectDeo) : ViewModel(),
    Constant {

    val mIStockService = iStockService().getUsersService()
    val showSuccess = MutableLiveData<ArrayList<PVData>>()
    val showError = MutableLiveData<String?>()
    val showLoading = MutableLiveData<Int>()

    val dataSize = 10000
    var page = 0
    var maxPageSize = 13  // 1,25,000 / 10000 = 12.5

    fun getAllPvData(): Flow<List<PVData>> {
        return database.getAllPvData()
    }
    private val _queryTxt = MutableStateFlow("")

    fun setQueryText(query: String) {
        _queryTxt.value = query
    }

    val data = _queryTxt
        .debounce(300)
        .flatMapLatest { query ->
            Pager(
                PagingConfig(
                    pageSize = 100,
                    enablePlaceholders = false,
                    initialLoadSize = 100)) {
                MyPvDataSource(database, query)  // Pass the query to PagingSource
            }.flow.cachedIn(viewModelScope)
        }


    fun updatePVDataFields(mPVData: PVData) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                database.updatePVData(mPVData)
                val updatedItem = database.getPvDataById(mPVData.idNew)
                Log.d("Update Check", "Updated Item: $updatedItem")
                Log.d("UpdatePVDataFields", " : ${mPVData.idNew}")
                _queryTxt.value = _queryTxt.value
            } catch (e: Exception) {
                onError("Failed to update item ${mPVData.idNew}: ${e.message}")
            }
        }
    }

    fun getPVDataFromServer() {
        CoroutineScope(Dispatchers.IO).launch {
            withContext(Dispatchers.Main) {
                showLoading.value = 100 * page / maxPageSize
            }
            try {
                while (true) {
                    if (maxPageSize < (page +1)) {
                        break
                    }
                    val response = mIStockService.getPVData(page+1, dataSize)
                    if (response.isSuccessful) {
                        val data = response.body()
                        if (data != null ) {
                            database.insertAllPvData(data)
                            page++
                            withContext(Dispatchers.Main) {
                                showLoading.value = 100 * page / maxPageSize
                            }
                            val count = database.getPVDataCount()
                            Log.d("DatabaseInsert", "Total items in DB: $count")
                            iStockApplication.appPreference.KEY_PVData_Count =count
                        } else {
                            withContext(Dispatchers.Main) {
                                onError("Download Failed")
                            }
                            break
                        }

                    } else {
                        withContext(Dispatchers.Main) {
                            onError(response.errorBody().toString())
                        }
                        break
                    }
                }

            }catch (e:Exception){
                withContext(Dispatchers.Main) {
                    onError("An error occurred: ${e.message}")
                }
            }

        }

    }
    private fun onError(message: String) {
        showError.postValue(message)
        showLoading.postValue(-1)
    }

}