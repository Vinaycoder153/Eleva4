package com.studentgrowthos.app.data.repository

import com.studentgrowthos.app.data.local.dao.DsaProblemDao
import com.studentgrowthos.app.data.local.entity.DsaProblemEntity
import com.studentgrowthos.app.domain.repository.DsaRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.time.ZoneOffset
import javax.inject.Inject

class DsaRepositoryImpl @Inject constructor(
    private val dao: DsaProblemDao
) : DsaRepository {

    override fun observeProblems(userId: String): Flow<List<DsaProblemEntity>> = dao.observeAll(userId)
    override fun observeSolvedCount(userId: String): Flow<Int> = dao.observeTotalSolvedCount(userId)

    override suspend fun logProblem(problem: DsaProblemEntity) = dao.upsert(problem)
    override suspend fun deleteProblem(problem: DsaProblemEntity) = dao.delete(problem)

    override fun observeCurrentStreak(userId: String): Flow<Int> = dao.observeAll(userId).map { problems ->
        val solveDays = problems.map {
            Instant.ofEpochMilli(it.solvedAtEpochMillis).atZone(ZoneOffset.UTC).toLocalDate().toEpochDay()
        }.toSortedSet().reversed()

        var streak = 0
        var expectedDay = java.time.LocalDate.now(ZoneOffset.UTC).toEpochDay()
        for (day in solveDays) {
            if (day == expectedDay) {
                streak++
                expectedDay--
            } else break
        }
        streak
    }
}
