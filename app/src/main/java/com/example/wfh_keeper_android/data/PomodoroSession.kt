package com.example.wfh_keeper_android.data

import java.util.*

/**
 * Represents a Pomodoro session with work/break cycles.
 * 
 * Handles timing, pausing, and state tracking for the timer.
 * Default is 25min work, 5min break, 4 cycles.
 */
data class PomodoroSession(
    val sessionId: String = UUID.randomUUID().toString(),
    val startTime: Long = System.currentTimeMillis(),
    var endTime: Long? = null,
    val workDuration: Int = 1500, // 25 minutes in seconds
    val breakDuration: Int = 300, // 5 minutes in seconds
    val repetitions: Int = 4, // how many cycles to do
    var isActive: Boolean = false,
    var status: PomodoroStatus = PomodoroStatus.STOPPED,
    var currentCycle: Int = 1,
    var isWorkTime: Boolean = true,
    var pausedAt: Long? = null,
    var totalPausedTime: Long = 0L,
    var phaseStartTime: Long = System.currentTimeMillis()
) {
    
    // Timer states
    enum class PomodoroStatus {
        RUNNING,    // Timer is counting down
        PAUSED,     // Can be resumed
        STOPPED,    // User stopped it early  
        COMPLETED   // Finished all cycles
    }
    
    // Start a new session (always begins with work phase)
    fun start() {
        isActive = true
        status = PomodoroStatus.RUNNING
        isWorkTime = true
        currentCycle = 1
        pausedAt = null
        totalPausedTime = 0L
        phaseStartTime = System.currentTimeMillis()
    }
    
    // Pause the timer
    fun pause() {
        if (status == PomodoroStatus.RUNNING) {
            status = PomodoroStatus.PAUSED
            pausedAt = System.currentTimeMillis()
        }
    }
    
    // Resume from pause
    fun resume() {
        if (status == PomodoroStatus.PAUSED && pausedAt != null) {
            status = PomodoroStatus.RUNNING
            totalPausedTime += System.currentTimeMillis() - pausedAt!!
            pausedAt = null
        }
    }
    
    // Stop the session early
    fun end() {
        isActive = false
        status = PomodoroStatus.STOPPED
        endTime = System.currentTimeMillis()
        pausedAt = null
    }
    
    // Mark as completed (all cycles done)
    fun complete() {
        isActive = false
        status = PomodoroStatus.COMPLETED
        endTime = System.currentTimeMillis()
        pausedAt = null
    }
    
    // Get time remaining in current phase (work or break)
    fun getRemainingTime(): Long {
        if (!isActive) return 0L
        
        val currentPhaseDuration = if (isWorkTime) workDuration * 1000L else breakDuration * 1000L
        
        if (status == PomodoroStatus.PAUSED) {
            // Calculate time left when we paused
            val pauseTime = pausedAt ?: System.currentTimeMillis()
            val elapsed = pauseTime - phaseStartTime - totalPausedTime
            return maxOf(0L, currentPhaseDuration - elapsed)
        }
        
        // Currently running - calculate remaining time
        val currentTime = System.currentTimeMillis()
        val elapsed = currentTime - phaseStartTime - totalPausedTime
        
        return maxOf(0L, currentPhaseDuration - elapsed)
    }
    
    // Duration of current phase in milliseconds
    fun getCurrentPhaseDuration(): Long {
        return if (isWorkTime) workDuration * 1000L else breakDuration * 1000L
    }
    
    // Check if current phase is finished
    fun shouldSwitchPhase(): Boolean {
        return getRemainingTime() <= 0L
    }
    
    // Switch to next phase (work->break->work, etc.)
    fun switchPhase(): Boolean {
        if (isWorkTime) {
            // Work time ended, switch to break
            isWorkTime = false
            phaseStartTime = System.currentTimeMillis()
            totalPausedTime = 0L
            return true
        } else {
            // Break ended, start next cycle or finish session
            if (currentCycle < repetitions) {
                currentCycle++
                isWorkTime = true
                phaseStartTime = System.currentTimeMillis()
                totalPausedTime = 0L
                return true
            } else {
                // Done with all cycles
                complete()
                return false
            }
        }
    }
}