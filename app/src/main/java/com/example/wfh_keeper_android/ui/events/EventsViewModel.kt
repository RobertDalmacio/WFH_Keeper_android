package com.example.wfh_keeper_android.ui.events

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.example.wfh_keeper_android.data.Event
import com.example.wfh_keeper_android.repository.EventRepository
import kotlinx.coroutines.launch

class EventsViewModel(application: Application) : AndroidViewModel(application) {

    private val eventRepository = EventRepository.getInstance(application)

    // Access to all events from repository
    val allEvents: LiveData<List<Event>> = eventRepository.allEvents

    init {
        // Load event data when ViewModel is created
        eventRepository.loadAllData()
    }

    fun addEvent(event: Event) {
        viewModelScope.launch {
            eventRepository.addEvent(event)
        }
    }

    fun updateEvent(eventId: String, updatedEvent: Event) {
        viewModelScope.launch {
            eventRepository.editEvent(eventId, updatedEvent)
        }
    }

    fun deleteEvent(eventId: String) {
        viewModelScope.launch {
            eventRepository.deleteEvent(eventId)
        }
    }

    suspend fun getEvent(eventId: String): Event? {
        return eventRepository.getEvent(eventId)
    }

    fun refreshEvents() {
        eventRepository.refreshData()
    }
}