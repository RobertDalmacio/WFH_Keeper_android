package com.example.wfh_keeper_android.ui.events

import com.example.wfh_keeper_android.data.Event

sealed class EventListItem {
    data class DateHeader(val date: String) : EventListItem()
    data class EventItem(val event: Event) : EventListItem()
}