package com.studentgrowthos.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "study_sessions")
data class StudySessionEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val subjectId: String?,
    val startEpochMillis: Long,
    val endEpochMillis: Long?,
    val durationMinutes: Int,
    val isPomodoro: Boolean = false,
    val pomodoroRounds: Int = 0,
    val notes: String = ""
)
