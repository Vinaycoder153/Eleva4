package com.studentgrowthos.app.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.studentgrowthos.app.data.local.dao.*
import com.studentgrowthos.app.data.local.entity.*

@Database(
    entities = [
        TaskEntity::class,
        SubjectEntity::class,
        AttendanceEntity::class,
        HabitEntity::class,
        HabitCheckInEntity::class,
        DsaProblemEntity::class,
        StudySessionEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun subjectDao(): SubjectDao
    abstract fun attendanceDao(): AttendanceDao
    abstract fun habitDao(): HabitDao
    abstract fun habitCheckInDao(): HabitCheckInDao
    abstract fun dsaProblemDao(): DsaProblemDao
    abstract fun studySessionDao(): StudySessionDao
}
