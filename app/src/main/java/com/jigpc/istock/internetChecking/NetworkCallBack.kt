package com.jigpc.istock.internetChecking

interface NetworkCallBack {
    fun onReceive(isInternetPresent: Boolean)
}