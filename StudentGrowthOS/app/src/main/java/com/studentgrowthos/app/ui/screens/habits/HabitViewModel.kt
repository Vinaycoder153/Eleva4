package com.studentgrowthos.app.ui.screens.habits

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studentgrowthos.app.data.local.entity.HabitEntity
import com.studentgrowthos.app.domain.repository.AuthRepository
import com.studentgrowthos.app.domain.repository.HabitRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class HabitViewModel @Inject constructor(
    private val repository: HabitRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val userId get() = authRepository.currentUser.value?.uid.orEmpty()

    val habits: StateFlow<List<HabitEntity>> = repository.observeHabits(userId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addHabit(name: String, emoji: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.addHabit(HabitEntity(id = UUID.randomUUID().toString(), userId = userId, name = name.trim(), emoji = emoji))
        }
    }

    fun checkInToday(habitId: String) {
        viewModelScope.launch { repository.toggleTodayCheckIn(habitId, userId) }
    }
}
