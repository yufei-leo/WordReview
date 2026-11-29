package com.example.wordreview

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

@Composable
fun WordReviewApp(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "home",
        modifier = modifier
    ) {
        composable("home") {
            HomeScreen(
                onStartPractice = { navController.navigate("practice") },
                onOpenSettings = { navController.navigate("settings") },
                onOpenStatistics = { navController.navigate("statistics") }
            )
        }

        composable("practice") {
            PracticeScreen(onBackToHome = { navController.popBackStack() })
        }

        composable("settings") {
            SettingsScreen()
        }

        composable("statistics") {
            StatisticsScreen()
        }
    }
}

@Composable
fun HomeScreen(
    onStartPractice: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenStatistics: () -> Unit
) {
    Column(
        modifier = Modifier.padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("WordReview", style = MaterialTheme.typography.headlineLarge)
        Text("Practise English vocabulary and review difficult words.")

        Button(onClick = onStartPractice) {
            Text("Start practice")
        }
        Button(onClick = onOpenSettings) {
            Text("Settings")
        }
        Button(onClick = onOpenStatistics) {
            Text("Statistics")
        }
    }
}

@Composable
fun SettingsScreen() {
    Column(modifier = Modifier.padding(24.dp)) {
        Text("Settings", style = MaterialTheme.typography.headlineLarge)
        Text("Learning progress controls will appear here.")
    }
}

@Composable
fun StatisticsScreen() {
    Column(modifier = Modifier.padding(24.dp)) {
        Text("Statistics", style = MaterialTheme.typography.headlineLarge)
        Text("Saved practice results will appear here.")
    }
}