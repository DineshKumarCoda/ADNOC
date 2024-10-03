package com.fertail.istock.view_model

import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.cachedIn
import com.fertail.istock.api.iStockService
import com.fertail.istock.commonApplication.Constant
import com.fertail.istock.commonApplication.iStockApplication
import com.fertail.istock.database.ProjectDeo
import com.fertail.istock.model.AssetBuilding
import com.fertail.istock.model.AssetCondition
import com.fertail.istock.model.AssetImages
import com.fertail.istock.model.GIS
import com.fertail.istock.model.PVData
import com.fertail.istock.model.PVuser
import com.fertail.istock.model.UserDetailsResponse
import com.fertail.istock.ui.verification.adapter.MyPagingSource
import com.fertail.istock.ui.verification.adapter.MyPvDataSource
import com.fertail.istock.util.NetworkUtils
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import java.util.Random
import javax.inject.Inject

@HiltViewModel
class PVDataViewModel @Inject constructor(private val database : ProjectDeo) : ViewModel(), Constant {

    val mIStockService = iStockService().getUsersService()

    var job: Job? = null
    val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        onError("Exception handled: ${throwable.localizedMessage}")
    }
    val showSuccess = MutableLiveData<ArrayList<PVData>>()
    val reSuccess = MutableLiveData<ArrayList<PVData>>()
    val getCurrentLocSuccess = MutableLiveData<ArrayList<PVData>>()
    val showError = MutableLiveData<String?>()
    val showLoading = MutableLiveData<Boolean>()

    fun getCurrentLoc() {
        if (NetworkUtils.isConnected(iStockApplication.appController!!))  {
            showLoading.value = true
            job = CoroutineScope(Dispatchers.IO + exceptionHandler).launch {
                val response = mIStockService.getCurrentLoc(iStockApplication.appPreference.KEY_USER_NAME)
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        val gson = Gson()
                        iStockApplication.appPreference.KEY_PVData_master = gson.toJson(response.body())
                        getCurrentLocSuccess.value = response.body()
                        showLoading.value = false
                    } else {
                        onError("Error : ${response.message()}")
                    }
                }
            }
        }else {
            showLoading.value = true
            if ( iStockApplication.appPreference.KEY_PVData_master.equals("")){
                onError("Error : $check_connection_for_download")
            }else {
                val gson = Gson()
                val myType = object : TypeToken<ArrayList<PVData>>() {}.type
                try {
                    val pvDataList: ArrayList<PVData> = gson.fromJson(iStockApplication.appPreference.KEY_PVData_master, myType)
                    getCurrentLocSuccess.value = pvDataList
                }catch (e:Exception){
                    onError("Error in parsing offline data: ${e.message}")
                }
            }
            showLoading.value = false
        }
    }


    fun getReItems(){
        iStockApplication.bOMListModel.data.let {
            if (it.isEmpty()) {
                reAssignPvData()
            }else {
                reSuccess.value = it
            }
        }
    }


    fun reAssignPvData(){
        showLoading.value = true
            job = CoroutineScope(Dispatchers.IO + exceptionHandler).launch {
                val response = mIStockService.getReAssignData(iStockApplication.appPreference.KEY_USER_NAME)
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        response.body()?.let {
                            iStockApplication.updateBOMList(it).let{
                                reSuccess.value = it
                            }
                        }
                        showLoading.value = false
                    } else {
                        onError("Error : ${response.message()}")
                    }

                }
            }
    }


    private fun onError(message: String) {
        showError.postValue(message)
        showLoading.postValue(false)
    }

    override fun onCleared() {
        super.onCleared()
        job?.cancel()
    }

}