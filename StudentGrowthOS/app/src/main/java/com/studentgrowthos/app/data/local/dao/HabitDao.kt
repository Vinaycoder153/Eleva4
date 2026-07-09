package com.studentgrowthos.app.data.local.dao

import androidx.room.*
import com.studentgrowthos.app.data.local.entity.HabitEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {
    @Query("SELECT * FROM habits WHERE userId = :userId AND isArchived = 0 ORDER BY createdAtEpochMillis DESC")
    fun observeHabits(userId: String): Flow<List<HabitEntity>>

    @Upsert
    suspend fun upsert(habit: HabitEntity)

    @Delete
    suspend fun delete(habit: HabitEntity)

    @Query("UPDATE habits SET currentStreak = :streak, longestStreak = MAX(longestStreak, :streak) WHERE id = :habitId")
    suspend fun updateStreak(habitId: String, streak: Int)
}
