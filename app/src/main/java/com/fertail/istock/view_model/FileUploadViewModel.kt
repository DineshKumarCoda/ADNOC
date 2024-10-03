package com.fertail.istock.view_model

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import android.util.Log
import android.webkit.MimeTypeMap
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.fertail.istock.commonApplication.Constant
import com.fertail.istock.commonApplication.iStockApplication
import com.fertail.istock.ui.dataclass.ImageClass
import com.fertail.istock.util.NetworkUtils
import kotlinx.coroutines.*
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import java.io.File
import java.util.Locale


class FileUploadViewModel : ViewModel(), Constant {

    var job: Job? = null
    val exceptionHandler = CoroutineExceptionHandler { coroutineContext, throwable ->
        onError("Exception handled: ${throwable.localizedMessage}")
    }
    val showSuccess = MutableLiveData<String>()
    val showSuccessImageClass = MutableLiveData<ImageClass>()
    val showError = MutableLiveData<String>()
    val showLoading = MutableLiveData<Boolean>()

    val oldurl = "https://dgmdr92vab.execute-api.ap-south-1.amazonaws.com/dev/upload"
    val oldKey = "2WdNu6vMl16CXxpHaK2Av9WB3nU1qcRc52K1T35i"
    val oldDownloadableURL = "https://dwd86npks63nx.cloudfront.net/"

//    val newurl = "https://3sifoxk887.execute-api.ap-south-1.amazonaws.com/dev/upload"
//    val newKey = "bmRZIxWEIWWahPAMF1TC416ghciZc3f3hBf3Rlj0"
//    val newDownloadableURL = "https://d1tmzlpsck2wsh.cloudfront.net/"
//
//    val newurl = "https://w6z8s5dwce.execute-api.me-south-1.amazonaws.com/dev/upload"
//    val newKey = "Pw3IgcUkno9xGTf3VtUBn2Gmi9rKA3Sb7Fh8liIH"
//    val newDownloadableURL = "https://d30f70hjt97rz5.cloudfront.net/"


    // -------------------------- new update for(30.09.2024) -------------------------------

    val newurl="https://58oj0tbv14.execute-api.ap-south-1.amazonaws.com/dev/upload"
    val newKey="hoIyS18C0E4X72fgS9u6S6ErJs6Y5Rnx4IXrDC3c"
    val newDownloadableURL = "https://d1rxli0128c69k.cloudfront.net/"

    val newurl_wcb = "https://i0fxakkk4e.execute-api.ap-south-1.amazonaws.com/dev/upload"
    val newKey_wcb = "2ojFIeiOcG3sZq8jpAPvw5t4IzH7yqtG4Ili126W"
    val newDownloadableURL_wcb = "https://d8j8r4t3hw2xc.cloudfront.net/"

    fun clearallData() {
        val imagedata = ImageClass()
        imagedata.isNeedUpload = "No"
        showSuccessImageClass.value = imagedata
    }

    fun uploadFile(fileName: String, file: File) {
        if (NetworkUtils.isConnected(iStockApplication.appController!!)) {
            showLoading.value = true
            job = CoroutineScope(Dispatchers.IO + exceptionHandler).launch {

                val client = OkHttpClient().newBuilder().build()
                val type = when (file.extension.lowercase(Locale.US)) {
                    "mp4" -> "video/mp4"
                    "3gp" -> "audio/3gp"
                    else -> "image/jpeg" // Default to image if not mp4 or 3gp
                }

                Log.e("TAG", "uploadFile ==>> file-name: $fileName")
                Log.e("TAG", "uploadFile ==>> type: $type")
                getURL()

                val mediaType: MediaType? = type.toMediaTypeOrNull()
                val body: RequestBody = RequestBody.create(mediaType, file)
                val request: Request = Request.Builder()
                    .url(getURL())
                    .method("POST", body)
                    .addHeader("file-name", fileName)
                    .addHeader("x-api-key", getKey())
                    .addHeader("Content-Type", type)
                    .build()
                val response: Response = client.newCall(request).execute()

                if (response.isSuccessful) {
                    showSuccess.postValue(getDownloadUrl() + fileName)
                } else {
                    showError.postValue("File upload failed, please try again later")
                }

                showLoading.postValue(false)
                Log.e("TAG", "uploadFile ==>> uploadFile: " + response.body)

            }

        } else {
            onError("Error : $check_connection_for_upload ")
        }
    }


    private fun getURL(): String {

        Log.e("TAG", "getURL: ==>>>"+ if (iStockApplication.isWCBURL) {newurl_wcb}else{newurl})
        return  if (iStockApplication.isWCBURL) {newurl_wcb}else{newurl}
    }

    fun uploadFile(imageData: ImageClass) {
        val file = File(imageData.url!!)
        val fileName = file.name

        // Determine the media type based on file extension
        val mediaType: MediaType = when {
            fileName.endsWith(".mp4") -> "video/mp4".toMediaTypeOrNull()!!
            fileName.endsWith(".jpg") || fileName.endsWith(".jpeg") -> "image/jpeg".toMediaTypeOrNull()!!
            fileName.endsWith(".png") -> "image/png".toMediaTypeOrNull()!!
            fileName.endsWith(".3gp", ignoreCase = true) -> "audio/3gp".toMediaTypeOrNull()!!
            else -> throw IllegalArgumentException("Unsupported file type")
        }

        if (NetworkUtils.isConnected(iStockApplication.appController!!)) {
            showLoading.value = true
            job = CoroutineScope(Dispatchers.IO + exceptionHandler).launch {

                val client = OkHttpClient.Builder().build()

                Log.e("TAG", "okhttp uploadFile ==>> file-name: $fileName")
                Log.e("TAG", "okhttp uploadFile ==>> type: ${mediaType.toString()}")
                getURL()

                val body: RequestBody = RequestBody.create(mediaType, file)
                val request: Request = Request.Builder()
                    .url(getURL())
                    .method("POST", body)
                    .addHeader("file-name", fileName)
                    .addHeader("x-api-key", getKey())
                    .addHeader("Content-Type", mediaType.toString())
                    .build()
                val response: Response = client.newCall(request).execute()

                if (response.isSuccessful) {
                    imageData.url = getDownloadUrl() + fileName
                    showSuccessImageClass.postValue(imageData)
                    Log.e("TAG", "okhttp uploadFile ==>> uploadFile: " + response.body?.string())
                } else {
                    showError.postValue("File upload failed, please try again later")
                    Log.e("TAG", "okhttp uploadFile ==>> uploadFile: please try again later")
                }

                showLoading.postValue(false)
            }

        } else {
            onError("Error : $check_connection_for_upload ")
        }
    }


    private fun getDownloadUrl(): String {
        return if (iStockApplication.isWCBURL) {newDownloadableURL_wcb } else {newDownloadableURL}
    }

    private fun getKey(): String {

        return if (iStockApplication.isWCBURL) {newKey_wcb} else {newKey}
    }


    fun getMimeType(file: File?, context: Context): String? {
        val uri: Uri = Uri.fromFile(file)
        val cR: ContentResolver = context.getContentResolver()
        val mime = MimeTypeMap.getSingleton()
        return mime.getExtensionFromMimeType(cR.getType(uri))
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