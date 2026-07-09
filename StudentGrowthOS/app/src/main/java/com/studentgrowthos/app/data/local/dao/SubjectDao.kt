package com.studentgrowthos.app.data.local.dao

import androidx.room.*
import com.studentgrowthos.app.data.local.entity.SubjectEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SubjectDao {
    @Query("SELECT * FROM subjects WHERE userId = :userId ORDER BY name ASC")
    fun observeSubjects(userId: String): Flow<List<SubjectEntity>>

    @Upsert
    suspend fun upsert(subject: SubjectEntity)

    @Delete
    suspend fun delete(subject: SubjectEntity)
}
