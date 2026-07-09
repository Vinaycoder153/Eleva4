package com.studentgrowthos.app.domain.repository

import com.studentgrowthos.app.data.local.entity.DsaProblemEntity
import kotlinx.coroutines.flow.Flow

interface DsaRepository {
    fun observeProblems(userId: String): Flow<List<DsaProblemEntity>>
    fun observeSolvedCount(userId: String): Flow<Int>
    suspend fun logProblem(problem: DsaProblemEntity)
    suspend fun deleteProblem(problem: DsaProblemEntity)
    /** Current daily-solve streak, computed from distinct solve dates. */
    fun observeCurrentStreak(userId: String): Flow<Int>
}
