package com.studentgrowthos.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "subjects")
data class SubjectEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val name: String,
    val requiredAttendancePercent: Int = 75, // typical institutional minimum
    val colorHex: String = "#6C63FF"
)
