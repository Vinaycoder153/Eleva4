package com.studentgrowthos.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class DsaDifficulty { EASY, MEDIUM, HARD }
enum class DsaTopic { ARRAYS, STRINGS, LINKED_LIST, TREES, GRAPHS, DP, GREEDY, BACKTRACKING, MATH, OTHER }

@Entity(tableName = "dsa_problems")
data class DsaProblemEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val title: String,
    val platform: String = "LeetCode",
    val url: String = "",
    val topic: DsaTopic = DsaTopic.ARRAYS,
    val difficulty: DsaDifficulty = DsaDifficulty.EASY,
    val notes: String = "",
    val solvedAtEpochMillis: Long = System.currentTimeMillis(),
    val timeTakenMinutes: Int = 0
)
