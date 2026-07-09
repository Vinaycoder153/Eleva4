package com.studentgrowthos.app.ui.screens.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studentgrowthos.app.data.local.entity.TaskEntity
import com.studentgrowthos.app.data.local.entity.TaskPriority
import com.studentgrowthos.app.domain.repository.AuthRepository
import com.studentgrowthos.app.domain.repository.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class TaskViewModel @Inject constructor(
    private val taskRepository: TaskRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val userId get() = authRepository.currentUser.value?.uid.orEmpty()

    val tasks: StateFlow<List<TaskEntity>> = taskRepository.observeAllTasks(userId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addTask(title: String, dueDateMillis: Long?, priority: TaskPriority) {
        if (title.isBlank()) return
        viewModelScope.launch {
            taskRepository.upsertTask(
                TaskEntity(
                    id = UUID.randomUUID().toString(),
                    userId = userId,
                    title = title.trim(),
                    dueDateEpochMillis = dueDateMillis,
                    priority = priority
                )
            )
        }
    }

    fun toggleComplete(task: TaskEntity) {
        viewModelScope.launch { taskRepository.setCompleted(task.id, !task.isCompleted) }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch { taskRepository.deleteTask(task) }
    }
}
