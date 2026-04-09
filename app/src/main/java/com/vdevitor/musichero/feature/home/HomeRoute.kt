package com.vdevitor.musichero.feature.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun HomeRoute(
    onStartQuiz: () -> Unit,
    viewModel: HomeViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    HomeScreen(
        uiState = uiState,
        onStartQuiz = onStartQuiz,
        onTopicToggled = viewModel::onTopicToggled,
        onDifficultyToggled = viewModel::onDifficultyToggled,
        onContentTypeToggled = viewModel::onContentTypeToggled,
        onTonalityToggled = viewModel::onTonalityToggled,
        onChordCategoryToggled = viewModel::onChordCategoryToggled,
        onStudyGroupToggled = viewModel::onStudyGroupToggled,
        onClearFilters = viewModel::onClearFilters
    )
}
