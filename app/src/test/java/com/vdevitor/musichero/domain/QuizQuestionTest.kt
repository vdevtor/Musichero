package com.vdevitor.musichero.domain

import com.vdevitor.musichero.domain.model.Difficulty
import com.vdevitor.musichero.domain.model.QuizContentType
import com.vdevitor.musichero.domain.model.QuizFilters
import com.vdevitor.musichero.domain.model.QuizOption
import com.vdevitor.musichero.domain.model.QuizQuestion
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizQuestionTest {

    private val question = QuizQuestion(
        id = "question_001",
        topicId = "intervals",
        prompt = "De Dó até Mi formamos qual intervalo?",
        difficulty = Difficulty.BEGINNER,
        contentType = QuizContentType.INTERVAL_IDENTIFICATION,
        tonality = "Dó maior",
        chordCategory = null,
        studyGroups = listOf("Fundamentos", "Intervalos"),
        options = listOf(
            QuizOption(id = "A", text = "Segunda maior"),
            QuizOption(id = "B", text = "Terça maior")
        ),
        correctOptionId = "B",
        explanation = "De Dó até Mi temos uma terça maior."
    )

    @Test
    fun `matches returns true when all active filters are satisfied`() {
        val filters = QuizFilters(
            topicIds = setOf("intervals"),
            difficulties = setOf(Difficulty.BEGINNER),
            contentTypes = setOf(QuizContentType.INTERVAL_IDENTIFICATION),
            tonalities = setOf("Dó maior"),
            studyGroups = setOf("Fundamentos")
        )

        assertTrue(question.matches(filters))
    }

    @Test
    fun `matches returns false when any active filter does not match`() {
        val filters = QuizFilters(
            topicIds = setOf("scales"),
            difficulties = setOf(Difficulty.ADVANCED)
        )

        assertFalse(question.matches(filters))
    }
}
