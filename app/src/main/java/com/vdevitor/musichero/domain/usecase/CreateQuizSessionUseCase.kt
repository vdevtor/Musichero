package com.vdevitor.musichero.domain.usecase

import com.vdevitor.musichero.core.common.DispatcherProvider
import com.vdevitor.musichero.domain.model.QuizQuestion
import com.vdevitor.musichero.domain.repository.QuizRepository
import com.vdevitor.musichero.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

class CreateQuizSessionUseCase(
    private val quizRepository: QuizRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val dispatchers: DispatcherProvider
) {

    suspend operator fun invoke(): List<QuizQuestion> = withContext(dispatchers.default) {
        val activeFilters = userPreferencesRepository.userPreferences.first().filters
        quizRepository.getQuestions(activeFilters).shuffled()
    }
}
