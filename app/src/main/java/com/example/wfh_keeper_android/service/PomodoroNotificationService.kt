package com.example.wfh_keeper_android.service

import android.app.*
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.wfh_keeper_android.MainActivity
import com.example.wfh_keeper_android.R
import com.example.wfh_keeper_android.data.PomodoroSession

// Manages all notification stuff for the Pomodoro timer
// Shows persistent notifications with control buttons, handles completion alerts
class PomodoroNotificationService {

    companion object {
        // Notification constants
        private const val CHANNEL_ID = "pomodoro_timer_channel"
        private const val CHANNEL_NAME = "Pomodoro Timer"
        private const val CHANNEL_DESCRIPTION = "Notifications for active Pomodoro sessions"
        private const val NOTIFICATION_ID = 1001

        // Actions for notification buttons
        const val ACTION_PAUSE = "com.example.wfh_keeper_android.ACTION_PAUSE"
        const val ACTION_RESUME = "com.example.wfh_keeper_android.ACTION_RESUME"
        const val ACTION_STOP = "com.example.wfh_keeper_android.ACTION_STOP"
        const val ACTION_SKIP = "com.example.wfh_keeper_android.ACTION_SKIP"
    }

    private val context: Context
    private val notificationManager: NotificationManagerCompat

    // Initialize and create notification channel
    constructor(context: Context) {
        this.context = context
        this.notificationManager = NotificationManagerCompat.from(context)
        createNotificationChannel()
    }

    // Create notification channel (required for Android 8+)
    private fun createNotificationChannel() {
        // Only create channels on Android O+ devices
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_LOW // Low importance to avoid interrupting user
            ).apply {
                description = CHANNEL_DESCRIPTION
                // Disable sound and vibration for timer notifications
                setSound(null, null)
                enableVibration(false)
                // Allow the notification to show on lock screen
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                // Set channel light color to match app theme
                lightColor = 0xFF5C7CFA.toInt()
                enableLights(false) // Don't use notification light
            }

