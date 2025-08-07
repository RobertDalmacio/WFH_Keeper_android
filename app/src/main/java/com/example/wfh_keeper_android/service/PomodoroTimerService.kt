package com.example.wfh_keeper_android.service

import android.app.Service
import android.content.Intent
import android.os.IBinder
import androidx.lifecycle.Observer
import com.example.wfh_keeper_android.data.PomodoroSession
import com.example.wfh_keeper_android.repository.PomodoroRepository
import kotlinx.coroutines.*

// Foreground service that keeps the timer running in the background
// Manages notifications and handles timer state changes
class PomodoroTimerService : Service() {

    // Repository for accessing timer data and operations
    private lateinit var pomodoroRepository: PomodoroRepository
    
    // Notification service for managing persistent notifications
    private lateinit var notificationService: PomodoroNotificationService
    
    // Coroutine scope for background operations
    private val serviceScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    
    // Observer for watching session changes
    private var sessionObserver: Observer<PomodoroSession?>? = null
    
    // Job for periodic timer updates
    private var timerUpdateJob: Job? = null

    companion object {
        const val ACTION_START_TIMER = "ACTION_START_TIMER"
        const val ACTION_PAUSE_TIMER = "ACTION_PAUSE_TIMER"
        const val ACTION_RESUME_TIMER = "ACTION_RESUME_TIMER"
        const val ACTION_STOP_TIMER = "ACTION_STOP_TIMER"
        const val ACTION_SKIP_TIMER = "ACTION_SKIP_TIMER"
        
        private const val NOTIFICATION_ID = 1001
    }

    override fun onCreate() {
        super.onCreate()
        
        // Initialize repository and notification service
        pomodoroRepository = PomodoroRepository.getInstance(application)
        notificationService = PomodoroNotificationService(this)
        
        // Set up observer for session changes
        setupSessionObserver()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // Handle different actions sent to the service
        when (intent?.action) {
            ACTION_START_TIMER -> {
                // Timer started from app - ensure service is running
                startForegroundServiceIfNeeded()
            }
            ACTION_PAUSE_TIMER -> {
                // Pause action from notification
                pomodoroRepository.pauseSession()
            }
            ACTION_RESUME_TIMER -> {
                // Resume action from notification
                pomodoroRepository.resumeSession()
            }
            ACTION_STOP_TIMER -> {
                // Stop action from notification
                pomodoroRepository.endSession()
                stopSelf()
            }
            ACTION_SKIP_TIMER -> {
                // Skip action from notification
                pomodoroRepository.skipToNextPhase()
            }
        }
        
        // Return START_STICKY to restart service if killed by system
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? {
        // This service doesn't support binding
        return null
    }

    /**
     * Sets up an observer to watch for changes in the current Pomodoro session.
     * This observer manages the service lifecycle and notification updates.
     */
    private fun setupSessionObserver() {
        sessionObserver = Observer { session ->
            if (session != null && session.isActive) {
                // Session is active - start foreground service and timer updates
                startForegroundServiceIfNeeded()
                startTimerUpdates()
            } else {
                // No active session - stop service
                stopTimerUpdates()
                stopSelf()
            }
        }
        
        // Observe session changes on the main thread
        pomodoroRepository.currentSession.observeForever(sessionObserver!!)
    }

    /**
     * Starts the service in foreground mode with a persistent notification.
     * This prevents the system from killing the service during timer operation.
     */
    private fun startForegroundServiceIfNeeded() {
        val session = pomodoroRepository.currentSession.value
        if (session != null && session.isActive) {
            val remainingTime = session.getRemainingTime()
            val remainingTimeText = formatTime(remainingTime)
            
            // Create and show the foreground notification
            notificationService.showSessionNotification(session, remainingTimeText)
            
            // Start foreground service
            startForeground(NOTIFICATION_ID, notificationService.createSessionNotification(session, remainingTimeText))
        }
    }

    /**
     * Starts periodic timer updates to refresh the notification content.
     * Updates the notification every second with current remaining time.
     */
    private fun startTimerUpdates() {
        // Cancel any existing timer updates
        stopTimerUpdates()
        
        timerUpdateJob = serviceScope.launch {
            while (isActive) {
                val currentSession = pomodoroRepository.currentSession.value
                if (currentSession != null && currentSession.isActive) {
                    // Update notification with current remaining time
                    val remainingTime = currentSession.getRemainingTime()
                    val remainingTimeText = formatTime(remainingTime)
                    
                    notificationService.showSessionNotification(currentSession, remainingTimeText)
                    
                    // Check if phase should switch
                    if (currentSession.shouldSwitchPhase()) {
                        val canContinue = currentSession.switchPhase()
                        if (!canContinue) {
                            // Session completed
                            handleSessionCompletion(currentSession)
                            break
                        } else {
                            // Phase switched - show completion notification
                            val isWorkCompleted = !currentSession.isWorkTime // Phase just switched
                            notificationService.showPhaseCompletionNotification(isWorkCompleted)
                        }
                    }
                    
                    // Wait 1 second before next update
                    delay(1000)
                } else {
                    // Session ended, break the loop
                    break
                }
            }
        }
    }

    /**
     * Stops the periodic timer updates.
     */
    private fun stopTimerUpdates() {
        timerUpdateJob?.cancel()
        timerUpdateJob = null
    }

    /**
     * Handles session completion by showing completion notification and updating repository.
     */
    private fun handleSessionCompletion(session: PomodoroSession) {
        // Calculate session statistics
        val completedCycles = session.repetitions
        val totalWorkTime = session.workDuration * completedCycles
        
        // Show completion notification
        notificationService.showSessionCompletionNotification(completedCycles, totalWorkTime)
        
        // Complete the session in repository
        pomodoroRepository.completeSession()
        
        // Stop the service
        stopSelf()
    }

    /**
     * Formats time in milliseconds to MM:SS format.
     */
    private fun formatTime(timeMs: Long): String {
        val minutes = (timeMs / 1000) / 60
        val seconds = (timeMs / 1000) % 60
        return String.format("%02d:%02d", minutes, seconds)
    }

    override fun onDestroy() {
        super.onDestroy()
        
        // Clean up resources
        stopTimerUpdates()
        serviceScope.cancel()
        
        // Remove observer
        sessionObserver?.let { observer ->
            pomodoroRepository.currentSession.removeObserver(observer)
        }
        
        // Dismiss notification
        notificationService.dismissNotification()
        
        // Clean up repository
        pomodoroRepository.cleanup()
    }
}