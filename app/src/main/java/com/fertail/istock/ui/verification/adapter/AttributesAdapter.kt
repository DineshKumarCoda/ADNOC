package com.fertail.istock.ui.verification.adapter

import android.annotation.SuppressLint
import android.graphics.Color
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.fertail.istock.activity.VerificationDetailsMobileActivity
import com.fertail.istock.activity.VerificationDetailsNewActivity
import com.fertail.istock.databinding.ItemAttributeBinding
import com.fertail.istock.model.AttributesItem


class AttributesAdapter(
    private val mList: List<AttributesItem>,
    val action: String
) :
    RecyclerView.Adapter<AttributesAdapter.ViewHolder>() {

    private val colors = listOf(
        Color.parseColor("#3BA6A6A6"), // Yellow
        Color.parseColor("#FFFFFFFF"), // Blue
    )

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemAttributeBinding.inflate(LayoutInflater.from(parent.context), parent, false)

        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, @SuppressLint("RecyclerView") position: Int) {
        with(holder) {
            with(mList[position]) {
                binding.lefttext.text = this.characteristic
                binding.rigttext.text = this.definition
                binding.rigttextvalue.setText(this.newValues)

                holder.binding.parentLayout.setBackgroundColor(colors[position % colors.size])


                binding.rigttextvalue.addTextChangedListener(object : TextWatcher {
                    override fun afterTextChanged(s: Editable?) {
                    }
                    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                    }
                    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                        if (action.equals("mobile")){
                            VerificationDetailsMobileActivity.mPVData.characteristics!![position].newValues =  s.toString()
                        }else{
                            VerificationDetailsNewActivity.mPVData.characteristics!![position].newValues =  s.toString()
                        }
                    }
                })
            }
        }
    }

    override fun getItemCount(): Int {
        return mList.size
    }

    inner class ViewHolder(val binding: ItemAttributeBinding) : RecyclerView.ViewHolder(binding.root)
}