            val systemNotificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            systemNotificationManager.createNotificationChannel(channel)
        }
    }

    // Update the persistent notification with current timer info
    fun showSessionNotification(session: PomodoroSession, remainingTimeText: String) {

        // Build notification content based on current timer phase
        val contentTitle = context.getString(R.string.pomodoro_notification_title)
        val contentText = if (session.isWorkTime) {
            context.getString(R.string.pomodoro_notification_work, remainingTimeText)
        } else {
            context.getString(R.string.pomodoro_notification_break, remainingTimeText)
        }

        // Create intent to open the app when notification is tapped
        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val openAppPendingIntent = PendingIntent.getActivity(
            context,
            0,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Build the notification with actions based on session state
        val notificationBuilder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notifications_black_24dp) // Use existing notification icon
            .setContentTitle(contentTitle)
            .setContentText(contentText)
            .setContentIntent(openAppPendingIntent)
            .setOngoing(true) // Make notification persistent (non-dismissible)
            .setAutoCancel(false) // Prevent auto-dismiss when tapped
            .setPriority(NotificationCompat.PRIORITY_LOW) // Low priority to avoid interruption
            .setCategory(NotificationCompat.CATEGORY_PROGRESS) // Categorize as progress notification
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC) // Show on lock screen
            .setColor(0xFF5C7CFA.toInt()) // Set accent color for notification (blue)
            .setColorized(false) // Don't colorize the entire notification

        // Add action buttons based on current session state
        when (session.status) {
            PomodoroSession.PomodoroStatus.RUNNING -> {
                // Session is running - add pause, skip, and stop actions
                addPauseAction(notificationBuilder)
                addSkipAction(notificationBuilder)
                addStopAction(notificationBuilder)
            }
            PomodoroSession.PomodoroStatus.PAUSED -> {
                // Session is paused - add resume, skip, and stop actions
                addResumeAction(notificationBuilder)
                addSkipAction(notificationBuilder)
                addStopAction(notificationBuilder)
            }
            else -> {
                // Other states - only show stop action
                addStopAction(notificationBuilder)
            }
        }

        // Display or update the notification with permission check
        if (hasNotificationPermission()) {
            notificationManager.notify(NOTIFICATION_ID, notificationBuilder.build())
        }
    }

    // Build notification for foreground service (doesn't show it yet)
    fun createSessionNotification(session: PomodoroSession, remainingTimeText: String): android.app.Notification {

        val contentTitle = context.getString(R.string.pomodoro_notification_title)
        val contentText = if (session.isWorkTime) {
            context.getString(R.string.pomodoro_notification_work, remainingTimeText)
        } else {
            context.getString(R.string.pomodoro_notification_break, remainingTimeText)
        }

        // Create intent to open the app when notification is tapped
        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val openAppPendingIntent = PendingIntent.getActivity(
            context,
            0,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Build the notification with actions based on session state
        val notificationBuilder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notifications_black_24dp)
            .setContentTitle(contentTitle)
            .setContentText(contentText)
            .setContentIntent(openAppPendingIntent)
            .setOngoing(true)
            .setAutoCancel(false)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setColor(0xFF5C7CFA.toInt())
            .setColorized(false)

        // Add action buttons based on current session state
        when (session.status) {
            PomodoroSession.PomodoroStatus.RUNNING -> {
                addPauseAction(notificationBuilder)
                addSkipAction(notificationBuilder)
                addStopAction(notificationBuilder)
            }
            PomodoroSession.PomodoroStatus.PAUSED -> {
                addResumeAction(notificationBuilder)
                addSkipAction(notificationBuilder)
                addStopAction(notificationBuilder)
            }
            else -> {
                addStopAction(notificationBuilder)
            }
        }

        return notificationBuilder.build()
    }

    // Add pause button to notification
    private fun addPauseAction(builder: NotificationCompat.Builder) {
        val pauseIntent = Intent(context, PomodoroNotificationReceiver::class.java).apply {
            action = ACTION_PAUSE
        }
        val pausePendingIntent = PendingIntent.getBroadcast(
            context,
            1,
            pauseIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        builder.addAction(
            R.drawable.ic_notification_pause,
            context.getString(R.string.pomodoro_notification_pause),
            pausePendingIntent
        )
    }

    // Add resume button to notification
    private fun addResumeAction(builder: NotificationCompat.Builder) {
        val resumeIntent = Intent(context, PomodoroNotificationReceiver::class.java).apply {
            action = ACTION_RESUME
        }
        val resumePendingIntent = PendingIntent.getBroadcast(
            context,
            2,
            resumeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        builder.addAction(
            R.drawable.ic_notification_play,
            context.getString(R.string.pomodoro_notification_resume),
            resumePendingIntent
        )
    }

    // Add skip button to notification
    private fun addSkipAction(builder: NotificationCompat.Builder) {
        val skipIntent = Intent(context, PomodoroNotificationReceiver::class.java).apply {
            action = ACTION_SKIP
        }
        val skipPendingIntent = PendingIntent.getBroadcast(
            context,
            4,
            skipIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        builder.addAction(
            R.drawable.ic_notification_skip,
            context.getString(R.string.pomodoro_notification_skip),
            skipPendingIntent
        )
    }

    // Add stop button to notification
    private fun addStopAction(builder: NotificationCompat.Builder) {
        val stopIntent = Intent(context, PomodoroNotificationReceiver::class.java).apply {
            action = ACTION_STOP
        }
        val stopPendingIntent = PendingIntent.getBroadcast(
            context,
            3,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        builder.addAction(
            R.drawable.ic_notification_stop,
            context.getString(R.string.pomodoro_notification_stop),
            stopPendingIntent
        )
    }

    // Hide the persistent notification when timer ends
    fun dismissNotification() {
        notificationManager.cancel(NOTIFICATION_ID)
    }

    // Check if we can post notifications (Android 13+ requires explicit permission)
    private fun hasNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            // For Android 12 and below, permission is granted by default
            true
        }
    }

    // Show completion notification when work/break phase finishes
    fun showPhaseCompletionNotification(isWorkPhaseCompleted: Boolean) {
        val title = if (isWorkPhaseCompleted) {
            context.getString(R.string.work_phase_completed_title)
        } else {
            context.getString(R.string.break_phase_completed_title)
        }

        val message = if (isWorkPhaseCompleted) {
            context.getString(R.string.work_phase_completed_message)
        } else {
            context.getString(R.string.break_phase_completed_message)
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notifications_black_24dp)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true) // Auto-dismiss when tapped
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .build()

        // Use different notification ID to avoid conflicts with persistent notification
        if (hasNotificationPermission()) {
            notificationManager.notify(NOTIFICATION_ID + 1, notification)
        }
    }

    // Show congratulations notification when all cycles are done
    fun showSessionCompletionNotification(completedCycles: Int, totalWorkTime: Int) {
        val title = context.getString(R.string.session_completed)
        val message = "Completed $completedCycles cycles ($totalWorkTime minutes of focus time)"

        val openAppIntent = Intent(context, MainActivity::class.java)
        val openAppPendingIntent = PendingIntent.getActivity(
            context,
            0,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notifications_black_24dp)
            .setContentTitle(title)
            .setContentText(message)
            .setContentIntent(openAppPendingIntent)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .build()

        // Use different notification ID for completion notifications
        if (hasNotificationPermission()) {
            notificationManager.notify(NOTIFICATION_ID + 2, notification)
        }
    }
}