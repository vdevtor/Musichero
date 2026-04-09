package com.vdevitor.musichero.data.local.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.vdevitor.musichero.domain.model.Difficulty
import com.vdevitor.musichero.domain.model.QuizContentType
import com.vdevitor.musichero.domain.model.QuizFilters
import com.vdevitor.musichero.domain.model.StudyPreferences
import com.vdevitor.musichero.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.studyPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "study_preferences"
)

class DataStoreUserPreferencesRepository(
    private val context: Context
) : UserPreferencesRepository {

    override val userPreferences: Flow<StudyPreferences> = context.studyPreferencesDataStore.data
        .catch { throwable ->
            if (throwable is IOException) {
                emit(emptyPreferences())
            } else {
                throw throwable
            }
        }
        .map(::mapPreferences)

    override suspend fun updateFilters(filters: QuizFilters) {
        context.studyPreferencesDataStore.edit { preferences ->
            preferences[TOPIC_IDS_KEY] = filters.topicIds
            preferences[DIFFICULTIES_KEY] = filters.difficulties.mapTo(mutableSetOf()) { it.name }
            preferences[CONTENT_TYPES_KEY] = filters.contentTypes.mapTo(mutableSetOf()) { it.name }
            preferences[TONALITIES_KEY] = filters.tonalities
            preferences[CHORD_CATEGORIES_KEY] = filters.chordCategories
            preferences[STUDY_GROUPS_KEY] = filters.studyGroups
        }
    }

    override suspend fun clearFilters() {
        context.studyPreferencesDataStore.edit { preferences ->
            preferences.remove(TOPIC_IDS_KEY)
            preferences.remove(DIFFICULTIES_KEY)
            preferences.remove(CONTENT_TYPES_KEY)
            preferences.remove(TONALITIES_KEY)
            preferences.remove(CHORD_CATEGORIES_KEY)
            preferences.remove(STUDY_GROUPS_KEY)
        }
    }

    private fun mapPreferences(preferences: Preferences): StudyPreferences {
        return StudyPreferences(
            filters = QuizFilters(
                topicIds = preferences[TOPIC_IDS_KEY].orEmpty(),
                difficulties = preferences[DIFFICULTIES_KEY]
                    .orEmpty()
                    .mapNotNull { value -> enumValueOrNull<Difficulty>(value) }
                    .toSet(),
                contentTypes = preferences[CONTENT_TYPES_KEY]
                    .orEmpty()
                    .mapNotNull { value -> enumValueOrNull<QuizContentType>(value) }
                    .toSet(),
                tonalities = preferences[TONALITIES_KEY].orEmpty(),
                chordCategories = preferences[CHORD_CATEGORIES_KEY].orEmpty(),
                studyGroups = preferences[STUDY_GROUPS_KEY].orEmpty()
            )
        )
    }

    private inline fun <reified T : Enum<T>> enumValueOrNull(value: String): T? {
        return runCatching { enumValueOf<T>(value) }.getOrNull()
    }

    private companion object {
        val TOPIC_IDS_KEY = stringSetPreferencesKey("topic_ids")
        val DIFFICULTIES_KEY = stringSetPreferencesKey("difficulties")
        val CONTENT_TYPES_KEY = stringSetPreferencesKey("content_types")
        val TONALITIES_KEY = stringSetPreferencesKey("tonalities")
        val CHORD_CATEGORIES_KEY = stringSetPreferencesKey("chord_categories")
        val STUDY_GROUPS_KEY = stringSetPreferencesKey("study_groups")
    }
}
