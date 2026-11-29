package com.example.wordreview

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface WordProgressDao {

    @Query("SELECT * FROM word_progress ORDER BY word")
    fun observeProgress(): Flow<List<WordProgress>>

    @Query("DELETE FROM word_progress")
    suspend fun clearProgress()

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIfMissing(progress: WordProgress)

    @Query(
        """
        UPDATE word_progress
        SET attemptCount = attemptCount + 1,
            correctCount = correctCount + :correctIncrement
        WHERE word = :word
        """
    )
    suspend fun incrementCounts(word: String, correctIncrement: Int)

    @Transaction
    suspend fun recordAnswer(word: String, isCorrect: Boolean) {
        insertIfMissing(WordProgress(word = word))
        incrementCounts(word, if (isCorrect) 1 else 0)
    }
}