package com.studentgrowthos.app.domain.repository

import com.studentgrowthos.app.data.local.entity.HabitEntity
import kotlinx.coroutines.flow.Flow

interface HabitRepository {
    fun observeHabits(userId: String): Flow<List<HabitEntity>>
    suspend fun addHabit(habit: HabitEntity)
    suspend fun toggleTodayCheckIn(habitId: String, userId: String)
    suspend fun archiveHabit(habit: HabitEntity)
}
