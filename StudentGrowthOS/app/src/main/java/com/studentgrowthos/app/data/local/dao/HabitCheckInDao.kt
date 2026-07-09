package com.studentgrowthos.app.data.local.dao

import androidx.room.*
import com.studentgrowthos.app.data.local.entity.HabitCheckInEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitCheckInDao {
    @Query("SELECT * FROM habit_checkins WHERE habitId = :habitId ORDER BY dateEpochDay DESC")
    fun observeCheckIns(habitId: String): Flow<List<HabitCheckInEntity>>

    @Query("SELECT COUNT(*) FROM habit_checkins WHERE habitId = :habitId AND dateEpochDay = :day")
    suspend fun hasCheckedIn(habitId: String, day: Long): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(checkIn: HabitCheckInEntity)

    @Query("DELETE FROM habit_checkins WHERE habitId = :habitId AND dateEpochDay = :day")
    suspend fun removeCheckIn(habitId: String, day: Long)
}
