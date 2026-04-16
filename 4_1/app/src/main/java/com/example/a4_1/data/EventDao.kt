package com.example.a4_1.data

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface EventDao {
    @Insert
    suspend fun insertEvent(event: Event)

    @Update
    suspend fun updateEvent(event: Event)

    @Delete
    suspend fun deleteEvent(event: Event)

    @Query("SELECT * FROM events WHERE eventDateTime >= :currentTime ORDER BY eventDateTime ASC")
    fun getAllUpcomingEventsSortedByDate(currentTime: Long): LiveData<List<Event>>
}
