package com.jigpc.istock.ui

import com.jigpc.istock.model.PVData

interface ReportClickListener {
    fun itemClicked(data : PVData)
}