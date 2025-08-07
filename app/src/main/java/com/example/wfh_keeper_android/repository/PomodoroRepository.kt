package com.example.wfh_keeper_android.repository

import android.content.Context
import android.content.Intent
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.wfh_keeper_android.data.PomodoroSession
import com.example.wfh_keeper_android.data.PomodoroSettings
import com.example.wfh_keeper_android.service.PomodoroTimerService
import com.example.wfh_keeper_android.storage.PomodoroSessionManager
import com.example.wfh_keeper_android.storage.SettingsManager
import kotlinx.coroutines.*

class PomodoroRepository private constructor(context: Context) {
    private val applicationContext = context.applicationContext
    private val sessionManager = PomodoroSessionManager(context)
    private val settingsManager = SettingsManager(context)
    
    private val _currentSession = MutableLiveData<PomodoroSession?>()
    val currentSession: LiveData<PomodoroSession?> = _currentSession
    
    private val _pomodoroSettings = MutableLiveData<PomodoroSettings>()
    val pomodoroSettings: LiveData<PomodoroSettings> = _pomodoroSettings
    
    private val _sessionHistory = MutableLiveData<List<PomodoroSession>>()
    val sessionHistory: LiveData<List<PomodoroSession>> = _sessionHistory
    
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    
    init {
        loadSettings()
        loadCurrentSession()
        loadSessionHistory()
    }
    
    companion object {
        @Volatile
        private var INSTANCE: PomodoroRepository? = null
        
        fun getInstance(context: Context): PomodoroRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: PomodoroRepository(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
    
    // Session Management
    fun startNewSession(workDuration: Int? = null, breakDuration: Int? = null, repetitions: Int? = null) {
        val settings = _pomodoroSettings.value ?: PomodoroSettings()
        val session = PomodoroSession(
            workDuration = workDuration ?: settings.defaultWorkDuration,
            breakDuration = breakDuration ?: settings.defaultBreakDuration,
            repetitions = repetitions ?: settings.repetitions
        )
        
        session.start()
        sessionManager.saveCurrentSession(session)
        _currentSession.value = session
        
        // Start the foreground service for background timer functionality
        val serviceIntent = Intent(applicationContext, PomodoroTimerService::class.java).apply {
            action = PomodoroTimerService.ACTION_START_TIMER
        }
        applicationContext.startForegroundService(serviceIntent)
        
        // Don't start repository timer - let UI handle timer updates
    }
    
    fun pauseSession() {
        _currentSession.value?.let { session ->
            session.pause()
            sessionManager.saveCurrentSession(session)
            _currentSession.value = session
        }
    }
    
    fun resumeSession() {
        _currentSession.value?.let { session ->
            session.resume()
            sessionManager.saveCurrentSession(session)
            _currentSession.value = session
            
            // UI will handle timer updates
        }
    }
    
    fun endSession() {
        _currentSession.value?.let { session ->
            session.end()
            sessionManager.saveToHistory(session)
            sessionManager.clearCurrentSession()
            _currentSession.value = null
            
            loadSessionHistory()
        }
    }
    
    fun completeSession() {
        _currentSession.value?.let { session ->
            session.complete()
            sessionManager.saveToHistory(session)
            sessionManager.clearCurrentSession()
            _currentSession.value = null
            
            loadSessionHistory()
        }
    }
    
    fun updateCurrentSession(session: PomodoroSession) {
        sessionManager.saveCurrentSession(session)
        _currentSession.value = session
    }
    
    fun skipToNextPhase() {
        _currentSession.value?.let { session ->
            if (session.isActive) {
                val canContinue = session.switchPhase()
                sessionManager.saveCurrentSession(session)
                _currentSession.value = session
                
                if (!canContinue) {
                    // All cycles completed - session is done
                    completeSession()
                }
            }
        }
    }
    
    // Timer management is now handled by UI ViewModels
    
    // Settings Management
    fun updateSettings(settings: PomodoroSettings) {
        settingsManager.savePomodoroSettings(settings)
        _pomodoroSettings.value = settings
    }
    
    fun resetSettingsToDefault() {
        settingsManager.resetToDefault()
        loadSettings()
    }
    
    // Data Loading
    private fun loadCurrentSession() {
        val session = sessionManager.getCurrentSession()
        _currentSession.value = session
        
        // UI ViewModels will handle timer updates when they observe the session
    }
    
    private fun loadSettings() {
        val settings = settingsManager.loadPomodoroSettings()
        _pomodoroSettings.value = settings
    }
    
    private fun loadSessionHistory() {
        val history = sessionManager.getSessionHistory()
        _sessionHistory.value = history
    }
    
    // Statistics
    fun getCompletedSessionsCount(): Int {
        return sessionManager.getCompletedSessionsCount()
    }
    
    fun getTotalWorkTime(): Long {
        return sessionManager.getTotalWorkTime()
    }
    
    fun getSessionsForDate(timestamp: Long): List<PomodoroSession> {
        return sessionManager.getSessionsForDate(timestamp)
    }
    
    fun getTodaySessionsCount(): Int {
        return getSessionsForDate(System.currentTimeMillis()).size
    }
    
    fun hasActiveSession(): Boolean {
        return sessionManager.hasActiveSession()
    }
    
    fun getRemainingTime(): Long {
        return _currentSession.value?.getRemainingTime() ?: 0L
    }
    
    fun getCurrentPhaseProgress(): Float {
        val session = _currentSession.value ?: return 0f
        val totalTime = session.getCurrentPhaseDuration()
        val remainingTime = session.getRemainingTime()
        
        return if (totalTime > 0) {
            ((totalTime - remainingTime).toFloat() / totalTime.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }
    }
    
    fun isWorkPhase(): Boolean {
        return _currentSession.value?.isWorkTime ?: false
    }
    
    fun getCurrentCycle(): Int {
        return _currentSession.value?.currentCycle ?: 0
    }
    
    fun getTotalCycles(): Int {
        return _currentSession.value?.repetitions ?: 0
    }
    
    // Cleanup
    fun cleanup() {
        scope.cancel()
    }
}