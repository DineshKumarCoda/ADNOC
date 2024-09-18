package com.fertail.istock.ui.verification

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.fertail.istock.commonApplication.Constant
import com.fertail.istock.R
import com.fertail.istock.databinding.ItemReportBinding
import com.fertail.istock.model.PVData
import com.fertail.istock.ui.ReportClickListener


class VerificationReportLatestAdapter(private val mList: ArrayList<PVData>, private val listener: ReportClickListener, ) :
    RecyclerView.Adapter<VerificationReportLatestAdapter.ViewHolder>(), Constant {

    private var checkedPosition: Int = RecyclerView.NO_POSITION
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemReportBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        with(holder) {
            with(mList[position]) {
                binding.oldTagText.text = this.fixedAssetNo
                binding.ideqpno.text = this.assetNo
                binding.oldTagNoValue.text = this.oldTagNo
                binding.idDescriptionContent.text = this.equipmentDesc
                binding.serialNoTxt!!.text=this.serialNo

                if (this.rework?.equals("PV") == true){
                    binding.baseCardview.setCardBackgroundColor(Color.parseColor("#3BF82F2F"))
                }else{
                    binding.baseCardview.setCardBackgroundColor(Color.parseColor("#FFFFFF"))
                }

                binding.baseCardview.setOnClickListener {
                    val itemselected = mList[position]
                    itemselected.action = ""
                    listener.itemClicked(itemselected)
                }

                if (position == checkedPosition) {
                    binding.checkbox.setBackgroundResource(R.drawable.select_icon)
                } else {
                    binding.checkbox.setBackgroundResource(R.drawable.ic_check_box)
                }


                binding.checkbox.setOnClickListener {
                    if (position == checkedPosition) {
                        checkedPosition = RecyclerView.NO_POSITION
                    } else {
                        notifyItemChanged(checkedPosition)
                        checkedPosition = position
                        val itemselected = mList[position]
                        itemselected.action = "Not Available"
                        listener.itemClicked(itemselected)
                    }
                    notifyItemChanged(checkedPosition)
                    notifyDataSetChanged()
                }
            }
        }
    }

    override fun getItemCount(): Int {
        return mList.size
    }

    inner class ViewHolder(val binding: ItemReportBinding) : RecyclerView.ViewHolder(binding.root)

    fun updateList(data: ArrayList<PVData>) {
        mList.clear()
        mList.addAll(data)
        notifyDataSetChanged()
    }

}
