package com.vdevitor.musichero.feature.quiz

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun QuizRoute(
    onNavigateBack: () -> Unit,
    viewModel: QuizViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    QuizScreen(
        uiState = uiState,
        onNavigateBack = onNavigateBack,
        onOptionSelected = viewModel::onOptionSelected,
        onPrimaryAction = viewModel::onPrimaryAction,
        onRestartSession = viewModel::startNewSession
    )
}
