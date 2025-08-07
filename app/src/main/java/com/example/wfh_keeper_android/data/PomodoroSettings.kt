package com.example.wfh_keeper_android.data

// Configuration for Pomodoro timer durations and settings
data class PomodoroSettings(
    val defaultWorkDuration: Int = 1500, // seconds (25 minutes)
    val defaultBreakDuration: Int = 300, // seconds (5 minutes)
    val defaultLongBreakDuration: Int = 900, // seconds (15 minutes, after every 4 cycles)
    val repetitions: Int = 4, // number of cycles
    val enableNotifications: Boolean = true,
    val enableVibration: Boolean = true,
    val enableSounds: Boolean = true,
    val autoStartBreaks: Boolean = false,
    val autoStartWork: Boolean = false
) {
    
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
    ): PomodoroSettings {
        return this.copy(
            defaultWorkDuration = workDuration ?: this.defaultWorkDuration,
            defaultBreakDuration = breakDuration ?: this.defaultBreakDuration,
            defaultLongBreakDuration = longBreakDuration ?: this.defaultLongBreakDuration,
            repetitions = repetitions ?: this.repetitions,
            enableNotifications = enableNotifications ?: this.enableNotifications,
            enableVibration = enableVibration ?: this.enableVibration,
            enableSounds = enableSounds ?: this.enableSounds,
            autoStartBreaks = autoStartBreaks ?: this.autoStartBreaks,
            autoStartWork = autoStartWork ?: this.autoStartWork
        )
    }
    
    fun resetToDefault(): PomodoroSettings {
        return PomodoroSettings()
    }
    
    fun isValid(): Boolean {
        return defaultWorkDuration > 0 &&
                defaultBreakDuration > 0 &&
                defaultLongBreakDuration > 0 &&
                repetitions > 0
    }
    
    companion object {
        // Convert minutes/seconds to total seconds and vice versa
        fun minutesToSeconds(minutes: Int, seconds: Int = 0): Int = (minutes * 60) + seconds
        
        fun secondsToMinutesAndSeconds(totalSeconds: Int): Pair<Int, Int> {
            val minutes = totalSeconds / 60
            val seconds = totalSeconds % 60
            return Pair(minutes, seconds)
        }
    }
}