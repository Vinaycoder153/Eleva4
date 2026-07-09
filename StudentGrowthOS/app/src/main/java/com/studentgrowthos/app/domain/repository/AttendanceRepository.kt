package com.studentgrowthos.app.domain.repository

import com.studentgrowthos.app.data.local.entity.AttendanceEntity
import com.studentgrowthos.app.data.local.entity.SubjectEntity
import kotlinx.coroutines.flow.Flow

data class SubjectAttendanceSummary(
    val subject: SubjectEntity,
    val presentCount: Int,
    val totalCount: Int
) {
    val percentage: Double
        get() = if (totalCount == 0) 100.0 else (presentCount.toDouble() / totalCount) * 100.0

    /** How many classes can still be skipped (or must be attended) to hit the required %. */
    fun classesNeededToReachTarget(): Int {
        val target = subject.requiredAttendancePercent / 100.0
        if (percentage >= subject.requiredAttendancePercent) return 0
        // Solve for x: (present + x) / (total + x) >= target
        var x = 0
        while ((presentCount + x).toDouble() / (totalCount + x) < target && x < 1000) x++
        return x
    }
}

interface AttendanceRepository {
    fun observeSubjects(userId: String): Flow<List<SubjectEntity>>
    fun observeAttendanceSummaries(userId: String): Flow<List<SubjectAttendanceSummary>>
    suspend fun addSubject(subject: SubjectEntity)
    suspend fun markAttendance(record: AttendanceEntity)
    suspend fun syncPending()
}
