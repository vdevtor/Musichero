package com.vdevitor.musichero.domain.model

data class QuizOption(
    val id: String,
    val text: String
)

data class QuizQuestion(
    val id: String,
    val topicId: String,
    val prompt: String,
    val supportingText: String? = null,
    val difficulty: Difficulty,
    val contentType: QuizContentType,
    val tonality: String? = null,
    val chordCategory: String? = null,
    val studyGroups: List<String> = emptyList(),
    val options: List<QuizOption>,
    val correctOptionId: String,
    val explanation: String
) {
    fun matches(filters: QuizFilters): Boolean {
        return (filters.topicIds.isEmpty() || topicId in filters.topicIds) &&
            (filters.difficulties.isEmpty() || difficulty in filters.difficulties) &&
            (filters.contentTypes.isEmpty() || contentType in filters.contentTypes) &&
            (filters.tonalities.isEmpty() || tonality in filters.tonalities) &&
            (filters.chordCategories.isEmpty() || chordCategory in filters.chordCategories) &&
            (filters.studyGroups.isEmpty() || studyGroups.any(filters.studyGroups::contains))
    }
}
