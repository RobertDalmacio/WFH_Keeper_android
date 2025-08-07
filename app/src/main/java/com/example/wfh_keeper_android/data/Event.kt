package com.example.wfh_keeper_android.data

import java.util.*

// Represents a scheduled event with time, title, and location
data class Event(
    val eventId: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String = "",
    val startTime: Long,
    val endTime: Long,
    val location: String = ""
) {
    
    companion object {
        // Find next upcoming event from the list
        fun getNextEvent(events: List<Event>): Event? {
            val currentTime = System.currentTimeMillis()
            return events
                .filter { it.startTime > currentTime }
                .minByOrNull { it.startTime }
        }
        
        // Get all events for a specific day
        fun getEventsForDay(events: List<Event>, dayTimestamp: Long): List<Event> {
            val calendar = Calendar.getInstance()
            calendar.timeInMillis = dayTimestamp
            
            // Calculate start of day (00:00:00.000)
            calendar.set(Calendar.HOUR_OF_DAY, 0)
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)
            calendar.set(Calendar.MILLISECOND, 0)
            val startOfDay = calendar.timeInMillis
            
            // Calculate end of day (start of next day)
            calendar.add(Calendar.DAY_OF_MONTH, 1)
            val endOfDay = calendar.timeInMillis
            
            return events.filter { event ->
                event.startTime in startOfDay until endOfDay
            }.sortedBy { it.startTime }
        }
        
        /**
         * Filters events to those occurring within a specific week.
         * Week starts on Sunday and ends on Saturday.
         * 
         * @param events List of events to filter
         * @param weekStartTimestamp Any timestamp within the target week
         * @return List of events occurring in the specified week, sorted by start time
         */
        fun getEventsForWeek(events: List<Event>, weekStartTimestamp: Long): List<Event> {
            val calendar = Calendar.getInstance()
            calendar.timeInMillis = weekStartTimestamp
            
            // Calculate start of week (Sunday 00:00:00.000)
            calendar.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY)
            calendar.set(Calendar.HOUR_OF_DAY, 0)
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)
            calendar.set(Calendar.MILLISECOND, 0)
            val startOfWeek = calendar.timeInMillis
            
            // Calculate end of week (start of next Sunday)
            calendar.add(Calendar.WEEK_OF_YEAR, 1)
            val endOfWeek = calendar.timeInMillis
            
            return events.filter { event ->
                event.startTime in startOfWeek until endOfWeek
            }.sortedBy { it.startTime }
        }
    }
    
}