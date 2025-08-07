package com.example.wfh_keeper_android.ui.events

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.wfh_keeper_android.data.Event
import com.example.wfh_keeper_android.databinding.ItemEventBinding
import java.text.SimpleDateFormat
import java.util.*

class EventsAdapter(
    private val onEventClick: (Event) -> Unit
) : ListAdapter<Event, EventsAdapter.EventViewHolder>(EventDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EventViewHolder {
        val binding = ItemEventBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return EventViewHolder(binding)
    }

    override fun onBindViewHolder(holder: EventViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class EventViewHolder(private val binding: ItemEventBinding) :
        RecyclerView.ViewHolder(binding.root) {

        private val dateFormat = SimpleDateFormat("MMM dd", Locale.getDefault())
        private val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())

        fun bind(event: Event) {
            binding.apply {
                textEventTitle.text = event.title
                textEventTime.text = "${timeFormat.format(Date(event.startTime))} - ${timeFormat.format(Date(event.endTime))}"
                
                // Show/hide location if it exists
                if (event.location.isNotBlank()) {
                    textEventLocation.text = event.location
                    textEventLocation.visibility = android.view.View.VISIBLE
                } else {
                    textEventLocation.visibility = android.view.View.GONE
                }
                
                // Show/hide description if it exists
                if (event.description.isNotBlank()) {
                    textEventDescription.text = event.description
                    textEventDescription.visibility = android.view.View.VISIBLE
                } else {
                    textEventDescription.visibility = android.view.View.GONE
                }

                root.setOnClickListener {
                    onEventClick(event)
                }
            }
        }
    }

    private class EventDiffCallback : DiffUtil.ItemCallback<Event>() {
        override fun areItemsTheSame(oldItem: Event, newItem: Event): Boolean {
            return oldItem.eventId == newItem.eventId
        }

        override fun areContentsTheSame(oldItem: Event, newItem: Event): Boolean {
            return oldItem == newItem
        }
    }
}