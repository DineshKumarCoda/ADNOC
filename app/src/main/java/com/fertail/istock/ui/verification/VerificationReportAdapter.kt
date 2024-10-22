package com.fertail.istock.ui.verification

import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.fertail.istock.commonApplication.Constant
import com.fertail.istock.databinding.ItemReportNewBinding
import com.fertail.istock.model.PVData
import com.fertail.istock.ui.ReportClickListener



class VerificationReportAdapter(
    private val mList:ArrayList<PVData>,
    private val listener: ReportClickListener, ) :
    RecyclerView.Adapter<VerificationReportAdapter.ViewHolder>(), Constant {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemReportNewBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        with(holder) {
            with(mList[position]) {
                binding.oldTagText.text = this.sapcode
                if (this.dataCollection!!.isNotEmpty()){
                    binding.oldTagNoValue.text = this.dataCollection[0].observation
                }
                if (pvStatus!=null){
                    binding.oldTagNoDiscription.text ="Status : "+ this.pvStatus
                    Log.e("PVstatus",this.pvStatus!!)
                }
                binding.idDescriptionContent.text = this.materialDesc

                binding.baseCardview.setOnClickListener {
                    val itemselected = mList[position]
                    listener.itemClicked(itemselected)
                }

                binding.conatner4.setOnClickListener {
                    val itemselected = mList[position]
                    listener.itemClicked(itemselected)
                }
            }
        }
    }

    fun addItems(newItems: ArrayList<PVData>) {
        val startIndex = mList.size
        mList.addAll(newItems) // Append new items to the existing ArrayList
        notifyItemRangeInserted(startIndex, newItems.size) // Notify the adapter of the changes
    }

    override fun getItemCount(): Int {
        return mList.size
    }

    inner class ViewHolder(val binding: ItemReportNewBinding) : RecyclerView.ViewHolder(binding.root)

}
