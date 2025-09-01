package com.yash.cocalarm

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import kotlin.math.max

class TimerAdapter(private var items: MutableList<CoCAlarm>, private val onDelete: (String) -> Unit) : RecyclerView.Adapter<TimerAdapter.VH>() {
    class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvLabel: TextView = itemView.findViewById(R.id.tvLabel)
        val tvRemaining: TextView = itemView.findViewById(R.id.tvRemaining)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_timer, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val it = items[position]
        holder.tvLabel.text = it.label
        val remaining = max(0L, it.triggerAt - System.currentTimeMillis())
        val totalMinutes = remaining / 60000L
        val days = totalMinutes / (24 * 60)
        val hours = (totalMinutes % (24 * 60)) / 60
        val minutes = totalMinutes % 60
        holder.tvRemaining.text = "${days}d ${hours}h ${minutes}m"
        holder.itemView.setOnLongClickListener {
            onDelete(it.id)
            true
        }
    }

    override fun getItemCount(): Int = items.size

    fun update(newItems: MutableList<CoCAlarm>) {
        this.items = newItems
        notifyDataSetChanged()
    }
}
