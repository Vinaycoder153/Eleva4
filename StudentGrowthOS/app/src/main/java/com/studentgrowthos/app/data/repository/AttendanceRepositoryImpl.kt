package com.studentgrowthos.app.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.studentgrowthos.app.data.local.dao.AttendanceDao
import com.studentgrowthos.app.data.local.dao.SubjectDao
import com.studentgrowthos.app.data.local.entity.AttendanceEntity
import com.studentgrowthos.app.data.local.entity.AttendanceStatus
import com.studentgrowthos.app.data.local.entity.SubjectEntity
import com.studentgrowthos.app.domain.repository.AttendanceRepository
import com.studentgrowthos.app.domain.repository.SubjectAttendanceSummary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class AttendanceRepositoryImpl @Inject constructor(
    private val subjectDao: SubjectDao,
    private val attendanceDao: AttendanceDao,
    private val firestore: FirebaseFirestore
) : AttendanceRepository {

    override fun observeSubjects(userId: String): Flow<List<SubjectEntity>> = subjectDao.observeSubjects(userId)

    override fun observeAttendanceSummaries(userId: String): Flow<List<SubjectAttendanceSummary>> =
        combine(subjectDao.observeSubjects(userId), attendanceDao.observeAll(userId)) { subjects, records ->
            subjects.map { subject ->
                val subjectRecords = records.filter { it.subjectId == subject.id && it.status != AttendanceStatus.CANCELLED && it.status != AttendanceStatus.HOLIDAY }
                val present = subjectRecords.count { it.status == AttendanceStatus.PRESENT }
                SubjectAttendanceSummary(subject, present, subjectRecords.size)
            }
        }

    override suspend fun addSubject(subject: SubjectEntity) {
        subjectDao.upsert(subject)
    }

    override suspend fun markAttendance(record: AttendanceEntity) {
        attendanceDao.upsert(record.copy(isSynced = false))
    }

    override suspend fun syncPending() {
        val pending = attendanceDao.getUnsynced()
        pending.forEach { record ->
            runCatching {
                firestore.collection("users").document(record.userId)
                    .collection("attendance").document(record.id).set(record).await()
                attendanceDao.upsert(record.copy(isSynced = true))
            }
        }
    }
}
