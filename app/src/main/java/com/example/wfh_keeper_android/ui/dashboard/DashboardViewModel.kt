package com.example.wfh_keeper_android.ui.dashboard

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.wfh_keeper_android.data.Event
import com.example.wfh_keeper_android.repository.EventRepository
import com.example.wfh_keeper_android.repository.SettingsRepository

class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val eventRepository = EventRepository.getInstance(application)
    private val settingsRepository = SettingsRepository.getInstance(application)

    // Access to event data from repository
    val todayUpcomingEvents: LiveData<List<Event>> = eventRepository.todayUpcomingEvents
    val nextEvent: LiveData<Event?> = eventRepository.nextEvent

    // Access to timer settings from repository
    val workDurationSeconds: LiveData<Int> = settingsRepository.workDurationSeconds
    val breakDurationSeconds: LiveData<Int> = settingsRepository.breakDurationSeconds
    val repetitions: LiveData<Int> = settingsRepository.repetitions

    private val _text = MutableLiveData<String>().apply {
        value = "This is dashboard Fragment"
    }
    val text: LiveData<String> = _text

    init {
        // Trigger data loading when ViewModel is created
        eventRepository.loadAllData()
    }

    fun getWorkDurationFormatted(): String {
        return settingsRepository.getWorkDurationFormatted()
    }

    fun getBreakDurationFormatted(): String {
        return settingsRepository.getBreakDurationFormatted()
    }
}