package com.example.wfh_keeper_android.ui.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import com.example.wfh_keeper_android.repository.SettingsRepository

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepository = SettingsRepository.getInstance(application)

    val workDurationSeconds: LiveData<Int> = settingsRepository.workDurationSeconds
    val breakDurationSeconds: LiveData<Int> = settingsRepository.breakDurationSeconds
    val repetitions: LiveData<Int> = settingsRepository.repetitions

    fun updateWorkDuration(seconds: Int) {
        settingsRepository.updateWorkDuration(seconds)
    }

    fun updateBreakDuration(seconds: Int) {
        settingsRepository.updateBreakDuration(seconds)
    }

    fun updateRepetitions(reps: Int) {
        settingsRepository.updateRepetitions(reps)
    }

    fun saveSettings() {
        settingsRepository.saveSettings()
    }

    fun getWorkDurationFormatted(): String {
        return settingsRepository.getWorkDurationFormatted()
    }

    fun getBreakDurationFormatted(): String {
        return settingsRepository.getBreakDurationFormatted()
    }
}