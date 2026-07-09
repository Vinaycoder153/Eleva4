package com.studentgrowthos.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val name: String,
    val emoji: String = "🔥",
    val targetDaysPerWeek: Int = 7,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val createdAtEpochMillis: Long = System.currentTimeMillis(),
    val isArchived: Boolean = false
)
