package com.example.wfh_keeper_android.data

import java.util.*

// Collection of events with CRUD operations and filtering
data class EventList(
    private val events: MutableList<Event> = mutableListOf()
) {
    
    fun addEvent(event: Event): Boolean {
        return if (!hasConflict(event)) {
            events.add(event)
            true
        } else {
            false
        }
    }
    
    fun editEvent(eventId: String, updatedEvent: Event): Boolean {
        val index = events.indexOfFirst { it.eventId == eventId }
        return if (index != -1) {
            // Check for conflicts excluding the current event
            val tempList = events.toMutableList()
            tempList.removeAt(index)
            val hasConflictWithOthers = tempList.any { existing ->
                existing.startTime < updatedEvent.endTime && existing.endTime > updatedEvent.startTime
            }
            
            if (!hasConflictWithOthers) {
                events[index] = updatedEvent
                true
            } else {
                false
            }
        } else {
            false
        }
    }
    
    fun deleteEvent(eventId: String): Boolean {
        return events.removeIf { it.eventId == eventId }
    }
    
    fun getEvent(eventId: String): Event? {
        return events.find { it.eventId == eventId }
    }
    
    fun getAllEvents(): List<Event> {
        return events.toList()
    }
    
    fun filterByDate(date: Long): List<Event> {
        return Event.getEventsForDay(events, date)
    }
    
    fun getUpcomingEvents(): List<Event> {
        val currentTime = System.currentTimeMillis()
        return events
            .filter { it.startTime > currentTime }
            .sortedBy { it.startTime }
    }
    
    fun getTodayEvents(): List<Event> {
        return filterByDate(System.currentTimeMillis())
    }
    
    fun getTodayUpcomingEvents(): List<Event> {
        val currentTime = System.currentTimeMillis()
        return filterByDate(currentTime)
            .filter { it.startTime > currentTime }
            .sortedBy { it.startTime }
    }
    
    fun getCurrentWeekEvents(): List<Event> {
        // Show events for "this week" - a 7-day window centered around today
        // Go 3 days back and 3 days forward from today for a practical "week view"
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
    
    fun getNextEvent(): Event? {
        return Event.getNextEvent(events)
    }
    
    fun getActiveEvent(): Event? {
        val currentTime = System.currentTimeMillis()
        return events.find { event ->
            currentTime in event.startTime..event.endTime
        }
    }
    
    fun hasConflict(newEvent: Event): Boolean {
        return events.any { existing ->
            existing.startTime < newEvent.endTime && existing.endTime > newEvent.startTime
        }
    }
    
    fun searchEvents(query: String): List<Event> {
        val lowerQuery = query.lowercase()
        return events.filter { event ->
            event.title.lowercase().contains(lowerQuery) ||
            event.description.lowercase().contains(lowerQuery) ||
            event.location.lowercase().contains(lowerQuery)
        }.sortedBy { it.startTime }
    }
    
    fun isEmpty(): Boolean = events.isEmpty()
    
    fun clear() {
        events.clear()
    }
    
    fun replaceAll(newEvents: List<Event>) {
        events.clear()
        events.addAll(newEvents)
    }
}