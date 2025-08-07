package com.example.wfh_keeper_android.storage

import android.content.Context
import android.content.SharedPreferences
import com.example.wfh_keeper_android.data.PomodoroSession
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class PomodoroSessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val gson = Gson()
    
    companion object {
        private const val PREFS_NAME = "pomodoro_session_prefs"
        private const val KEY_CURRENT_SESSION = "current_session"
        private const val KEY_SESSION_HISTORY = "session_history"
        private const val MAX_HISTORY_SIZE = 50
    }
    
    fun saveCurrentSession(session: PomodoroSession?) {
        val editor = prefs.edit()
        if (session != null) {
            val json = gson.toJson(session)
            editor.putString(KEY_CURRENT_SESSION, json)
        } else {
            editor.remove(KEY_CURRENT_SESSION)
        }
        editor.apply()
    }
    
    fun getCurrentSession(): PomodoroSession? {
        val json = prefs.getString(KEY_CURRENT_SESSION, null)
        return if (json != null) {
            try {
                gson.fromJson(json, PomodoroSession::class.java)
            } catch (e: Exception) {
                null
            }
        } else {
            null
        }
    }
    
    fun clearCurrentSession() {
        prefs.edit().remove(KEY_CURRENT_SESSION).apply()
    }
    
    fun saveToHistory(session: PomodoroSession) {
        val history = getSessionHistory().toMutableList()
        
        // Add the completed session to history
        history.add(0, session)
        
        // Keep only the most recent sessions
        if (history.size > MAX_HISTORY_SIZE) {
            history.removeAt(history.size - 1)
        }
        
        val json = gson.toJson(history)
        prefs.edit().putString(KEY_SESSION_HISTORY, json).apply()
    }
    
    fun getSessionHistory(): List<PomodoroSession> {
        val json = prefs.getString(KEY_SESSION_HISTORY, null)
        return if (json != null) {
            try {
                val type = object : TypeToken<List<PomodoroSession>>() {}.type
                gson.fromJson(json, type) ?: emptyList()
            } catch (e: Exception) {
                emptyList()
            }
        } else {
            emptyList()
        }
    }
    
    fun getCompletedSessionsCount(): Int {
        return getSessionHistory().count { it.status == PomodoroSession.PomodoroStatus.COMPLETED }
    }
    
    fun getTotalWorkTime(): Long {
        return getSessionHistory()
            .filter { it.status == PomodoroSession.PomodoroStatus.COMPLETED }
            .sumOf { it.workDuration * it.repetitions * 60 * 1000L }
    }
    
    fun getSessionsForDate(timestamp: Long): List<PomodoroSession> {
        val startOfDay = timestamp - (timestamp % (24 * 60 * 60 * 1000))
        val endOfDay = startOfDay + (24 * 60 * 60 * 1000)
        
        return getSessionHistory().filter { session ->
            session.startTime in startOfDay until endOfDay
        }
    }
    
    fun clearHistory() {
        prefs.edit().remove(KEY_SESSION_HISTORY).apply()
    }
    
    fun hasActiveSession(): Boolean {
        val session = getCurrentSession()
        return session?.isActive == true
    }
    
    fun getActiveSessionRemainingTime(): Long {
        val session = getCurrentSession()
        return session?.getRemainingTime() ?: 0L
    }
}