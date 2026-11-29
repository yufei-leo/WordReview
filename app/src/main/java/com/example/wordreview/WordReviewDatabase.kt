package com.example.wordreview

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [WordProgress::class],
    version = 1,
    exportSchema = false
)
abstract class WordReviewDatabase : RoomDatabase() {
    abstract fun wordProgressDao(): WordProgressDao
}