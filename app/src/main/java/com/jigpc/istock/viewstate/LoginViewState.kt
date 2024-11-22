package com.jigpc.istock.viewstate

import com.jigpc.istock.model.LoginResponse

interface LoginViewState {

    fun showLoading()
    fun showSuccess(dlResponse: LoginResponse)
    fun showError(errorMsg: String)
}