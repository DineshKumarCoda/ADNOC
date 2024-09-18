package com.fertail.istock.activity

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.recyclerview.widget.LinearLayoutManager
import com.fertail.istock.ui.verification.adapter.ApiListAdapter
import com.fertail.istock.databinding.ActivityApiListBinding
import com.fertail.istock.util.CommonUtils

class ApiListActivity : AppCompatActivity() {

    private lateinit var binding:ActivityApiListBinding
    private lateinit var adapter: ApiListAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding=ActivityApiListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        intiView()
    }

    private fun intiView() {
        val items = ArrayList<String>()
        items.add("https://adportsgroup.prosolonline.com/")
        items.add("https://admin.prosolonline.com/")
        items.add("https://acb.prosolonline.com/")
        items.add("https://qcm.prosolonline.com/")
        items.add("http://scm.codasol.net/")
        items.add("https://fewa.prosolonline.com/")
        items.add("https://mdm.prosolonline.com/")

        binding.baseRv.layoutManager = LinearLayoutManager(this)
        adapter = ApiListAdapter(this,items){position->
            CommonUtils.showApiLogout(this@ApiListActivity,items[position])
        }
        binding.baseRv.adapter = adapter
    }
}