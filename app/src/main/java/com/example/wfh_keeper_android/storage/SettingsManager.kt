package com.example.wfh_keeper_android.storage

import android.content.Context
import android.content.SharedPreferences
import com.example.wfh_keeper_android.data.PomodoroSettings

class SettingsManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    
    companion object {
        private const val PREFS_NAME = "pomodoro_settings_prefs"
        private const val KEY_WORK_DURATION = "work_duration"
        private const val KEY_BREAK_DURATION = "break_duration"
        private const val KEY_LONG_BREAK_DURATION = "long_break_duration"
        private const val KEY_REPETITIONS = "repetitions"
        private const val KEY_ENABLE_NOTIFICATIONS = "enable_notifications"
        private const val KEY_ENABLE_VIBRATION = "enable_vibration"
        private const val KEY_ENABLE_SOUNDS = "enable_sounds"
        private const val KEY_AUTO_START_BREAKS = "auto_start_breaks"
        private const val KEY_AUTO_START_WORK = "auto_start_work"
        
        // App settings
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_FIRST_LAUNCH = "first_launch"
        private const val KEY_WIDGET_UPDATE_INTERVAL = "widget_update_interval"
    }
    
    fun savePomodoroSettings(settings: PomodoroSettings) {
        prefs.edit().apply {
            putInt(KEY_WORK_DURATION, settings.defaultWorkDuration)
            putInt(KEY_BREAK_DURATION, settings.defaultBreakDuration)
            putInt(KEY_LONG_BREAK_DURATION, settings.defaultLongBreakDuration)
            putInt(KEY_REPETITIONS, settings.repetitions)
            putBoolean(KEY_ENABLE_NOTIFICATIONS, settings.enableNotifications)
            putBoolean(KEY_ENABLE_VIBRATION, settings.enableVibration)
            putBoolean(KEY_ENABLE_SOUNDS, settings.enableSounds)
            putBoolean(KEY_AUTO_START_BREAKS, settings.autoStartBreaks)
            putBoolean(KEY_AUTO_START_WORK, settings.autoStartWork)
            apply()
        }
    }
    
    fun loadPomodoroSettings(): PomodoroSettings {
        val defaultSettings = PomodoroSettings()
        
        return PomodoroSettings(
            defaultWorkDuration = prefs.getInt(KEY_WORK_DURATION, defaultSettings.defaultWorkDuration),
            defaultBreakDuration = prefs.getInt(KEY_BREAK_DURATION, defaultSettings.defaultBreakDuration),
            defaultLongBreakDuration = prefs.getInt(KEY_LONG_BREAK_DURATION, defaultSettings.defaultLongBreakDuration),
            repetitions = prefs.getInt(KEY_REPETITIONS, defaultSettings.repetitions),
            enableNotifications = prefs.getBoolean(KEY_ENABLE_NOTIFICATIONS, defaultSettings.enableNotifications),
            enableVibration = prefs.getBoolean(KEY_ENABLE_VIBRATION, defaultSettings.enableVibration),
            enableSounds = prefs.getBoolean(KEY_ENABLE_SOUNDS, defaultSettings.enableSounds),
            autoStartBreaks = prefs.getBoolean(KEY_AUTO_START_BREAKS, defaultSettings.autoStartBreaks),
            autoStartWork = prefs.getBoolean(KEY_AUTO_START_WORK, defaultSettings.autoStartWork)
        )
    }
    
    fun updateSettings(
        workDuration: Int? = null,
        breakDuration: Int? = null,
        longBreakDuration: Int? = null,
        repetitions: Int? = null,
        enableNotifications: Boolean? = null,
        enableVibration: Boolean? = null,
        enableSounds: Boolean? = null,
        autoStartBreaks: Boolean? = null,
        autoStartWork: Boolean? = null
    ) {
        val currentSettings = loadPomodoroSettings()
        val updatedSettings = currentSettings.updateSettings(
            workDuration = workDuration,
            breakDuration = breakDuration,
            longBreakDuration = longBreakDuration,
            repetitions = repetitions,
            enableNotifications = enableNotifications,
            enableVibration = enableVibration,
            enableSounds = enableSounds,
            autoStartBreaks = autoStartBreaks,
            autoStartWork = autoStartWork
        )
        savePomodoroSettings(updatedSettings)
    }
    
    fun resetToDefault() {
        savePomodoroSettings(PomodoroSettings())
    }
    
    // App-wide settings
    fun setThemeMode(mode: Int) {
        prefs.edit().putInt(KEY_THEME_MODE, mode).apply()
    }
    
    fun getThemeMode(): Int {
        return prefs.getInt(KEY_THEME_MODE, 0) // 0 = System default
    }
    
    fun setFirstLaunch(isFirstLaunch: Boolean) {
        prefs.edit().putBoolean(KEY_FIRST_LAUNCH, isFirstLaunch).apply()
    }
    
    fun isFirstLaunch(): Boolean {
        return prefs.getBoolean(KEY_FIRST_LAUNCH, true)
    }
    
    fun setWidgetUpdateInterval(intervalMinutes: Int) {
        prefs.edit().putInt(KEY_WIDGET_UPDATE_INTERVAL, intervalMinutes).apply()
    }
    
    fun getWidgetUpdateInterval(): Int {
        return prefs.getInt(KEY_WIDGET_UPDATE_INTERVAL, 15) // Default 15 minutes
    }
    
}