package com.vdevitor.musichero.data.model

import kotlinx.serialization.Serializable

@Serializable
data class TopicQuizBundleDto(
    val topic: QuizTopicDto,
    val questions: List<QuizQuestionDto>
)

@Serializable
data class QuizTopicDto(
    val id: String,
    val title: String,
    val description: String
)

@Serializable
data class QuizQuestionDto(
    val id: String,
    val prompt: String,
    val supportingText: String? = null,
    val difficulty: String,
    val contentType: String,
    val tonality: String? = null,
    val chordCategory: String? = null,
    val studyGroups: List<String> = emptyList(),
    val options: List<QuizOptionDto>,
    val correctOptionId: String,
    val explanation: String
)

@Serializable
data class QuizOptionDto(
    val id: String,
    val text: String
)
