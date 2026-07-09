package com.studentgrowthos.app.data.local.database

import androidx.room.TypeConverter
import com.studentgrowthos.app.data.local.entity.*

class Converters {
    @TypeConverter fun fromTaskPriority(v: TaskPriority): String = v.name
    @TypeConverter fun toTaskPriority(v: String): TaskPriority = TaskPriority.valueOf(v)

    @TypeConverter fun fromTaskCategory(v: TaskCategory): String = v.name
    @TypeConverter fun toTaskCategory(v: String): TaskCategory = TaskCategory.valueOf(v)

    @TypeConverter fun fromAttendanceStatus(v: AttendanceStatus): String = v.name
    @TypeConverter fun toAttendanceStatus(v: String): AttendanceStatus = AttendanceStatus.valueOf(v)

    @TypeConverter fun fromDsaDifficulty(v: DsaDifficulty): String = v.name
    @TypeConverter fun toDsaDifficulty(v: String): DsaDifficulty = DsaDifficulty.valueOf(v)

    @TypeConverter fun fromDsaTopic(v: DsaTopic): String = v.name
    @TypeConverter fun toDsaTopic(v: String): DsaTopic = DsaTopic.valueOf(v)
}
