package com.fertail.istock.ui.bottomsheet

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import com.fertail.istock.activity.ItemSelectedForNoune
import com.fertail.istock.commonApplication.Constant
import com.fertail.istock.databinding.BottomSheetFunctionalBinding
import com.fertail.istock.ui.verification.adapter.StatusAdapter
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ChooseSiteBottomSheetNew(private val statuses: List<String>,var type:String,var param: ItemSelectedForNoune) : BottomSheetDialogFragment(),
    Constant {

    private var _binding: BottomSheetFunctionalBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: StatusAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?): View {
        _binding = BottomSheetFunctionalBinding.inflate(inflater, container, false)

        binding.progressbar.visibility = View.VISIBLE
        binding.idSearch.visibility = View.VISIBLE

       if(type=="physical"){
            binding.idTitle.text = "Choose Material Condition"
        }else if(type=="remark"){
           binding.idTitle.text = "Choose Remark Status"
       }else if(type=="vendorType"){
           binding.idTitle.text = "Choose Type"
       }else if(type=="vendorFlag"){
           binding.idTitle.text = "Choose Reference Flag"
       }else if(type=="DesRemark"){
           binding.idTitle.text = "Choose Description Remark"
       }else if(type=="Barcode"){
           binding.idTitle.text = "Choose Barcode Status"
       }else if(type=="packing"){
           binding.idTitle.text = "Choose Packaging Condition"
       }else if(type=="currentStorage"){
           binding.idTitle.text = "Choose Current Storage Location"
       }else if(type=="recStorage"){
           binding.idTitle.text = "Choose Rec.Storage Location"
       }
        initRecyclerView()

        return binding.root
    }
    private fun initRecyclerView() {
        binding.helpRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.progressbar.visibility = View.GONE
        adapter= StatusAdapter(statuses.toMutableList(),param,type)
        binding.helpRecyclerView.adapter =adapter

        binding.idSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}

            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {}

            override fun afterTextChanged(textString: Editable?) {
                val searchText = textString.toString()
                filterList(searchText)
            }

        })

    }

    private fun filterList(searchText: String) {
        if (searchText.isEmpty()) {
            adapter.updateList(statuses)
        } else {
            // Filter the list based on the search text
            val filtered = statuses.filter {
                it.contains(searchText, ignoreCase = true)
            }
            adapter.updateList(filtered)
        }
    }

}


