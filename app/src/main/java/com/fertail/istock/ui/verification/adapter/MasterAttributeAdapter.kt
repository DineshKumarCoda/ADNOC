package com.fertail.istock.ui.verification.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.fertail.istock.R
import com.fertail.istock.model.AttributesItem
import java.util.ArrayList


class MasterAttributeAdapter(private var context: Context,private var items: ArrayList<AttributesItem>) : RecyclerView.Adapter<MasterAttributeAdapter.MyViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.noun_list_layout, parent, false)
        return MyViewHolder(view)
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val item = items[position]
        holder.bind(item)

    }

    override fun getItemCount(): Int {
        return items.size
    }

    class MyViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val textView: TextView = itemView.findViewById(R.id.noun_value)
        fun bind(item: AttributesItem) {
            textView.text=item.modifier
        }
    }
}
