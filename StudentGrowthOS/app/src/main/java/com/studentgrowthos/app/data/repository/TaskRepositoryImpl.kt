package com.studentgrowthos.app.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.studentgrowthos.app.data.local.dao.TaskDao
import com.studentgrowthos.app.data.local.entity.TaskEntity
import com.studentgrowthos.app.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

/**
 * Offline-first: all reads/writes hit Room instantly. A dirty flag (isSynced=false)
 * marks rows that still need to be pushed to Firestore, which happens in syncPendingTasks()
 * (called from a WorkManager periodic job in production, plus opportunistically on app resume).
 */
class TaskRepositoryImpl @Inject constructor(
    private val dao: TaskDao,
    private val firestore: FirebaseFirestore
) : TaskRepository {

    override fun observeActiveTasks(userId: String): Flow<List<TaskEntity>> = dao.observeActiveTasks(userId)
    override fun observeAllTasks(userId: String): Flow<List<TaskEntity>> = dao.observeTasks(userId)

    override suspend fun upsertTask(task: TaskEntity) {
        dao.upsert(task.copy(isSynced = false))
    }

    override suspend fun deleteTask(task: TaskEntity) {
        dao.delete(task)
        runCatching {
            firestore.collection("users").document(task.userId)
                .collection("tasks").document(task.id).delete().await()
        }
    }

    override suspend fun setCompleted(taskId: String, completed: Boolean) {
        dao.setCompleted(taskId, completed, if (completed) System.currentTimeMillis() else null)
    }

    override suspend fun syncPendingTasks() {
        val pending = dao.getUnsyncedTasks()
        pending.forEach { task ->
            runCatching {
                firestore.collection("users").document(task.userId)
                    .collection("tasks").document(task.id).set(task).await()
                dao.upsert(task.copy(isSynced = true))
            }
        }
    }
}
