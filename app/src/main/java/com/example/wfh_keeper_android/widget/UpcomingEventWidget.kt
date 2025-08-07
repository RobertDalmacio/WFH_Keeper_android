package com.example.wfh_keeper_android.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.wfh_keeper_android.MainActivity
import com.example.wfh_keeper_android.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

/**
 * UpcomingEventWidget displays the next upcoming event on the home screen.
 * This widget provides at-a-glance information about the user's next scheduled event
 * including title, time, and location if available.
 */
class UpcomingEventWidget : AppWidgetProvider() {

    companion object {
        /**
         * Updates all widget instances when events are modified.
         * This method should be called whenever event data changes to ensure
         * widgets display the most current information.
         * 
         * @param context Context to use for sending the update broadcast
         */
        fun updateAllWidgets(context: Context) {
            val intent = Intent(context, UpcomingEventWidget::class.java).apply {
                action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
            }
            
            val appWidgetManager = AppWidgetManager.getInstance(context)  
            val widgetIds = appWidgetManager.getAppWidgetIds(
                android.content.ComponentName(context, UpcomingEventWidget::class.java)
            )
            
            intent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, widgetIds)
            context.sendBroadcast(intent)
        }
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        // Update all widget instances with current event data
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onEnabled(context: Context) {
        // First widget instance was placed on home screen
        super.onEnabled(context)
    }

    override fun onDisabled(context: Context) {
        // Last widget instance was removed from home screen
        super.onDisabled(context)
    }

    /**
     * Updates a single widget instance with current event data.
     */
    private fun updateAppWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int
    ) {
        // Create RemoteViews object for the widget layout
        val views = RemoteViews(context.packageName, R.layout.widget_upcoming_event_simple)
        
        // Set up click intent to open the app and navigate to Schedule Events
        val intent = Intent(context, MainActivity::class.java)
        intent.putExtra("navigate_to", "schedule_events")
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        val pendingIntent = PendingIntent.getActivity(
            context, 
            0, 
            intent, 
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.widget_title, pendingIntent)
        
        // Set up title arrow click (same as title)
        views.setOnClickPendingIntent(R.id.widget_title_arrow, pendingIntent)
        
        // Load and display event data
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val eventManager = com.example.wfh_keeper_android.storage.EventManager(context)
                val todayEvents = eventManager.getTodayEvents()
                
                // Switch back to main thread for UI updates
                kotlinx.coroutines.withContext(Dispatchers.Main) {
                    if (todayEvents.isNotEmpty()) {
                        // Show first 3 events
                        val eventsToShow = todayEvents.take(3)
                        
                        eventsToShow.forEachIndexed { index, event ->
                            val eventNum = index + 1
                            val timeFormatter = SimpleDateFormat("h:mm a", Locale.getDefault())
                            val startTime = timeFormatter.format(Date(event.startTime))
                            val endTime = timeFormatter.format(Date(event.endTime))
                            
                            // Set event data
                            views.setTextViewText(
                                context.resources.getIdentifier("widget_event_${eventNum}_title", "id", context.packageName),
                                event.title
                            )
                            views.setTextViewText(
                                context.resources.getIdentifier("widget_event_${eventNum}_time", "id", context.packageName),
                                "$startTime - $endTime"
                            )
                            
                            // Show location if available
                            if (event.location.isNotBlank()) {
                                views.setTextViewText(
                                    context.resources.getIdentifier("widget_event_${eventNum}_location", "id", context.packageName),
                                    event.location
                                )
                                views.setViewVisibility(
                                    context.resources.getIdentifier("widget_event_${eventNum}_location", "id", context.packageName),
                                    android.view.View.VISIBLE
                                )
                            } else {
                                views.setViewVisibility(
                                    context.resources.getIdentifier("widget_event_${eventNum}_location", "id", context.packageName),
                                    android.view.View.GONE
                                )
                            }
                            
                            // Set click handler for the event
                            val eventClickIntent = Intent(context, MainActivity::class.java)
                            eventClickIntent.putExtra("navigate_to", "schedule_events")
                            eventClickIntent.putExtra("event_id", event.eventId)
                            eventClickIntent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                            val eventPendingIntent = PendingIntent.getActivity(
                                context,
                                event.eventId.hashCode(), // Unique request code for each event
                                eventClickIntent,
                                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                            )
                            views.setOnClickPendingIntent(
                                context.resources.getIdentifier("widget_event_${eventNum}", "id", context.packageName),
                                eventPendingIntent
                            )
                            
                            // Show event container
                            views.setViewVisibility(
                                context.resources.getIdentifier("widget_event_${eventNum}", "id", context.packageName),
                                android.view.View.VISIBLE
                            )
                        }
                        
                        // Hide unused event containers
                        for (i in eventsToShow.size + 1..3) {
                            views.setViewVisibility(
                                context.resources.getIdentifier("widget_event_$i", "id", context.packageName),
                                android.view.View.GONE
                            )
                        }
                        
                        views.setViewVisibility(R.id.widget_no_events, android.view.View.GONE)
                    } else {
                        // No events - hide all event containers and show no events message
                        views.setViewVisibility(R.id.widget_event_1, android.view.View.GONE)
                        views.setViewVisibility(R.id.widget_event_2, android.view.View.GONE)
                        views.setViewVisibility(R.id.widget_event_3, android.view.View.GONE)
                        views.setViewVisibility(R.id.widget_no_events, android.view.View.VISIBLE)
                        
                        // Set click handler for no events message to navigate to events screen
                        views.setOnClickPendingIntent(R.id.widget_no_events, pendingIntent)
                    }
                    
                    // Update the widget
                    appWidgetManager.updateAppWidget(appWidgetId, views)
                }
                
            } catch (e: Exception) {
                kotlinx.coroutines.withContext(Dispatchers.Main) {
                    views.setViewVisibility(R.id.widget_event_1, android.view.View.GONE)
                    views.setViewVisibility(R.id.widget_event_2, android.view.View.GONE)
                    views.setViewVisibility(R.id.widget_event_3, android.view.View.GONE)
                    views.setViewVisibility(R.id.widget_no_events, android.view.View.VISIBLE)
                    views.setTextViewText(R.id.widget_no_events, "Error: ${e.message}")
                    
                    // Set click handler for error message to navigate to events screen
                    views.setOnClickPendingIntent(R.id.widget_no_events, pendingIntent)
                    
                    appWidgetManager.updateAppWidget(appWidgetId, views)
                }
            }
        }
    }
}