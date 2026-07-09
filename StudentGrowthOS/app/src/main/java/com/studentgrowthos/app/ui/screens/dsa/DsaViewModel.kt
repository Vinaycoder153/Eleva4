package com.studentgrowthos.app.ui.screens.dsa

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studentgrowthos.app.data.local.entity.DsaDifficulty
import com.studentgrowthos.app.data.local.entity.DsaProblemEntity
import com.studentgrowthos.app.data.local.entity.DsaTopic
import com.studentgrowthos.app.domain.repository.AuthRepository
import com.studentgrowthos.app.domain.repository.DsaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class DsaViewModel @Inject constructor(
    private val repository: DsaRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val userId get() = authRepository.currentUser.value?.uid.orEmpty()

    val problems: StateFlow<List<DsaProblemEntity>> = repository.observeProblems(userId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val streak: StateFlow<Int> = repository.observeCurrentStreak(userId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    fun logProblem(title: String, topic: DsaTopic, difficulty: DsaDifficulty, notes: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.logProblem(
                DsaProblemEntity(
                    id = UUID.randomUUID().toString(),
                    userId = userId,
                    title = title.trim(),
                    topic = topic,
                    difficulty = difficulty,
                    notes = notes
                )
            )
        }
    }
}
