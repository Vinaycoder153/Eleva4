package com.studentgrowthos.app.data.local.dao

import androidx.room.*
import com.studentgrowthos.app.data.local.entity.AttendanceEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AttendanceDao {
    @Query("SELECT * FROM attendance_records WHERE userId = :userId AND subjectId = :subjectId ORDER BY dateEpochMillis DESC")
    fun observeForSubject(userId: String, subjectId: String): Flow<List<AttendanceEntity>>

    @Query("SELECT * FROM attendance_records WHERE userId = :userId")
    fun observeAll(userId: String): Flow<List<AttendanceEntity>>

    @Upsert
    suspend fun upsert(record: AttendanceEntity)

    @Query("SELECT * FROM attendance_records WHERE isSynced = 0")
    suspend fun getUnsynced(): List<AttendanceEntity>
}
