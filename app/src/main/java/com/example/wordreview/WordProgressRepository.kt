package com.example.wordreview

import kotlinx.coroutines.flow.Flow

class WordProgressRepository(private val dao: WordProgressDao) {

    fun observeProgress(): Flow<List<WordProgress>> =
        dao.observeProgress()

    suspend fun recordAnswer(word: String, isCorrect: Boolean) {
        dao.recordAnswer(word, isCorrect)
    }

    suspend fun clearProgress() {
        dao.clearProgress()
    }
}