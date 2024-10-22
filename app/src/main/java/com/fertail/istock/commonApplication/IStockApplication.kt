package com.fertail.istock.commonApplication

import android.app.Application
import android.content.BroadcastReceiver
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.util.Log
import com.fertail.istock.database.BOMListModel
import com.fertail.istock.database.PVDataCompletedModel
import com.fertail.istock.database.PVDataModel
import com.fertail.istock.internetChecking.NetworkCallBack
import com.fertail.istock.internetChecking.NetworkChangeReceiver
import com.fertail.istock.model.BOMModel
import com.fertail.istock.model.PVData
import com.google.gson.Gson
import dagger.hilt.android.HiltAndroidApp
import org.greenrobot.eventbus.EventBus
import java.io.File


@HiltAndroidApp
class iStockApplication : Application() {
    private lateinit var mBroadcastReceiver: BroadcastReceiver
    companion object {
        var appController: iStockApplication? = null
        lateinit var bOMListModel: BOMListModel
        lateinit var pvDataModel: PVDataModel
        lateinit var pvDataCompletedModel: PVDataCompletedModel
        lateinit var appPreference: AppPreference
        val isWCBURL: Boolean = false // false == acb ||true == wcb


        fun updateBOMList(data: ArrayList<PVData>): ArrayList<PVData> {
            val tempListRecreation = ArrayList<PVData>()
            tempListRecreation.addAll(bOMListModel.data)
            tempListRecreation.addAll(pvDataCompletedModel.data)

            for (item in data) {
                val newItem: List<PVData> = tempListRecreation.filter { s -> s.sapcode == item.sapcode }
                if (newItem.isEmpty()) {
                    bOMListModel.data.add(item)
                }
            }

            val gson = Gson()
            val json = gson.toJson(bOMListModel.data)
            appPreference.KEY_BOM_List = json
            bOMListModel = BOMListModel(getInstance())

            return bOMListModel.data
        }


        fun updatePVData(data: ArrayList<PVData>): ArrayList<PVData> {
            val tempList = ArrayList<PVData>()
            tempList.addAll(pvDataModel.data)
            tempList.addAll(pvDataCompletedModel.data)

            for (item in data){
                if (item.noun == null && item.modifier == null){
                    if (item.characteristics != null && item.characteristics.isNotEmpty()){
                        item.characteristics.clear()
                    }
                }
            }

            for (item in data) {
                val newItem: List<PVData> = tempList.filter { s -> s.itemcode == item.itemcode }
                if (newItem.isEmpty()) {
                    pvDataModel.data.add(item)
                }
            }

            val gson = Gson()
            val json = gson.toJson(pvDataModel.data)
            appPreference.KEY_PVData = json
            pvDataModel = PVDataModel(getInstance())

            return pvDataModel.data
        }


        fun saveData(data: ArrayList<PVData>) {
            val gson = Gson()
            val json = gson.toJson(data)
            appPreference.KEY_PVData = json
            pvDataModel = PVDataModel(getInstance())

        }

        fun saveReAssign(data: ArrayList<PVData>){
            val gson = Gson()
            val json = gson.toJson(data)
            appPreference.KEY_BOM_List = json
            bOMListModel = BOMListModel(getInstance())
        }


        fun saveNonCompletedItem(data: PVData){
            var pos = -1
            for (i in 0 until pvDataModel.data.size) {
                if (pvDataModel.data[i].itemcode == data.itemcode) {
                    pos = i
                    break
                }
            }
            if (pos != -1) {
                pvDataModel.data[pos] = data
                val gson = Gson()
                val json = gson.toJson(pvDataModel.data)
                appPreference.KEY_PVData = json
                pvDataModel = PVDataModel(getInstance())
            }
        }

        fun saveCompletedItem(data: PVData) {
            var pos = -1
            for (i in 0 until pvDataCompletedModel.data.size) {
                if (pvDataCompletedModel.data[i].itemcode == data.itemcode) {
                    pos = i
                    break
                }
            }

            if (pos == -1) {
                pvDataCompletedModel.data.add(data)
            } else {
                pvDataCompletedModel.data[pos] = data
            }

            val gson = Gson()
            val json = gson.toJson(pvDataCompletedModel.data)
            appPreference.KEY_PVData_Completed_Item = json
            pvDataCompletedModel = PVDataCompletedModel(getInstance())

        }

        fun removeCompletedItem(data: PVData) {
            for (i in 0 until pvDataCompletedModel.data.size) {
                if (pvDataCompletedModel.data[i].itemcode == data.itemcode) {
                    pvDataCompletedModel.data.removeAt(i)
                    break
                }
            }

            val gson = Gson()
            val json = gson.toJson(pvDataCompletedModel.data)
            appPreference.KEY_PVData_Completed_Item = json
            pvDataCompletedModel = PVDataCompletedModel(getInstance())

        }
        @Synchronized
        fun getInstance(): iStockApplication {
            return appController!!
        }
    }

    override fun onCreate() {
        super.onCreate()
        appController = this
        appPreference = AppPreference(this)
        pvDataModel = PVDataModel(this)
        pvDataCompletedModel = PVDataCompletedModel(this)
        bOMListModel = BOMListModel(this)



        mBroadcastReceiver = NetworkChangeReceiver(
            object : NetworkCallBack {
                override fun onReceive(isInernetPresent: Boolean) {
                    if (isInernetPresent) {
                        EventBus.getDefault().post("true")
                    } else {
                        EventBus.getDefault().post("false")
                    }
                }
            })

        registerReceiver(mBroadcastReceiver, IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION))
        
    }
}