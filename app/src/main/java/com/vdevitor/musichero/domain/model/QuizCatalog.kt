package com.vdevitor.musichero.domain.model

data class QuizCatalog(
    val topics: List<QuizTopic> = emptyList(),
    val questions: List<QuizQuestion> = emptyList()
)
