package com.example.wfh_keeper_android.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

// Handles notification button taps - forwards actions to the timer service
class PomodoroNotificationReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        // Create intent to communicate with the timer service
        val serviceIntent = Intent(context, PomodoroTimerService::class.java)
        
        // Handle different notification actions
        when (intent.action) {
            PomodoroNotificationService.ACTION_PAUSE -> {
                // User clicked pause button in notification
                serviceIntent.action = PomodoroTimerService.ACTION_PAUSE_TIMER
                context.startService(serviceIntent)
            }
            
            PomodoroNotificationService.ACTION_RESUME -> {
                // User clicked resume button in notification
                serviceIntent.action = PomodoroTimerService.ACTION_RESUME_TIMER
                context.startService(serviceIntent)
            }
            
            PomodoroNotificationService.ACTION_STOP -> {
                // User clicked stop button in notification
                serviceIntent.action = PomodoroTimerService.ACTION_STOP_TIMER
                context.startService(serviceIntent)
            }
            
            PomodoroNotificationService.ACTION_SKIP -> {
                // User clicked skip button in notification
                serviceIntent.action = PomodoroTimerService.ACTION_SKIP_TIMER
                context.startService(serviceIntent)
            }
        }
    }
}