package com.example.wordreview

import androidx.room.Database
import androidx.room.RoomDatabase
import android.content.Context
import androidx.room.Room

@Database(
    entities = [WordProgress::class],
    version = 1,
    exportSchema = false
)
abstract class WordReviewDatabase : RoomDatabase() {
    abstract fun wordProgressDao(): WordProgressDao
    companion object {
        @Volatile
        private var instance: WordReviewDatabase? = null

        fun getInstance(context: Context): WordReviewDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    WordReviewDatabase::class.java,
                    "wordreview-progress.db"
                ).build().also { instance = it }
            }
        }
    }
}