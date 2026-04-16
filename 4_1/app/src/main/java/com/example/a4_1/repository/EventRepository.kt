package com.example.a4_1.repository

import androidx.lifecycle.LiveData
import com.example.a4_1.data.Event
import com.example.a4_1.data.EventDao

class EventRepository(private val eventDao: EventDao) {
    fun getAllUpcomingEventsSortedByDate(): LiveData<List<Event>> {
        return eventDao.getAllUpcomingEventsSortedByDate(System.currentTimeMillis())
    }

    suspend fun insertEvent(event: Event) {
        eventDao.insertEvent(event)
    }

    suspend fun updateEvent(event: Event) {
        eventDao.updateEvent(event)
    }

    suspend fun deleteEvent(event: Event) {
        eventDao.deleteEvent(event)
    }
}
