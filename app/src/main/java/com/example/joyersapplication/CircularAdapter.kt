package com.example.joyersapplication

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class CircularAdapter(private val items: List<String>) :

    RecyclerView.Adapter<CircularAdapter.ViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.poll_list_item, parent, false)
        return ViewHolder(view)

    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val actualPosition = position % items.size
        val item = items[actualPosition]
        holder.bind(item)

    }

    override fun getItemCount(): Int = Int.MAX_VALUE

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        private val label: TextView = itemView.findViewById(R.id.label)

        fun bind(item: String) {
            label.text = item.toString()
        }

    }

}



