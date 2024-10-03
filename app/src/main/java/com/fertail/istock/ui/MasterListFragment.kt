package com.fertail.istock.ui

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.fertail.istock.activity.DashboardActivity
import com.fertail.istock.ui.verification.adapter.MasterAttributeAdapter
import com.fertail.istock.ui.verification.adapter.MasterDataAdapter
import com.fertail.istock.R
import com.fertail.istock.databinding.ActivityStockMasterBinding
import com.fertail.istock.model.AttributesItem
import com.fertail.istock.util.CommonUtils
import com.fertail.istock.view_model.GetNounViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import java.util.ArrayList

@AndroidEntryPoint
class MasterListFragment:Fragment() {

    private var _binding:ActivityStockMasterBinding?=null
    private val binding get() = _binding!!
    private val getNounViewModel: GetNounViewModel by viewModels()
    private lateinit var masterDataAdapter: MasterDataAdapter
    private lateinit var masterAttributeAdapter: MasterAttributeAdapter
    val tempList: ArrayList<AttributesItem> = ArrayList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {

        _binding=ActivityStockMasterBinding.inflate(inflater,container,false)
        initToolbar()
        return binding.root
    }

    private fun initToolbar() {
        binding.toolbarVerification.btnMenu.visibility=View.GONE
        binding.toolbarVerification.btnBack.visibility=View.VISIBLE
        binding.toolbarVerification.toolbarTitle.visibility=View.VISIBLE
        binding.toolbarVerification.toolbarTitle.text="MasterDataList"

        binding.toolbarVerification.btnBack.setOnClickListener {
            (activity as DashboardActivity?)?.backClicked()

        }

        binding.idSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                getNounViewModel.setQueryText(s.toString())

            }
        })
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        EventBus.getDefault().register(this)

        setupRecyclerView()

        lifecycleScope.launch {
            getNounViewModel.getAllDictionary().collectLatest { nounList ->
                masterDataAdapter.submitList(nounList)
                if (nounList.isEmpty()) {
                    getNounViewModel.getDictionary()
                }
            }
        }
    }

    private fun setupRecyclerView() {
        masterDataAdapter = MasterDataAdapter(requireContext()){position ->
            tempList.clear()
            getNounViewModel.getModifier(position ?: "").let {
                it.let { it ->
                    it.forEach {
                        val test = tempList.filter { s -> (s.modifier.equals(it.modifier)) }
                        if (test.isEmpty()) {
                            tempList.add(it)
                            adapterAttribute(tempList)
                        }
                    }

                }
            }

        }
        binding.rvNonList.layoutManager = LinearLayoutManager(requireContext())
        binding.rvNonList.adapter = masterDataAdapter
    }

    private fun adapterAttribute(tempListNew: ArrayList<AttributesItem>) {
        binding.rvModifierList.layoutManager=LinearLayoutManager(requireContext())
        masterAttributeAdapter= MasterAttributeAdapter(requireContext(),tempListNew)
        binding.rvModifierList.adapter=masterAttributeAdapter
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onNetworkChangeEvent(event: String) {
        if (event=="true") {
            binding.toolbarVerification.selectIv!!.setImageResource(R.drawable.select_icon)
            binding.toolbarVerification.btnRefresh.visibility=View.VISIBLE
            Toast.makeText(requireContext(),"You are online!", Toast.LENGTH_SHORT).show()
        } else {
            binding.toolbarVerification.btnRefresh.visibility=View.GONE
            binding.toolbarVerification.selectIv!!.setImageResource(R.drawable.non_select_icon)
            Toast.makeText(requireContext(),"You are offline!", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        EventBus.getDefault().unregister(this)

    }

    override fun onResume() {
        super.onResume()
        if(CommonUtils.isConnectedToInternet(requireContext())){
            binding.toolbarVerification.btnRefresh.visibility=View.VISIBLE
            binding.toolbarVerification.selectIv!!.setImageResource(R.drawable.select_icon)
        }else{
            binding.toolbarVerification.btnRefresh.visibility=View.GONE
            binding.toolbarVerification.selectIv!!.setImageResource(R.drawable.non_select_icon)
        }
    }

}