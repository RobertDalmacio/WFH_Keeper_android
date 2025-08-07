package com.example.wfh_keeper_android.storage

import android.content.Context
import com.example.wfh_keeper_android.data.Event
import com.example.wfh_keeper_android.data.EventList
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileReader
import java.io.FileWriter
import java.io.IOException

// Handles saving/loading events to JSON files
class EventManager(private val context: Context) {
    private val gson = Gson()
    private val fileName = "events.json"
    private val eventsFile: File
        get() = File(context.filesDir, fileName)
    
    suspend fun saveEvents(eventList: EventList): Boolean = withContext(Dispatchers.IO) {
        try {
            val events = eventList.getAllEvents()
            val json = gson.toJson(events)
            
            FileWriter(eventsFile).use { writer ->
                writer.write(json)
            }
            true
        } catch (e: IOException) {
            false
        }
    }
    
    suspend fun loadEvents(): EventList = withContext(Dispatchers.IO) {
        try {
            if (!eventsFile.exists()) {
                return@withContext EventList()
            }
            
            val json = FileReader(eventsFile).use { reader ->
                reader.readText()
            }
            
            val type = object : TypeToken<List<Event>>() {}.type
            val events: List<Event> = gson.fromJson(json, type) ?: emptyList()
            
            val eventList = EventList()
            eventList.replaceAll(events)
            eventList
        } catch (e: Exception) {
            EventList()
        }
    }
    
    suspend fun addEvent(event: Event): Boolean = withContext(Dispatchers.IO) {
        try {
            val eventList = loadEvents()
            val result = eventList.addEvent(event)
            if (result) {
                saveEvents(eventList)
            } else {
                false
            }
        } catch (e: Exception) {
            false
        }
    }
    
    suspend fun editEvent(eventId: String, updatedEvent: Event): Boolean = withContext(Dispatchers.IO) {
        try {
            val eventList = loadEvents()
            val result = eventList.editEvent(eventId, updatedEvent)
            if (result) {
                saveEvents(eventList)
            } else {
                false
            }
        } catch (e: Exception) {
            false
        }
    }
    
    suspend fun deleteEvent(eventId: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val eventList = loadEvents()
            val result = eventList.deleteEvent(eventId)
            if (result) {
                saveEvents(eventList)
            } else {
                false
            }
        } catch (e: Exception) {
            false
        }
    }
    
    suspend fun getEvent(eventId: String): Event? = withContext(Dispatchers.IO) {
        try {
            val eventList = loadEvents()
            eventList.getEvent(eventId)
        } catch (e: Exception) {
            null
        }
    }
    
    suspend fun getAllEvents(): List<Event> = withContext(Dispatchers.IO) {
        try {
            val eventList = loadEvents()
            eventList.getAllEvents()
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    suspend fun getEventsForDate(date: Long): List<Event> = withContext(Dispatchers.IO) {
        try {
            val eventList = loadEvents()
            eventList.filterByDate(date)
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    suspend fun getUpcomingEvents(): List<Event> = withContext(Dispatchers.IO) {
        try {
            val eventList = loadEvents()
            eventList.getUpcomingEvents()
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    suspend fun getNextEvent(): Event? = withContext(Dispatchers.IO) {
        try {
            val eventList = loadEvents()
            eventList.getNextEvent()
        } catch (e: Exception) {
            null
        }
    }
    
    suspend fun getTodayEvents(): List<Event> = withContext(Dispatchers.IO) {
        try {
            val eventList = loadEvents()
            eventList.getTodayEvents()
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    suspend fun getTodayUpcomingEvents(): List<Event> = withContext(Dispatchers.IO) {
        try {
            val eventList = loadEvents()
            eventList.getTodayUpcomingEvents()
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    suspend fun getCurrentWeekEvents(): List<Event> = withContext(Dispatchers.IO) {
        try {
            val eventList = loadEvents()
            eventList.getCurrentWeekEvents()
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    suspend fun searchEvents(query: String): List<Event> = withContext(Dispatchers.IO) {
        try {
            val eventList = loadEvents()
            eventList.searchEvents(query)
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    suspend fun clearAllEvents(): Boolean = withContext(Dispatchers.IO) {
        try {
            if (eventsFile.exists()) {
                eventsFile.delete()
            }
            true
        } catch (e: Exception) {
            false
        }
    }
}