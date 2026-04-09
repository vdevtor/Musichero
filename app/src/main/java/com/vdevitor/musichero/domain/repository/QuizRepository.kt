package com.vdevitor.musichero.domain.repository

import com.vdevitor.musichero.domain.model.QuizCatalog
import com.vdevitor.musichero.domain.model.QuizFilters
import com.vdevitor.musichero.domain.model.QuizQuestion
import kotlinx.coroutines.flow.Flow

interface QuizRepository {
    fun observeCatalog(): Flow<QuizCatalog>
    suspend fun getQuestions(filters: QuizFilters): List<QuizQuestion>
}
