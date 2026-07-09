package com.studentgrowthos.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "habit_checkins", primaryKeys = ["habitId", "dateEpochDay"])
data class HabitCheckInEntity(
    val habitId: String,
    val dateEpochDay: Long, // days since epoch, for uniqueness per day
    val userId: String,
    val completedAtEpochMillis: Long = System.currentTimeMillis()
)
