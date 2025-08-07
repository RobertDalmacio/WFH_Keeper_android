package com.example.wfh_keeper_android.ui.dashboard

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.wfh_keeper_android.R
import com.example.wfh_keeper_android.data.Event
import com.example.wfh_keeper_android.databinding.ItemUpcomingEventBinding
import java.text.SimpleDateFormat
import java.util.*

class UpcomingEventsAdapter(
    private var events: List<Event> = emptyList(),
    private val onEventClick: (Event) -> Unit
) : RecyclerView.Adapter<UpcomingEventsAdapter.UpcomingEventViewHolder>() {

    private val timeFormatter = SimpleDateFormat("h:mm a", Locale.getDefault())

    inner class UpcomingEventViewHolder(private val binding: ItemUpcomingEventBinding) : RecyclerView.ViewHolder(binding.root) {
        
        fun bind(event: Event) {
            binding.textEventTitle.text = event.title
            
            // Determine if event is in the past
            val currentTime = System.currentTimeMillis()
            val isPastEvent = event.endTime < currentTime
            
            // Format time
            val startTime = timeFormatter.format(Date(event.startTime))
            val endTime = timeFormatter.format(Date(event.endTime))
            binding.textEventTime.text = "$startTime - $endTime"
            
            // Show location if available
            if (event.location.isNotEmpty()) {
                binding.textEventLocation.text = event.location
                binding.textEventLocation.visibility = View.VISIBLE
            } else {
                binding.textEventLocation.visibility = View.GONE
            }
            
            // Apply past event styling
            if (isPastEvent) {
                // Set muted colors for past events
                binding.root.setCardBackgroundColor(ContextCompat.getColor(binding.root.context, R.color.past_event_background))
                binding.root.strokeColor = ContextCompat.getColor(binding.root.context, R.color.past_event_border)
                binding.root.strokeWidth = 2
                
                binding.textEventTitle.setTextColor(ContextCompat.getColor(binding.root.context, R.color.past_event_text))
                binding.textEventTime.setTextColor(ContextCompat.getColor(binding.root.context, R.color.past_event_text))
                binding.textEventLocation.setTextColor(ContextCompat.getColor(binding.root.context, R.color.past_event_text))
                
                // Reduce overall opacity for past events
                binding.root.alpha = 0.7f
            } else {
                // Reset to default colors for current/future events
                binding.root.setCardBackgroundColor(ContextCompat.getColor(binding.root.context, R.color.primary_blue))
                binding.root.strokeColor = ContextCompat.getColor(binding.root.context, android.R.color.transparent)
                binding.root.strokeWidth = 0
                
                binding.textEventTitle.setTextColor(ContextCompat.getColor(binding.root.context, R.color.text_on_primary))
                binding.textEventTime.setTextColor(ContextCompat.getColor(binding.root.context, R.color.text_on_primary))
                binding.textEventLocation.setTextColor(ContextCompat.getColor(binding.root.context, android.R.color.white))
                
                // Full opacity for current/future events
                binding.root.alpha = 1.0f
            }
            
            // Set click listener to navigate to Schedule Events
            binding.root.setOnClickListener {
                onEventClick(event)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UpcomingEventViewHolder {
        val binding = ItemUpcomingEventBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return UpcomingEventViewHolder(binding)
    }

    override fun onBindViewHolder(holder: UpcomingEventViewHolder, position: Int) {
        holder.bind(events[position])
    }

    override fun getItemCount(): Int = events.size

    fun updateEvents(newEvents: List<Event>) {
        events = newEvents
        notifyDataSetChanged()
    }
}