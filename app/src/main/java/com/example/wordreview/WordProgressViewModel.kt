package com.example.wordreview

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class WordProgressViewModel(
    private val repository: WordProgressRepository
) : ViewModel() {

    val progress = repository.observeProgress()

    fun recordAnswer(word: String, isCorrect: Boolean) {
        viewModelScope.launch {
            repository.recordAnswer(word, isCorrect)
        }
    }

    fun clearProgress() {
        viewModelScope.launch {
            repository.clearProgress()
        }
    }
}