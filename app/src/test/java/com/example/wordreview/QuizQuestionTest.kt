package com.example.wordreview

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizQuestionTest {
    private val question = QuizQuestion(
        word = "summarise",
        options = listOf(
            "To disagree with a claim",
            "To give the main points briefly",
            "To add more detail"
        ),
        correctIndex = 1
    )

    @Test
    fun acceptsTheCorrectOption() {
        assertTrue(question.isCorrect(1))
    }

    @Test
    fun rejectsTheOtherOptions() {
        assertFalse(question.isCorrect(0))
        assertFalse(question.isCorrect(2))
    }
}