package com.example.wordreview

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "word_progress")
data class WordProgress(
    @PrimaryKey val word: String,
    val attemptCount: Int = 0,
    val correctCount: Int = 0
)