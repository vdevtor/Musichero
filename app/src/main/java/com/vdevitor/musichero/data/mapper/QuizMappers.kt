package com.vdevitor.musichero.data.mapper

import com.vdevitor.musichero.data.model.QuizOptionDto
import com.vdevitor.musichero.data.model.QuizQuestionDto
import com.vdevitor.musichero.data.model.QuizTopicDto
import com.vdevitor.musichero.domain.model.Difficulty
import com.vdevitor.musichero.domain.model.QuizContentType
import com.vdevitor.musichero.domain.model.QuizOption
import com.vdevitor.musichero.domain.model.QuizQuestion
import com.vdevitor.musichero.domain.model.QuizTopic

fun QuizTopicDto.toDomain(): QuizTopic {
    return QuizTopic(
        id = id,
        title = title,
        description = description
    )
}

fun QuizQuestionDto.toDomain(topicId: String): QuizQuestion {
    return QuizQuestion(
        id = id,
        topicId = topicId,
        prompt = prompt,
        supportingText = supportingText.nullIfBlank(),
        difficulty = difficulty.toDifficulty(),
        contentType = contentType.toContentType(),
        tonality = tonality.nullIfBlank(),
        chordCategory = chordCategory.nullIfBlank(),
        studyGroups = studyGroups.filter(String::isNotBlank),
        options = options.map(QuizOptionDto::toDomain),
        correctOptionId = correctOptionId,
        explanation = explanation
    )
}

private fun QuizOptionDto.toDomain(): QuizOption {
    return QuizOption(
        id = id,
        text = text
    )
}

private fun String.toDifficulty(): Difficulty {
    return when (uppercase()) {
        "BEGINNER" -> Difficulty.BEGINNER
        "INTERMEDIATE" -> Difficulty.INTERMEDIATE
        "ADVANCED" -> Difficulty.ADVANCED
        else -> error("Unsupported difficulty: $this")
    }
}

private fun String.toContentType(): QuizContentType {
    return when (uppercase()) {
        "THEORY_CONCEPT" -> QuizContentType.THEORY_CONCEPT
        "NOTE_IDENTIFICATION" -> QuizContentType.NOTE_IDENTIFICATION
        "KEY_SIGNATURE" -> QuizContentType.KEY_SIGNATURE
        "SCALE_CONSTRUCTION" -> QuizContentType.SCALE_CONSTRUCTION
        "INTERVAL_IDENTIFICATION" -> QuizContentType.INTERVAL_IDENTIFICATION
        "CHORD_CONSTRUCTION" -> QuizContentType.CHORD_CONSTRUCTION
        "HARMONY_ANALYSIS" -> QuizContentType.HARMONY_ANALYSIS
        else -> error("Unsupported content type: $this")
    }
}

private fun String?.nullIfBlank(): String? {
    return this?.takeIf { it.isNotBlank() }
}
