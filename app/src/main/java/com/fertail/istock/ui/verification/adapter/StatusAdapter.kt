package com.fertail.istock.ui.verification.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.fertail.istock.R
import com.fertail.istock.activity.ItemSelectedForNoune
import com.gun0912.tedpermission.provider.TedPermissionProvider.context

class StatusAdapter(
    private val statuses: MutableList<String>,
    private val itemSelectedCallback: ItemSelectedForNoune,val type:String) : RecyclerView.Adapter<StatusAdapter.StatusViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StatusViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_functional, parent, false)
        return StatusViewHolder(view)
    }

    override fun onBindViewHolder(holder: StatusViewHolder, position: Int) {
        holder.bind(statuses[position])
        if (type == "remark" || type=="DesRemark") {
            if (position == 0) {
                holder.text.setBackgroundColor(ContextCompat.getColor(context, R.color.green))
            } else if (position == itemCount - 1) {
                holder.text.setBackgroundColor(ContextCompat.getColor(context, R.color.text_red)) // Change to the color you want for the last item
            }
        }
        if (type=="physical" || type=="packing"){
            if (position == 0) {
                holder.text.setBackgroundColor(ContextCompat.getColor(context, R.color.green))
            }
        }

        if (type=="Barcode"){
            if (position == 0) {
                holder.text.setBackgroundColor(ContextCompat.getColor(context, R.color.yellow))
            }else if(position==1){
                holder.text.setBackgroundColor(ContextCompat.getColor(context, R.color.green))
            }else if(position == itemCount - 1){
                holder.text.setBackgroundColor(ContextCompat.getColor(context, R.color.text_red))
            }
        }
    }

    override fun getItemCount(): Int = statuses.size


    fun updateList(newStatuses: List<String>) {
        statuses.clear()
        statuses.addAll(newStatuses)
        notifyDataSetChanged()
    }

    inner class StatusViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        var text:TextView=itemView.findViewById(R.id.idDescription)

        fun bind(status: String) {
            text.text=status
            itemView.setOnClickListener {
                itemSelectedCallback.selectedItem(status)
            }
        }
    }
}
