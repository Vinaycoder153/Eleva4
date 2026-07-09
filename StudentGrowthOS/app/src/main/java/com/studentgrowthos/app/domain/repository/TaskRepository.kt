package com.studentgrowthos.app.domain.repository

import com.studentgrowthos.app.data.local.entity.TaskEntity
import kotlinx.coroutines.flow.Flow

interface TaskRepository {
    fun observeActiveTasks(userId: String): Flow<List<TaskEntity>>
    fun observeAllTasks(userId: String): Flow<List<TaskEntity>>
    suspend fun upsertTask(task: TaskEntity)
    suspend fun deleteTask(task: TaskEntity)
    suspend fun setCompleted(taskId: String, completed: Boolean)
    suspend fun syncPendingTasks()
}
