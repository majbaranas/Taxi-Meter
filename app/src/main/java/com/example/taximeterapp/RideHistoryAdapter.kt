package com.example.taximeterapp.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.taximeterapp.R
import com.example.taximeterapp.model.RideHistory

class RideHistoryAdapter(
    private var rides: List<RideHistory>,
    private val onSelectionChanged: (selectedCount: Int) -> Unit
) : RecyclerView.Adapter<RideHistoryAdapter.RideViewHolder>() {

    private val selectedItems = mutableSetOf<Int>() // track selected positions

    inner class RideViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvDate: TextView = view.findViewById(R.id.tvDate)
        val tvFare: TextView = view.findViewById(R.id.tvFare)
        val tvDistance: TextView = view.findViewById(R.id.tvDistance)
        val tvTime: TextView = view.findViewById(R.id.tvTime)

        init {
            view.setOnClickListener {
                if (selectedItems.isNotEmpty()) {
                    toggleSelection(adapterPosition)
                }
            }
            view.setOnLongClickListener {
                toggleSelection(adapterPosition)
                true
            }
        }
    }

    private fun toggleSelection(position: Int) {
        if (selectedItems.contains(position)) {
            selectedItems.remove(position)
        } else {
            selectedItems.add(position)
        }
        notifyItemChanged(position)
        onSelectionChanged(selectedItems.size)
    }

    fun getSelectedRides(): List<RideHistory> {
        return selectedItems.map { rides[it] }
    }

    fun clearSelection() {
        val copy = selectedItems.toList()
        selectedItems.clear()
        copy.forEach { notifyItemChanged(it) }
        onSelectionChanged(0)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RideViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_ride_history, parent, false)
        return RideViewHolder(view)
    }

    override fun onBindViewHolder(holder: RideViewHolder, position: Int) {
        val ride = rides[position]
        holder.tvDate.text = ride.getFormattedDate()
        holder.tvFare.text = ride.getFormattedFare()
        holder.tvDistance.text = ride.getFormattedDistance()
        holder.tvTime.text = ride.getFormattedTime()

        // Highlight selected items
        holder.itemView.setBackgroundColor(
            if (selectedItems.contains(position)) holder.itemView.context.getColor(R.color.blue_light)
            else holder.itemView.context.getColor(android.R.color.transparent)
        )
    }

    override fun getItemCount() = rides.size

    fun updateRides(newRides: List<RideHistory>) {
        rides = newRides
        notifyDataSetChanged()
    }
}
