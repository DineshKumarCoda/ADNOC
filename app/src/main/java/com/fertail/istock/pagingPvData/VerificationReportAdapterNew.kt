package com.fertail.istock.pagingPvData

import androidx.paging.PagingDataAdapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.fertail.istock.commonApplication.Constant
import com.fertail.istock.databinding.ItemReportNewBinding
import com.fertail.istock.model.PVData
import com.fertail.istock.ui.ReportClickListener

class VerificationReportAdapterNew(
    private val listener: ReportClickListener
) : PagingDataAdapter<PVData, VerificationReportAdapterNew.ViewHolder>(PVDataDiffCallback()), Constant {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemReportNewBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = getItem(position) // Use getItem to retrieve the current item
        if (item != null) {
            holder.bind(item) // Bind the item if it's not null
        }
    }
    inner class ViewHolder(val binding: ItemReportNewBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(data: PVData) {
            binding.oldTagText.text = data.sapcode
            val observation = data.dataCollection?.firstOrNull()?.observation
            binding.oldTagNoValue.text = observation ?: "No observations available"
            binding.legacyCodeValue.text = data.storageLocationNew
            binding.idDescriptionContent.text = data.materialDesc

            // Set click listeners
            binding.baseCardview.setOnClickListener {
                listener.itemClicked(data)
            }

            binding.conatner4.setOnClickListener {
                listener.itemClicked(data)
            }
        }
    }

    // DiffUtil callback for efficient updates
    class PVDataDiffCallback : DiffUtil.ItemCallback<PVData>() {
        override fun areItemsTheSame(oldItem: PVData, newItem: PVData): Boolean {
            return oldItem.id == newItem.id // Change `id` to your unique identifier
        }

        override fun areContentsTheSame(oldItem: PVData, newItem: PVData): Boolean {
            return oldItem == newItem // Check for equality
        }
    }
}
