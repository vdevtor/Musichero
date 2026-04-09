package com.vdevitor.musichero.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vdevitor.musichero.core.extensions.toggle
import com.vdevitor.musichero.domain.model.Difficulty
import com.vdevitor.musichero.domain.model.QuizContentType
import com.vdevitor.musichero.domain.model.QuizFilters
import com.vdevitor.musichero.domain.repository.QuizRepository
import com.vdevitor.musichero.domain.repository.UserPreferencesRepository
import com.vdevitor.musichero.domain.usecase.GetQuizFilterOptionsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class HomeViewModel(
    private val quizRepository: QuizRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val getQuizFilterOptionsUseCase: GetQuizFilterOptionsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState = _uiState.asStateFlow()

    init {
        observeHomeState()
    }

    fun onTopicToggled(topicId: String) {
        updateFilters { filters ->
            filters.copy(topicIds = filters.topicIds.toggle(topicId))
        }
    }

    fun onDifficultyToggled(difficulty: Difficulty) {
        updateFilters { filters ->
            filters.copy(difficulties = filters.difficulties.toggle(difficulty))
        }
    }

    fun onContentTypeToggled(contentType: QuizContentType) {
        updateFilters { filters ->
            filters.copy(contentTypes = filters.contentTypes.toggle(contentType))
        }
    }

    fun onTonalityToggled(tonality: String) {
        updateFilters { filters ->
            filters.copy(tonalities = filters.tonalities.toggle(tonality))
        }
    }

    fun onChordCategoryToggled(chordCategory: String) {
        updateFilters { filters ->
            filters.copy(chordCategories = filters.chordCategories.toggle(chordCategory))
        }
    }

    fun onStudyGroupToggled(studyGroup: String) {
        updateFilters { filters ->
            filters.copy(studyGroups = filters.studyGroups.toggle(studyGroup))
        }
    }

    fun onClearFilters() {
        viewModelScope.launch {
            userPreferencesRepository.clearFilters()
        }
    }

    private fun observeHomeState() {
        viewModelScope.launch {
            combine(
                quizRepository.observeCatalog(),
                userPreferencesRepository.userPreferences
            ) { catalog, preferences ->
                val activeFilters = preferences.filters
                val matchingQuestions = catalog.questions.filter { question ->
                    question.matches(activeFilters)
                }

                HomeUiState(
                    isLoading = false,
                    totalTopics = catalog.topics.size,
                    totalQuestions = catalog.questions.size,
                    matchingQuestionsCount = matchingQuestions.size,
                    selectedFilters = activeFilters,
                    filterOptions = getQuizFilterOptionsUseCase(catalog),
                    topicSummaries = catalog.topics
                        .sortedBy { it.title }
                        .map { topic ->
                            TopicSummaryUiModel(
                                topic = topic,
                                questionCount = catalog.questions.count { it.topicId == topic.id }
                            )
                        },
                    canStartQuiz = matchingQuestions.isNotEmpty()
                )
            }
                .catch { throwable ->
                    emit(
                        HomeUiState(
                            isLoading = false,
                            errorMessage = throwable.message ?: "Nao foi possivel carregar os quizzes."
                        )
                    )
                }
                .collect { state ->
                    _uiState.value = state
                }
        }
    }

    private fun updateFilters(transform: (QuizFilters) -> QuizFilters) {
        viewModelScope.launch {
            val updatedFilters = transform(_uiState.value.selectedFilters)
            userPreferencesRepository.updateFilters(updatedFilters)
        }
    }
}
