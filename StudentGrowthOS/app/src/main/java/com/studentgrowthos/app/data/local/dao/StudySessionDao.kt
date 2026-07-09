package com.studentgrowthos.app.data.local.dao

import androidx.room.*
import com.studentgrowthos.app.data.local.entity.StudySessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StudySessionDao {
    @Query("SELECT * FROM study_sessions WHERE userId = :userId ORDER BY startEpochMillis DESC")
    fun observeSessions(userId: String): Flow<List<StudySessionEntity>>

    @Query("SELECT COALESCE(SUM(durationMinutes), 0) FROM study_sessions WHERE userId = :userId AND startEpochMillis >= :sinceEpochMillis")
    fun observeMinutesSince(userId: String, sinceEpochMillis: Long): Flow<Int>

    @Upsert
    suspend fun upsert(session: StudySessionEntity)
}
