package com.example.wordreview

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WordProgressDaoTest {

    @Test
    fun combinesAttemptsForTheSameWord() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val database = Room.inMemoryDatabaseBuilder(
            context,
            WordReviewDatabase::class.java
        ).build()

        try {
            runBlocking {
                val dao = database.wordProgressDao()
                dao.recordAnswer("evaluate", false)
                dao.recordAnswer("evaluate", true)

                val progress = dao.observeProgress().first()
                assertEquals(
                    listOf(WordProgress("evaluate", 2, 1)),
                    progress
                )
            }
        } finally {
            database.close()
        }
    }
}