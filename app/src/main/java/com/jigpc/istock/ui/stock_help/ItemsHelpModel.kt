package com.jigpc.istock.ui.stock_help

data class ItemsHelpModel (
    val helpTitle: String,
    val helpDiscription: String,
    var showDiscription: Boolean? = false
    )