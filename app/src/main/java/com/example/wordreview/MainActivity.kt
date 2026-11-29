package com.example.wordreview

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.wordreview.ui.theme.WordReviewTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.launch
import androidx.compose.runtime.collectAsState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.LaunchedEffect
import org.json.JSONException
import java.io.IOException

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WordReviewTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val navController = rememberNavController()
                    val appContext = LocalContext.current.applicationContext
                    val progressRepository = remember(appContext) {
                        WordProgressRepository(
                            WordReviewDatabase.getInstance(appContext).wordProgressDao()
                        )
                    }
                    val progressScope = rememberCoroutineScope()

                    NavHost(
                        navController = navController,
                        startDestination = "home",
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("home") {
                            Column {
                                HomeScreen(
                                    onStartPractice = { navController.navigate("practice") }
                                )

                                OutlinedButton(
                                    onClick = { navController.navigate("settings") },
                                    modifier = Modifier.padding(horizontal = 24.dp)
                                ) {
                                    Text("Settings")
                                }
                                OutlinedButton(
                                    onClick = { navController.navigate("statistics") },
                                    modifier = Modifier.padding(horizontal = 24.dp)
                                ) {
                                    Text("Statistics")
                                }
                            }
                        }

                        composable("practice") {
                            PracticeScreen(
                                onBackToHome = { navController.popBackStack() },
                                onAnswerSubmitted = { word, isCorrect ->
                                    progressScope.launch {
                                        progressRepository.recordAnswer(word, isCorrect)
                                    }
                                }
                            )
                        }
                        composable("settings") {
                            var showClearDialog by rememberSaveable { mutableStateOf(false) }

                            Column(modifier = Modifier.padding(24.dp)) {
                                Text("Settings", style = MaterialTheme.typography.headlineLarge)
                                Spacer(Modifier.height(8.dp))
                                Text("WordReview saves attempt and correct-answer counts for each word.")
                                Spacer(Modifier.height(16.dp))

                                OutlinedButton(onClick = { showClearDialog = true }) {
                                    Text("Clear learning progress")
                                }
                            }

                            if (showClearDialog) {
                                AlertDialog(
                                    onDismissRequest = { showClearDialog = false },
                                    title = { Text("Clear learning progress?") },
                                    text = {
                                        Text("This will delete all saved practice statistics.")
                                    },
                                    confirmButton = {
                                        TextButton(onClick = {
                                            showClearDialog = false
                                            progressScope.launch {
                                                progressRepository.clearProgress()
                                            }
                                        }) {
                                            Text("Clear")
                                        }
                                    },
                                    dismissButton = {
                                        TextButton(onClick = { showClearDialog = false }) {
                                            Text("Cancel")
                                        }
                                    }
                                )
                            }
                        }
                        composable("statistics") {
                            val progressFlow = remember(progressRepository) {
                                progressRepository.observeProgress()
                            }
                            val progress by progressFlow.collectAsState(initial = emptyList())

                            val totalAttempts = progress.sumOf { it.attemptCount }
                            val totalCorrect = progress.sumOf { it.correctCount }
                            val accuracyText = if (totalAttempts == 0) {
                                "No answers yet"
                            } else {
                                "${100L * totalCorrect / totalAttempts}%"
                            }

                            Column(modifier = Modifier.padding(24.dp)) {
                                Text("Statistics", style = MaterialTheme.typography.headlineLarge)
                                Spacer(Modifier.height(8.dp))
                                Text("Total attempts: $totalAttempts")
                                Text("Correct answers: $totalCorrect")
                                Text("Accuracy: $accuracyText")
                                Spacer(Modifier.height(20.dp))
                                Text("Words to review", style = MaterialTheme.typography.titleLarge)

                                val wordsToReview = progress
                                    .filter { it.attemptCount > it.correctCount }
                                    .sortedByDescending { it.attemptCount - it.correctCount }
                                    .take(3)

                                if (wordsToReview.isEmpty()) {
                                    Text("No missed words yet.")
                                } else {
                                    wordsToReview.forEach { item ->
                                        val mistakes = item.attemptCount - item.correctCount
                                        Text("${item.word}: $mistakes incorrect out of ${item.attemptCount} attempts")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PracticeScreen(
    onBackToHome: () -> Unit,
    modifier: Modifier = Modifier,
    onAnswerSubmitted: (word: String, isCorrect: Boolean) -> Unit = { _, _ -> }
) {
    var questionIndex by rememberSaveable { mutableStateOf(0) }
    var selectedAnswer by rememberSaveable { mutableStateOf<Int?>(null) }
    var submitted by rememberSaveable { mutableStateOf(false) }
    var score by rememberSaveable { mutableStateOf(0) }

    val totalQuestions = practiceQuestions.size

    Column(modifier = modifier.padding(24.dp)) {
        if (questionIndex == totalQuestions) {
            Text("Practice complete", style = MaterialTheme.typography.headlineLarge)
            Spacer(Modifier.height(8.dp))
            Text("You got $score out of $totalQuestions correct.")
            Spacer(Modifier.height(16.dp))
            Button(onClick = onBackToHome) {
                Text("Back to home")
            }
        } else {
            val question = practiceQuestions[questionIndex]
            val dictionaryApi = remember { DictionaryApi() }
            var lookupRequested by remember(question.word) { mutableStateOf(false) }
            var onlineDefinition by remember(question.word) {
                mutableStateOf<String?>(null)
            }

            LaunchedEffect(question.word, lookupRequested) {
                if (lookupRequested) {
                    onlineDefinition = try {
                        dictionaryApi.fetchDefinition(question.word)
                    } catch (_: IOException) {
                        "Online definition unavailable. You can still continue."
                    } catch (_: JSONException) {
                        "The dictionary returned an unreadable response."
                    }
                }
            }

            Text("Question ${questionIndex + 1} of $totalQuestions")
            Spacer(Modifier.height(8.dp))
            Text(
                text = "What does '${question.word}' mean?",
                style = MaterialTheme.typography.headlineSmall
            )
            Spacer(Modifier.height(12.dp))

            question.options.forEachIndexed { index, option ->
                OutlinedButton(
                    onClick = { selectedAnswer = index },
                    enabled = !submitted
                ) {
                    Text(if (selectedAnswer == index) "Selected: $option" else option)
                }
            }

            Spacer(Modifier.height(12.dp))
            if (!submitted) {
                Button(
                    enabled = selectedAnswer != null,
                    onClick = {
                        val answer = selectedAnswer
                        if (answer != null && !submitted) {
                            val isCorrect = question.isCorrect(answer)
                            if (isCorrect) score += 1
                            onAnswerSubmitted(question.word, isCorrect)
                            submitted = true
                        }
                    }
                ) {
                    Text("Submit answer")
                }
            } else {
                val correctMeaning = question.options[question.correctIndex]
                Text(
                    if (selectedAnswer == question.correctIndex) {
                        "Correct!"
                    } else {
                        "Incorrect. Correct answer: $correctMeaning"
                    }
                )
                if (!lookupRequested) {
                    OutlinedButton(onClick = { lookupRequested = true }) {
                        Text("Look up definition")
                    }
                } else {
                    Text(onlineDefinition ?: "Loading definition...")
                }
                Spacer(Modifier.height(8.dp))
                Button(onClick = {
                    questionIndex += 1
                    selectedAnswer = null
                    submitted = false
                }) {
                    Text(
                        if (questionIndex == practiceQuestions.lastIndex) {
                            "See results"
                        } else {
                            "Next question"
                        }
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    WordReviewTheme {
        PracticeScreen(onBackToHome = {})
    }
}

@Composable
fun HomeScreen(
    onStartPractice: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.padding(24.dp)) {
        Text("WordReview", style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(8.dp))
        Text("Practise English vocabulary and review difficult words.")
        Spacer(Modifier.height(16.dp))

        Button(onClick = onStartPractice) {
            Text("Start practice")
        }
    }
}