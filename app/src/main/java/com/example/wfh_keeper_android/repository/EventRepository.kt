package com.example.wfh_keeper_android.repository

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.wfh_keeper_android.data.Event
import com.example.wfh_keeper_android.storage.EventManager
import kotlinx.coroutines.*

class EventRepository private constructor(private val context: Context) {
    private val eventManager = EventManager(context)
    
    private val _allEvents = MutableLiveData<List<Event>>()
    val allEvents: LiveData<List<Event>> = _allEvents
    
    private val _todayUpcomingEvents = MutableLiveData<List<Event>>()
    val todayUpcomingEvents: LiveData<List<Event>> = _todayUpcomingEvents
    
    private val _nextEvent = MutableLiveData<Event?>()
    val nextEvent: LiveData<Event?> = _nextEvent
    
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    
    companion object {
        @Volatile
        private var INSTANCE: EventRepository? = null
        
        fun getInstance(context: Context): EventRepository {
            return INSTANCE ?: synchronized(this) { 
                INSTANCE ?: EventRepository(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
    
    init {
    }
    
    suspend fun addEvent(event: Event): Boolean {
        val result = eventManager.addEvent(event)
        if (result) {
            loadAllData()
            com.example.wfh_keeper_android.widget.UpcomingEventWidget.updateAllWidgets(context)
        }
        return result
    }
    
    suspend fun editEvent(eventId: String, updatedEvent: Event): Boolean {
        val result = eventManager.editEvent(eventId, updatedEvent)
        if (result) {
            loadAllData()
            com.example.wfh_keeper_android.widget.UpcomingEventWidget.updateAllWidgets(context)
        }
        return result
    }
    
    suspend fun deleteEvent(eventId: String): Boolean {
        val result = eventManager.deleteEvent(eventId)
        if (result) {
            loadAllData()
            com.example.wfh_keeper_android.widget.UpcomingEventWidget.updateAllWidgets(context)
        }
        return result
    }
    
    suspend fun getEvent(eventId: String): Event? {
        return eventManager.getEvent(eventId)
    }
    
    fun loadAllData() {
        scope.launch {
            try {
                _allEvents.value = emptyList()
                _todayUpcomingEvents.value = emptyList()
                _nextEvent.value = null
                
                val allEvents = eventManager.getAllEvents()
                _allEvents.value = allEvents.sortedBy { it.startTime }
                
                val todayUpcoming = eventManager.getTodayUpcomingEvents()
                _todayUpcomingEvents.value = todayUpcoming
                
                val next = eventManager.getNextEvent()
                _nextEvent.value = next
                
            } catch (e: Exception) {
                _allEvents.value = emptyList()
                _todayUpcomingEvents.value = emptyList()
                _nextEvent.value = null
            }
        }
    }
    
    fun refreshData() {
        loadAllData()
    }
    
    suspend fun getEventsForDate(date: Long): List<Event> {
        return eventManager.getEventsForDate(date)
    }
    
    suspend fun searchEvents(query: String): List<Event> {
        return eventManager.searchEvents(query)
    }
    
    suspend fun getEventsInRange(startDate: Long, endDate: Long): List<Event> {
        val allEvents = eventManager.getAllEvents()
        return allEvents.filter { event ->
            event.startTime in startDate..endDate
        }.sortedBy { it.startTime }
    }
    
    fun getNextEventSync(): Event? {
        return _nextEvent.value
    }
    
    suspend fun clearAllEvents(): Boolean {
        val result = eventManager.clearAllEvents()
        if (result) {
            loadAllData()
        }
        return result
    }
    
    fun cleanup() {
        scope.cancel()
    }
}