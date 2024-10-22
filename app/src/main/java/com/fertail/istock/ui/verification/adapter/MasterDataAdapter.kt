package com.fertail.istock.ui.verification.adapter
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.fertail.istock.R
import com.fertail.istock.model.NounTable

class MasterDataAdapter(private var context:Context,var onClick:(position:String)->Unit) : RecyclerView.Adapter<MasterDataAdapter.MyViewHolder>() {

    private val items = mutableListOf<NounTable>()
    private var selectedPosition: Int = RecyclerView.NO_POSITION


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.noun_list_layout, parent, false)
        return MyViewHolder(view)
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val item = items[position]
        holder.bind(item)
        holder.textView.setOnClickListener {
            val previousPosition = selectedPosition
            selectedPosition = position
            notifyItemChanged(previousPosition)
            notifyItemChanged(selectedPosition)
            onClick(item.noun!!)
        }
    }

    override fun getItemCount(): Int {
        return items.size
    }

   inner class MyViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val textView: TextView = itemView.findViewById(R.id.noun_value)
        fun bind(item: NounTable) {
            textView.text=item.noun
            if (position == selectedPosition) {
                itemView.setBackgroundColor(ContextCompat.getColor(itemView.context,
                    R.color.purple_700
                ))
                textView.setTextColor(ContextCompat.getColor(itemView.context, R.color.white))
            } else {
                itemView.setBackgroundColor(ContextCompat.getColor(itemView.context, R.color.white))
                textView.setTextColor(ContextCompat.getColor(itemView.context, R.color.black))
            }
        }
    }

    fun submitList(newItems: List<NounTable>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }
}

