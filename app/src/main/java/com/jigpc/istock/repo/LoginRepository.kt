package com.jigpc.istock.repo

import com.jigpc.istock.commonApplication.BaseUseCase
import com.jigpc.istock.api.iStockApi
import com.jigpc.istock.model.LoginResponse
import io.reactivex.Observable
import javax.inject.Inject
import kotlin.collections.HashMap

class LoginRepository @Inject constructor(private val iStockApi: iStockApi): BaseUseCase<LoginResponse>() {
//
//    fun login(data: LoginRequest): Observable<LoginResponse> {
////        return iS/ockApi.login(data)
//    }

    override fun createObservable(data: HashMap<String, Any>?): Observable<LoginResponse> {
        TODO("Not yet implemented")
    }
}