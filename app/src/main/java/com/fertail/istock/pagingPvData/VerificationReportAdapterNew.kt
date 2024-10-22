package com.fertail.istock.pagingPvData

import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import androidx.paging.PagingDataAdapter
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.fertail.istock.R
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
            binding.oldTagNoValue.text = observation ?: ""

            val statusText = "Status : ${data.pvStatus}"
            val spannable = SpannableString(statusText)
            if (data.pvStatus!!.isNotEmpty()) {
                val startIndex = statusText.indexOf(data.pvStatus!!)
                val endIndex = startIndex + data.pvStatus!!.length

                val color = when (data.pvStatus) {
                    "Completed" -> ContextCompat.getColor(binding.root.context, R.color.dark_green)  // Red for Completed
                    "Pending" -> ContextCompat.getColor(binding.root.context, R.color.text_red)  // Green for Pending
                    else -> ContextCompat.getColor(binding.root.context, R.color.black_color)  // Default color if needed
                }

                val colorSpan = ForegroundColorSpan(color)
                spannable.setSpan(colorSpan, startIndex, endIndex, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            }

//            binding.oldTagNoDiscription.text ="Status : "+ data.pvStatus
            binding.oldTagNoDiscription.text = spannable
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
