package com.vdevitor.musichero.domain.model

data class QuizFilters(
    val topicIds: Set<String> = emptySet(),
    val difficulties: Set<Difficulty> = emptySet(),
    val contentTypes: Set<QuizContentType> = emptySet(),
    val tonalities: Set<String> = emptySet(),
    val chordCategories: Set<String> = emptySet(),
    val studyGroups: Set<String> = emptySet()
) {
    fun hasActiveFilters(): Boolean {
        return topicIds.isNotEmpty() ||
            difficulties.isNotEmpty() ||
            contentTypes.isNotEmpty() ||
            tonalities.isNotEmpty() ||
            chordCategories.isNotEmpty() ||
            studyGroups.isNotEmpty()
    }
}

data class QuizFilterOptions(
    val topics: List<QuizTopic> = emptyList(),
    val difficulties: List<Difficulty> = emptyList(),
    val contentTypes: List<QuizContentType> = emptyList(),
    val tonalities: List<String> = emptyList(),
    val chordCategories: List<String> = emptyList(),
    val studyGroups: List<String> = emptyList()
)
