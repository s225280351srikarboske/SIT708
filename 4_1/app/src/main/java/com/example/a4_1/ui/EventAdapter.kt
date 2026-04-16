package com.example.a4_1.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.a4_1.R
import com.example.a4_1.data.Event
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class EventAdapter(
    private val onEditClick: (Event) -> Unit,
    private val onDeleteClick: (Event) -> Unit
) : RecyclerView.Adapter<EventAdapter.EventViewHolder>() {

    private val events = mutableListOf<Event>()
    private val dateFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EventViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_event, parent, false)
        return EventViewHolder(view)
    }

    override fun onBindViewHolder(holder: EventViewHolder, position: Int) {
        holder.bind(events[position])
    }

    override fun getItemCount(): Int = events.size

    fun submitList(newEvents: List<Event>) {
        events.clear()
        events.addAll(newEvents)
        notifyDataSetChanged()
    }

    inner class EventViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val titleText: TextView = itemView.findViewById(R.id.text_event_title)
        private val categoryText: TextView = itemView.findViewById(R.id.text_event_category)
        private val locationText: TextView = itemView.findViewById(R.id.text_event_location)
        private val dateText: TextView = itemView.findViewById(R.id.text_event_date_time)
        private val editButton: ImageButton = itemView.findViewById(R.id.button_edit_event)
        private val deleteButton: ImageButton = itemView.findViewById(R.id.button_delete_event)

        fun bind(event: Event) {
            titleText.text = event.title
            categoryText.text = event.category
            locationText.text = if (event.location.isBlank()) "No location" else event.location
            dateText.text = dateFormat.format(Date(event.eventDateTime))

            editButton.setOnClickListener { onEditClick(event) }
            deleteButton.setOnClickListener { onDeleteClick(event) }
        }
    }
}
