package com.studentgrowthos.app.data.repository

import com.studentgrowthos.app.data.local.dao.HabitCheckInDao
import com.studentgrowthos.app.data.local.dao.HabitDao
import com.studentgrowthos.app.data.local.entity.HabitCheckInEntity
import com.studentgrowthos.app.data.local.entity.HabitEntity
import com.studentgrowthos.app.domain.repository.HabitRepository
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.ZoneOffset
import javax.inject.Inject

class HabitRepositoryImpl @Inject constructor(
    private val habitDao: HabitDao,
    private val checkInDao: HabitCheckInDao
) : HabitRepository {

    override fun observeHabits(userId: String): Flow<List<HabitEntity>> = habitDao.observeHabits(userId)

    override suspend fun addHabit(habit: HabitEntity) = habitDao.upsert(habit)

    override suspend fun archiveHabit(habit: HabitEntity) = habitDao.upsert(habit.copy(isArchived = true))

    override suspend fun toggleTodayCheckIn(habitId: String, userId: String) {
        val today = LocalDate.now(ZoneOffset.UTC).toEpochDay()
        val already = checkInDao.hasCheckedIn(habitId, today) > 0
        if (already) {
            checkInDao.removeCheckIn(habitId, today)
        } else {
            checkInDao.insert(HabitCheckInEntity(habitId, today, userId))
        }
        recomputeStreak(habitId)
    }

    private suspend fun recomputeStreak(habitId: String) {
        var day = LocalDate.now(ZoneOffset.UTC).toEpochDay()
        var streak = 0
        // Walk backwards from today while consecutive days are checked in.
        while (checkInDao.hasCheckedIn(habitId, day) > 0) {
            streak++
            day--
        }
        habitDao.updateStreak(habitId, streak)
    }
}
