package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "test_sessions")
data class TestSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestampMillis: Long,
    val dateLabel: String,
    val level: String,
    val avgReactionMs: Int,
    val bestReactionMs: Int,
    val hits: Int,
    val errors: Int,
    val accuracyPct: Int
)
