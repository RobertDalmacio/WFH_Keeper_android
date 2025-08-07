package com.example.wfh_keeper_android.repository

import android.content.Context
import android.content.SharedPreferences
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData

class SettingsRepository private constructor(context: Context) {
    
    private val sharedPrefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    
    private val _workDurationSeconds = MutableLiveData<Int>()
    val workDurationSeconds: LiveData<Int> = _workDurationSeconds
    
    private val _breakDurationSeconds = MutableLiveData<Int>()
    val breakDurationSeconds: LiveData<Int> = _breakDurationSeconds
    
    private val _repetitions = MutableLiveData<Int>()
    val repetitions: LiveData<Int> = _repetitions
    
    init {
        loadSettings()
    }
    
    private fun loadSettings() {
        _workDurationSeconds.value = sharedPrefs.getInt(KEY_WORK_DURATION, DEFAULT_WORK_DURATION)
        _breakDurationSeconds.value = sharedPrefs.getInt(KEY_BREAK_DURATION, DEFAULT_BREAK_DURATION)
        _repetitions.value = sharedPrefs.getInt(KEY_REPETITIONS, DEFAULT_REPETITIONS)
    }
    
    fun updateWorkDuration(seconds: Int) {
        _workDurationSeconds.value = seconds
    }
    
    fun updateBreakDuration(seconds: Int) {
        _breakDurationSeconds.value = seconds
    }
    
    fun updateRepetitions(reps: Int) {
        _repetitions.value = reps
    }
    
    fun saveSettings() {
        val editor = sharedPrefs.edit()
        editor.putInt(KEY_WORK_DURATION, _workDurationSeconds.value ?: DEFAULT_WORK_DURATION)
        editor.putInt(KEY_BREAK_DURATION, _breakDurationSeconds.value ?: DEFAULT_BREAK_DURATION)
        editor.putInt(KEY_REPETITIONS, _repetitions.value ?: DEFAULT_REPETITIONS)
        editor.apply()
    }
    
    fun getWorkDurationFormatted(): String {
        val seconds = _workDurationSeconds.value ?: 0
        val minutes = seconds / 60
        val remainingSeconds = seconds % 60
        return String.format("%d:%02d", minutes, remainingSeconds)
    }
    
    fun getBreakDurationFormatted(): String {
        val seconds = _breakDurationSeconds.value ?: 0
        val minutes = seconds / 60
        val remainingSeconds = seconds % 60
        return String.format("%d:%02d", minutes, remainingSeconds)
    }
    
    companion object {
        private const val PREFS_NAME = "pomodoro_settings"
        private const val KEY_WORK_DURATION = "work_duration_seconds"
        private const val KEY_BREAK_DURATION = "break_duration_seconds"
        private const val KEY_REPETITIONS = "repetitions"
        
        private const val DEFAULT_WORK_DURATION = 25 * 60 // 25 minutes
        private const val DEFAULT_BREAK_DURATION = 5 * 60 // 5 minutes
        private const val DEFAULT_REPETITIONS = 4
        
        @Volatile
        private var INSTANCE: SettingsRepository? = null
        
        fun getInstance(context: Context): SettingsRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: SettingsRepository(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}