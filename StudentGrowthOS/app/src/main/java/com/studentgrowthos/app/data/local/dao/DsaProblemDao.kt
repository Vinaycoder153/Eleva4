package com.studentgrowthos.app.data.local.dao

import androidx.room.*
import com.studentgrowthos.app.data.local.entity.DsaProblemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DsaProblemDao {
    @Query("SELECT * FROM dsa_problems WHERE userId = :userId ORDER BY solvedAtEpochMillis DESC")
    fun observeAll(userId: String): Flow<List<DsaProblemEntity>>

    @Query("SELECT COUNT(*) FROM dsa_problems WHERE userId = :userId")
    fun observeTotalSolvedCount(userId: String): Flow<Int>

    @Upsert
    suspend fun upsert(problem: DsaProblemEntity)

    @Delete
    suspend fun delete(problem: DsaProblemEntity)
}
