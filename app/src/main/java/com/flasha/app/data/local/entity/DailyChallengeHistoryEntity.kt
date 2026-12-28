package com.flasha.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "daily_challenge_history",
    indices = [Index(value = ["date_key"], unique = true)]
)
data class DailyChallengeHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "date_key")
    val dateKey: String,
    val score: Int,
    @ColumnInfo(name = "total_questions")
    val totalQuestions: Int,
    @ColumnInfo(name = "completed_at")
    val completedAt: Long = System.currentTimeMillis()
)
