package com.studentgrowthos.app.ui.screens.attendance

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studentgrowthos.app.data.local.entity.AttendanceEntity
import com.studentgrowthos.app.data.local.entity.AttendanceStatus
import com.studentgrowthos.app.data.local.entity.SubjectEntity
import com.studentgrowthos.app.domain.repository.AttendanceRepository
import com.studentgrowthos.app.domain.repository.AuthRepository
import com.studentgrowthos.app.domain.repository.SubjectAttendanceSummary
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class AttendanceViewModel @Inject constructor(
    private val repository: AttendanceRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val userId get() = authRepository.currentUser.value?.uid.orEmpty()

    val summaries: StateFlow<List<SubjectAttendanceSummary>> = repository.observeAttendanceSummaries(userId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addSubject(name: String, requiredPercent: Int) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.addSubject(
                SubjectEntity(id = UUID.randomUUID().toString(), userId = userId, name = name.trim(), requiredAttendancePercent = requiredPercent)
            )
        }
    }

    fun markToday(subjectId: String, status: AttendanceStatus) {
        viewModelScope.launch {
            repository.markAttendance(
                AttendanceEntity(
                    id = UUID.randomUUID().toString(),
                    userId = userId,
                    subjectId = subjectId,
                    dateEpochMillis = System.currentTimeMillis(),
                    status = status
                )
            )
        }
    }
}
