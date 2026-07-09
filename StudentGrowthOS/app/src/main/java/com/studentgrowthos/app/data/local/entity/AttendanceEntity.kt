package com.studentgrowthos.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class AttendanceStatus { PRESENT, ABSENT, CANCELLED, HOLIDAY }

@Entity(tableName = "attendance_records")
data class AttendanceEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val subjectId: String,
    val dateEpochMillis: Long,
    val status: AttendanceStatus,
    val isSynced: Boolean = false
)
