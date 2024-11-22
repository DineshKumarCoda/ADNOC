package com.jigpc.istock.activity

import android.os.Bundle
import android.os.PersistableBundle
import androidx.appcompat.app.AppCompatActivity
import com.jigpc.istock.commonApplication.Constant

public open class BaseActivity : AppCompatActivity(), Constant {

    override fun onCreate(savedInstanceState: Bundle?, persistentState: PersistableBundle?) {
        super.onCreate(savedInstanceState, persistentState)
    }
}