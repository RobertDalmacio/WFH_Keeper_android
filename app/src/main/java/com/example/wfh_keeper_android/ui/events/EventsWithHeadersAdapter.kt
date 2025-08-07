package com.example.wfh_keeper_android.ui.events

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.wfh_keeper_android.data.Event
import com.example.wfh_keeper_android.databinding.ItemDateHeaderBinding
import com.example.wfh_keeper_android.databinding.ItemEventBinding
import java.text.SimpleDateFormat
import java.util.*

class EventsWithHeadersAdapter(
    private val onEventClick: (Event) -> Unit,
    private val onEditClick: (Event) -> Unit,
    private val onDeleteClick: (Event) -> Unit
) : ListAdapter<EventListItem, RecyclerView.ViewHolder>(EventListItemDiffCallback()) {

    companion object {
        private const val TYPE_DATE_HEADER = 0
        private const val TYPE_EVENT = 1
    }

    override fun getItemViewType(position: Int): Int {
        return when (getItem(position)) {
            is EventListItem.DateHeader -> TYPE_DATE_HEADER
            is EventListItem.EventItem -> TYPE_EVENT
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            TYPE_DATE_HEADER -> {
                val binding = ItemDateHeaderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
                DateHeaderViewHolder(binding)
            }
            TYPE_EVENT -> {
                val binding = ItemEventBinding.inflate(LayoutInflater.from(parent.context), parent, false)
                EventViewHolder(binding)
            }
            else -> throw IllegalArgumentException("Unknown view type: $viewType")
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = getItem(position)) {
            is EventListItem.DateHeader -> (holder as DateHeaderViewHolder).bind(item)
            is EventListItem.EventItem -> (holder as EventViewHolder).bind(item.event)
        }
    }

    inner class DateHeaderViewHolder(private val binding: ItemDateHeaderBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(dateHeader: EventListItem.DateHeader) {
            binding.textDateHeader.text = dateHeader.date
        }
    }

    inner class EventViewHolder(private val binding: ItemEventBinding) :
        RecyclerView.ViewHolder(binding.root) {

        private val timeFormat = SimpleDateFormat("h:mm a", Locale.getDefault())
        private val calendar = Calendar.getInstance()
        private val today = Calendar.getInstance()

        fun bind(event: Event) {
            binding.apply {
                textEventTitle.text = event.title
                
                // Check if event is past (start time is in the past)
                val currentTime = System.currentTimeMillis()
                val isPastEvent = event.startTime < currentTime
                
                // Format time with "Today" prefix for today's events
                calendar.timeInMillis = event.startTime
                val timeText = "${timeFormat.format(Date(event.startTime))} - ${timeFormat.format(Date(event.endTime))}"
                
                if (isSameDay(calendar, today)) {
                    textEventTime.text = "Today, $timeText"
                } else {
                    textEventTime.text = timeText
                }
                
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
                
                // Apply past event styling
                if (isPastEvent) {
                    // Gray background for past events
                    if (root is com.google.android.material.card.MaterialCardView) {
                        root.setCardBackgroundColor(androidx.core.content.ContextCompat.getColor(root.context, com.example.wfh_keeper_android.R.color.past_event_background))
                        root.strokeColor = androidx.core.content.ContextCompat.getColor(root.context, com.example.wfh_keeper_android.R.color.past_event_border)
                        // Also reduce opacity slightly for faded effect
                        root.alpha = 0.8f
                    }
                } else {
                    // Normal white background for current/future events
                    if (root is com.google.android.material.card.MaterialCardView) {
                        root.setCardBackgroundColor(androidx.core.content.ContextCompat.getColor(root.context, com.example.wfh_keeper_android.R.color.card_background))
                        root.strokeColor = androidx.core.content.ContextCompat.getColor(root.context, com.example.wfh_keeper_android.R.color.primary_blue_light)
                        root.alpha = 1.0f
                    }
                }

                root.setOnClickListener {
                    onEventClick(event)
                }
                
                // Set up edit and delete button click listeners
                btnEditEvent.setOnClickListener {
                    onEditClick(event)
                }
                
                btnDeleteEvent.setOnClickListener {
                    onDeleteClick(event)
                }
            }
        }

        private fun isSameDay(cal1: Calendar, cal2: Calendar): Boolean {
            return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                    cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
        }
    }

    private class EventListItemDiffCallback : DiffUtil.ItemCallback<EventListItem>() {
        override fun areItemsTheSame(oldItem: EventListItem, newItem: EventListItem): Boolean {
            return when {
                oldItem is EventListItem.DateHeader && newItem is EventListItem.DateHeader ->
                    oldItem.date == newItem.date
                oldItem is EventListItem.EventItem && newItem is EventListItem.EventItem ->
                    oldItem.event.eventId == newItem.event.eventId
                else -> false
            }
        }

        override fun areContentsTheSame(oldItem: EventListItem, newItem: EventListItem): Boolean {
            return oldItem == newItem
        }
    }
}