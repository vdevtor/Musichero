package com.vdevitor.musichero.feature.quiz

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vdevitor.musichero.domain.usecase.CreateQuizSessionUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class QuizViewModel(
    private val createQuizSessionUseCase: CreateQuizSessionUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(QuizUiState())
    val uiState = _uiState.asStateFlow()

    init {
        startNewSession()
    }

    fun onOptionSelected(optionId: String) {
        val currentState = _uiState.value
        if (currentState.isAnswerRevealed || currentState.isCompleted) {
            return
        }

        _uiState.value = currentState.copy(selectedOptionId = optionId)
    }

    fun onPrimaryAction() {
        val currentState = _uiState.value
        val currentQuestion = currentState.currentQuestion ?: return

        if (!currentState.isAnswerRevealed) {
            val selectedOptionId = currentState.selectedOptionId ?: return
            val answeredCorrectly = selectedOptionId == currentQuestion.correctOptionId

            _uiState.value = currentState.copy(
                isAnswerRevealed = true,
                correctAnswers = currentState.correctAnswers + if (answeredCorrectly) 1 else 0
            )
            return
        }

        val reachedLastQuestion = currentState.currentIndex == currentState.questions.lastIndex
        _uiState.value = if (reachedLastQuestion) {
            currentState.copy(isCompleted = true)
        } else {
            currentState.copy(
                currentIndex = currentState.currentIndex + 1,
                selectedOptionId = null,
                isAnswerRevealed = false
            )
        }
    }

    fun startNewSession() {
        viewModelScope.launch {
            _uiState.value = QuizUiState(isLoading = true)

            runCatching { createQuizSessionUseCase() }
                .onSuccess { questions ->
                    _uiState.value = QuizUiState(
                        isLoading = false,
                        questions = questions
                    )
                }
                .onFailure { throwable ->
                    _uiState.value = QuizUiState(
                        isLoading = false,
                        errorMessage = throwable.message ?: "Nao foi possivel iniciar a sessao."
                    )
                }
        }
    }
}
