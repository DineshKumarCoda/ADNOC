package com.fertail.istock

import android.content.Context
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.RecyclerView
import com.fertail.istock.util.UriWithDate
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ApiListAdapter(var context:Context, var list:ArrayList<String>, var onClick:(position:Int)->Unit):RecyclerView.Adapter<ApiListAdapter.ViewHolder>() {


    private var selectedItemPosition: Int = RecyclerView.NO_POSITION

    class ViewHolder(itemView: View):RecyclerView.ViewHolder(itemView){
        val heading = itemView.findViewById<TextView>(R.id.txt_api)
        val parent = itemView.findViewById<ConstraintLayout>(R.id.cons_parent)


    }

    override fun onCreateViewHolder(
        parent: ViewGroup, viewType: Int): ApiListAdapter.ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.api_list_layout, parent, false)
        return ViewHolder(view)

    }


    override fun onBindViewHolder(holder: ApiListAdapter.ViewHolder, position: Int) {
        holder.apply {

            val data=list[position]
            heading.text= data

            if (position == selectedItemPosition) {
                heading.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_selected_circle, 0)
            } else {
                heading.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_unselected_circle, 0)
            }

            heading.setOnClickListener {
                val previousPosition = selectedItemPosition
                selectedItemPosition = holder.adapterPosition
                notifyItemChanged(previousPosition)
                notifyItemChanged(selectedItemPosition)
                onClick(position)
            }


        }
    }

    override fun getItemCount(): Int {
        return list.size
    }

}