package com.vdevitor.musichero.domain.repository

import com.vdevitor.musichero.domain.model.QuizFilters
import com.vdevitor.musichero.domain.model.StudyPreferences
import kotlinx.coroutines.flow.Flow

interface UserPreferencesRepository {
    val userPreferences: Flow<StudyPreferences>

    suspend fun updateFilters(filters: QuizFilters)
    suspend fun clearFilters()
}
