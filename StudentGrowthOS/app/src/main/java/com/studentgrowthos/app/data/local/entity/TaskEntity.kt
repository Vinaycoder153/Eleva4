package com.studentgrowthos.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TaskPriority { LOW, MEDIUM, HIGH, URGENT }
enum class TaskCategory { STUDY, ASSIGNMENT, EXAM, PERSONAL, CODING, OTHER }

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val title: String,
    val description: String = "",
    val category: TaskCategory = TaskCategory.STUDY,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val dueDateEpochMillis: Long?,
    val isCompleted: Boolean = false,
    val completedAtEpochMillis: Long? = null,
    val createdAtEpochMillis: Long = System.currentTimeMillis(),
    val isSynced: Boolean = false // offline-first dirty flag for Firestore sync
)
