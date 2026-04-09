package com.vdevitor.musichero.feature.home

import com.vdevitor.musichero.domain.model.QuizFilterOptions
import com.vdevitor.musichero.domain.model.QuizFilters
import com.vdevitor.musichero.domain.model.QuizTopic

data class TopicSummaryUiModel(
    val topic: QuizTopic,
    val questionCount: Int
)

data class HomeUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val totalTopics: Int = 0,
    val totalQuestions: Int = 0,
    val matchingQuestionsCount: Int = 0,
    val selectedFilters: QuizFilters = QuizFilters(),
    val filterOptions: QuizFilterOptions = QuizFilterOptions(),
    val topicSummaries: List<TopicSummaryUiModel> = emptyList(),
    val canStartQuiz: Boolean = false
)
