package com.studentgrowthos.app.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studentgrowthos.app.domain.repository.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DashboardUiState(
    val activeTaskCount: Int = 0,
    val overallAttendancePercent: Double = 100.0,
    val dsaStreak: Int = 0,
    val totalSolved: Int = 0,
    val isLoading: Boolean = true
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    taskRepository: TaskRepository,
    attendanceRepository: AttendanceRepository,
    dsaRepository: DsaRepository,
    private val aiRepository: AiRepository
) : ViewModel() {

    private val userId get() = authRepository.currentUser.value?.uid.orEmpty()

    val uiState: StateFlow<DashboardUiState> = combine(
        taskRepository.observeActiveTasks(userId),
        attendanceRepository.observeAttendanceSummaries(userId),
        dsaRepository.observeCurrentStreak(userId),
        dsaRepository.observeSolvedCount(userId)
    ) { tasks, summaries, streak, solved ->
        val overallPct = if (summaries.isEmpty()) 100.0 else summaries.map { it.percentage }.average()
        DashboardUiState(
            activeTaskCount = tasks.size,
            overallAttendancePercent = overallPct,
            dsaStreak = streak,
            totalSolved = solved,
            isLoading = false
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardUiState(isLoading = true))

    private val _aiTip = MutableStateFlow("Loading today's tip...")
    val aiTip: StateFlow<String> = _aiTip.asStateFlow()

    init {
        viewModelScope.launch {
            aiRepository.generateDailyRecommendation(
                "active tasks + attendance + DSA streak for a student"
            ).onSuccess { _aiTip.value = it }
                .onFailure { _aiTip.value = "Keep showing up today — consistency beats intensity." }
        }
    }
}
