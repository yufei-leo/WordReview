package com.example.wordreview

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test

class PracticeScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun showsCorrectFeedbackAfterSubmittingAnAnswer() {
        composeRule.onNodeWithText("Start practice").performClick()

        composeRule.onNodeWithText("Question 1 of 5").assertIsDisplayed()
        composeRule
            .onNodeWithText("To judge the value of something")
            .performClick()

        composeRule.onNodeWithText("Submit answer").performClick()

        composeRule.onNodeWithText("Correct!").assertIsDisplayed()
        composeRule.onNodeWithText("Next question").assertIsDisplayed()
    }
}