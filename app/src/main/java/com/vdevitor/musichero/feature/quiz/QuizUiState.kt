package com.vdevitor.musichero.feature.quiz

import com.vdevitor.musichero.domain.model.QuizQuestion

data class QuizUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val questions: List<QuizQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOptionId: String? = null,
    val isAnswerRevealed: Boolean = false,
    val correctAnswers: Int = 0,
    val isCompleted: Boolean = false
) {
    val currentQuestion: QuizQuestion?
        get() = questions.getOrNull(currentIndex)
}
