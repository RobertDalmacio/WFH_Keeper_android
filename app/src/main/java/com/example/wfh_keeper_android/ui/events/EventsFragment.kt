package com.example.wfh_keeper_android.ui.events

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.wfh_keeper_android.databinding.FragmentEventsBinding
import com.example.wfh_keeper_android.data.Event
import java.text.SimpleDateFormat
import java.util.*

class EventsFragment : Fragment() {

    private var _binding: FragmentEventsBinding? = null
    private val binding get() = _binding!!

    private lateinit var eventsViewModel: EventsViewModel
    private lateinit var eventsAdapter: EventsWithHeadersAdapter

    private var selectedDate: Calendar = Calendar.getInstance()
    private var selectedStartTime: Calendar = Calendar.getInstance()
    private var selectedEndTime: Calendar = Calendar.getInstance()

    private val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
    private val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())

    private var currentFilter = FilterType.ALL
    private var allEvents: List<Event> = emptyList()
    
    // Track if we're editing an existing event
    private var editingEventId: String? = null

    enum class FilterType {
        ALL, TODAY, WEEK
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEventsBinding.inflate(inflater, container, false)
        
        eventsViewModel = ViewModelProvider(this, ViewModelProvider.AndroidViewModelFactory.getInstance(requireActivity().application))[EventsViewModel::class.java]

        initializeDefaultTimes()
        setupRecyclerView()
        setupObservers()
        setupClickListeners()
        updateDateTimeDisplays()
        
        // Ensure form starts in "add new event" mode
        editingEventId = null

        return binding.root
    }

    private fun initializeDefaultTimes() {
        selectedStartTime.set(Calendar.HOUR_OF_DAY, 9)
        selectedStartTime.set(Calendar.MINUTE, 0)
        selectedEndTime.set(Calendar.HOUR_OF_DAY, 10)
        selectedEndTime.set(Calendar.MINUTE, 0)
    }

    private fun setupRecyclerView() {
        eventsAdapter = EventsWithHeadersAdapter(
            onEventClick = { event ->
                // Handle general event click if needed
            },
            onEditClick = { event ->
                editEvent(event)
            },
            onDeleteClick = { event ->
                deleteEvent(event)
            }
        )
        binding.recyclerTodayEvents.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = eventsAdapter
        }
    }

    private fun setupObservers() {
        eventsViewModel.allEvents.observe(viewLifecycleOwner) { events ->
            allEvents = events
            updateEventsList()
        }
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        // Initialize filter to "All" state after view is created
        setFilterActive(FilterType.ALL)
    }

    private fun setupClickListeners() {
        // Date picker
        binding.textEventDate.setOnClickListener {
            showDatePicker()
        }

        // Time pickers
        binding.textStartTime.setOnClickListener {
            showStartTimePicker()
        }

        binding.textEndTime.setOnClickListener {
            showEndTimePicker()
        }

        // Save event
        binding.btnSaveEvent.setOnClickListener {
            saveEvent()
        }

        // Filter buttons
        binding.btnAll.setOnClickListener {
            setFilterActive(FilterType.ALL)
            updateEventsList()
        }

        binding.btnToday.setOnClickListener {
            setFilterActive(FilterType.TODAY)
            updateEventsList()
        }

        binding.btnWeek.setOnClickListener {
            setFilterActive(FilterType.WEEK)
            updateEventsList()
        }
    }

    private fun showDatePicker() {
        DatePickerDialog(
            requireContext(),
            { _, year, month, dayOfMonth ->
                selectedDate.set(year, month, dayOfMonth)
                selectedStartTime.set(Calendar.YEAR, year)
                selectedStartTime.set(Calendar.MONTH, month)
                selectedStartTime.set(Calendar.DAY_OF_MONTH, dayOfMonth)
                selectedEndTime.set(Calendar.YEAR, year)
                selectedEndTime.set(Calendar.MONTH, month)
                selectedEndTime.set(Calendar.DAY_OF_MONTH, dayOfMonth)
                updateDateTimeDisplays()
            },
            selectedDate.get(Calendar.YEAR),
            selectedDate.get(Calendar.MONTH),
            selectedDate.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun showStartTimePicker() {
        TimePickerDialog(
            requireContext(),
            { _, hourOfDay, minute ->
                selectedStartTime.set(Calendar.HOUR_OF_DAY, hourOfDay)
                selectedStartTime.set(Calendar.MINUTE, minute)
                
                // Auto-adjust end time to be 1 hour later
                selectedEndTime.timeInMillis = selectedStartTime.timeInMillis + (60 * 60 * 1000)
                updateDateTimeDisplays()
            },
            selectedStartTime.get(Calendar.HOUR_OF_DAY),
            selectedStartTime.get(Calendar.MINUTE),
            false
        ).show()
    }

    private fun showEndTimePicker() {
        TimePickerDialog(
            requireContext(),
            { _, hourOfDay, minute ->
                selectedEndTime.set(Calendar.HOUR_OF_DAY, hourOfDay)
                selectedEndTime.set(Calendar.MINUTE, minute)
                updateDateTimeDisplays()
            },
            selectedEndTime.get(Calendar.HOUR_OF_DAY),
            selectedEndTime.get(Calendar.MINUTE),
            false
        ).show()
    }

    private fun updateDateTimeDisplays() {
        binding.textEventDate.text = dateFormat.format(selectedDate.time)
        binding.textStartTime.text = timeFormat.format(selectedStartTime.time)
        binding.textEndTime.text = timeFormat.format(selectedEndTime.time)
    }

    private fun saveEvent() {
        val title = binding.editEventName.text.toString().trim()
        val location = binding.editLocation.text.toString().trim()

        // Validate input
        if (title.isEmpty()) {
            Toast.makeText(context, "Please enter an event name", Toast.LENGTH_SHORT).show()
            return
        }

        if (selectedEndTime.timeInMillis <= selectedStartTime.timeInMillis) {
            Toast.makeText(context, "End time must be after start time", Toast.LENGTH_SHORT).show()
            return
        }

        if (editingEventId != null) {
            // Update existing event
            val updatedEvent = Event(
                eventId = editingEventId!!,
                title = title,
                description = "", // No description field in this layout
                startTime = selectedStartTime.timeInMillis,
                endTime = selectedEndTime.timeInMillis,
                location = location
            )
            
            eventsViewModel.updateEvent(editingEventId!!, updatedEvent)
            Toast.makeText(context, "Event updated successfully", Toast.LENGTH_SHORT).show()
        } else {
            // Create new event
            val event = Event(
                title = title,
                description = "", // No description field in this layout
                startTime = selectedStartTime.timeInMillis,
                endTime = selectedEndTime.timeInMillis,
                location = location
            )

            eventsViewModel.addEvent(event)
            Toast.makeText(context, "Event added successfully", Toast.LENGTH_SHORT).show()
        }

        // Clear form and reset editing state
        clearForm()
    }

    private fun setFilterActive(filterType: FilterType) {
        currentFilter = filterType
        
        // Reset all buttons to inactive state (outlined style)
        resetButtonStyle(binding.btnAll)
        resetButtonStyle(binding.btnToday) 
        resetButtonStyle(binding.btnWeek)
        
        // Set active button style (filled)
        val activeColor = requireContext().getColor(com.example.wfh_keeper_android.R.color.primary_blue)
        when (filterType) {
            FilterType.ALL -> {
                setButtonActive(binding.btnAll, activeColor)
                binding.textEventsHeading.text = "All Events"
            }
            FilterType.TODAY -> {
                setButtonActive(binding.btnToday, activeColor)
                binding.textEventsHeading.text = "Today's Events"
            }
            FilterType.WEEK -> {
                setButtonActive(binding.btnWeek, activeColor)
                binding.textEventsHeading.text = "This Week's Events"
            }
        }
    }
    
    private fun resetButtonStyle(button: com.google.android.material.button.MaterialButton) {
        // Set as outlined style
        button.backgroundTintList = android.content.res.ColorStateList.valueOf(
            requireContext().getColor(android.R.color.transparent)
        )
        button.setTextColor(requireContext().getColor(com.example.wfh_keeper_android.R.color.primary_blue))
        button.strokeColor = android.content.res.ColorStateList.valueOf(
            requireContext().getColor(com.example.wfh_keeper_android.R.color.primary_blue)
        )
        button.strokeWidth = 6
    }
    
    private fun setButtonActive(button: com.google.android.material.button.MaterialButton, color: Int) {
        // Set as filled style
        button.backgroundTintList = android.content.res.ColorStateList.valueOf(color)
        button.setTextColor(requireContext().getColor(com.example.wfh_keeper_android.R.color.text_on_primary))
        button.strokeWidth = 0
    }

    private fun updateEventsList() {
        val filteredEvents = when (currentFilter) {
            FilterType.ALL -> allEvents
            FilterType.TODAY -> filterTodayEvents(allEvents)
            FilterType.WEEK -> filterWeekEvents(allEvents)
        }
        
        val eventListItems = createEventListItemsWithHeaders(filteredEvents)
        eventsAdapter.submitList(eventListItems)
        
        // Show/hide no events message
        if (filteredEvents.isEmpty()) {
            binding.textNoEventsToday.visibility = View.VISIBLE
            binding.textNoEventsToday.text = when (currentFilter) {
                FilterType.ALL -> "No events found"
                FilterType.TODAY -> "No events scheduled for today"
                FilterType.WEEK -> "No events scheduled this week"
            }
        } else {
            binding.textNoEventsToday.visibility = View.GONE
        }
    }
    
    private fun createEventListItemsWithHeaders(events: List<Event>): List<EventListItem> {
        val eventListItems = mutableListOf<EventListItem>()
        val dateHeaderFormat = SimpleDateFormat("EEEE MMMM dd, yyyy", Locale.getDefault())
        val calendar = Calendar.getInstance()
        
        events.sortedBy { it.startTime }.groupBy { event ->
            calendar.timeInMillis = event.startTime
            dateHeaderFormat.format(calendar.time)
        }.forEach { (dateHeader, eventsForDate) ->
            eventListItems.add(EventListItem.DateHeader(dateHeader))
            eventsForDate.forEach { event ->
                eventListItems.add(EventListItem.EventItem(event))
            }
        }
        
        return eventListItems
    }

    private fun filterTodayEvents(events: List<Event>): List<Event> {
        val calendar = Calendar.getInstance()
        val startOfDay = calendar.apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        
        calendar.add(Calendar.DAY_OF_MONTH, 1)
        val endOfDay = calendar.timeInMillis
        
        return events.filter { event ->
            event.startTime in startOfDay until endOfDay
        }.sortedBy { it.startTime }
    }

    private fun filterWeekEvents(events: List<Event>): List<Event> {
        val calendar = Calendar.getInstance()
        
        // Start from 3 days ago
        calendar.add(Calendar.DAY_OF_MONTH, -3)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startOfWeek = calendar.timeInMillis
        
        // End 3 days from today (total 7 days)
        calendar.add(Calendar.DAY_OF_MONTH, 6)
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)
        val endOfWeek = calendar.timeInMillis
        
        return events.filter { event ->
            event.startTime in startOfWeek..endOfWeek
        }.sortedBy { it.startTime }
    }
    
    private fun editEvent(event: Event) {
        // Fill the form with event data
        binding.editEventName.setText(event.title)
        binding.editLocation.setText(event.location)
        
        // Set the date and time
        selectedDate.timeInMillis = event.startTime
        selectedStartTime.timeInMillis = event.startTime
        selectedEndTime.timeInMillis = event.endTime
        
        updateDateTimeDisplays()
        
        // Set editing mode
        editingEventId = event.eventId
        
        // Update button text to indicate editing
        binding.btnSaveEvent.text = "Update Event"
        
        Toast.makeText(context, "Event loaded for editing", Toast.LENGTH_SHORT).show()
    }
    
    private fun clearForm() {
        binding.editEventName.text?.clear()
        binding.editLocation.text?.clear()
        initializeDefaultTimes()
        updateDateTimeDisplays()
        
        // Reset editing state
        editingEventId = null
        binding.btnSaveEvent.text = "Save Event"
    }
    
    private fun deleteEvent(event: Event) {
        // Show confirmation dialog
        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Delete Event")
            .setMessage("Are you sure you want to delete '${event.title}'?")
            .setPositiveButton("Delete") { _, _ ->
                eventsViewModel.deleteEvent(event.eventId)
                Toast.makeText(context, "Event deleted", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}