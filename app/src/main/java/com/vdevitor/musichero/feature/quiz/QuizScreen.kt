package com.vdevitor.musichero.feature.quiz

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.vdevitor.musichero.core.ui.components.QuestionOptionCard
import com.vdevitor.musichero.domain.model.QuizQuestion

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(
    uiState: QuizUiState,
    onNavigateBack: () -> Unit,
    onOptionSelected: (String) -> Unit,
    onPrimaryAction: () -> Unit,
    onRestartSession: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(text = "Sessao de quiz")
                },
                navigationIcon = {
                    TextButton(onClick = onNavigateBack) {
                        Text(text = "Voltar")
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                uiState.isLoading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }

                !uiState.errorMessage.isNullOrBlank() -> {
                    ErrorState(
                        message = uiState.errorMessage,
                        onRetry = onRestartSession,
                        onNavigateBack = onNavigateBack
                    )
                }

                uiState.questions.isEmpty() -> {
                    EmptyQuizState(
                        onNavigateBack = onNavigateBack,
                        onRetry = onRestartSession
                    )
                }

                uiState.isCompleted -> {
                    ResultState(
                        correctAnswers = uiState.correctAnswers,
                        totalQuestions = uiState.questions.size,
                        onRestartSession = onRestartSession,
                        onNavigateBack = onNavigateBack
                    )
                }

                else -> {
                    ActiveQuizState(
                        uiState = uiState,
                        onOptionSelected = onOptionSelected,
                        onPrimaryAction = onPrimaryAction
                    )
                }
            }
        }
    }
}

@Composable
private fun ActiveQuizState(
    uiState: QuizUiState,
    onOptionSelected: (String) -> Unit,
    onPrimaryAction: () -> Unit
) {
    val currentQuestion = uiState.currentQuestion ?: return
    val questionNumber = uiState.currentIndex + 1
    val progress = questionNumber / uiState.questions.size.toFloat()
    val isLastQuestion = uiState.currentIndex == uiState.questions.lastIndex

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Questao $questionNumber de ${uiState.questions.size}",
                    style = MaterialTheme.typography.titleMedium
                )
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        item {
            QuestionHeader(question = currentQuestion)
        }

        items(
            items = currentQuestion.options,
            key = { option -> option.id }
        ) { option ->
            val isSelected = uiState.selectedOptionId == option.id
            val isCorrectAnswer = option.id == currentQuestion.correctOptionId
            val isWrongSelection = uiState.isAnswerRevealed && isSelected && !isCorrectAnswer

            QuestionOptionCard(
                option = option,
                isSelected = isSelected,
                isAnswerRevealed = uiState.isAnswerRevealed,
                isCorrectAnswer = isCorrectAnswer,
                isWrongSelection = isWrongSelection,
                onClick = {
                    onOptionSelected(option.id)
                }
            )
        }

        if (uiState.isAnswerRevealed) {
            item {
                AnswerFeedback(
                    question = currentQuestion,
                    selectedOptionId = uiState.selectedOptionId
                )
            }
        }

        item {
            Button(
                onClick = onPrimaryAction,
                enabled = uiState.isAnswerRevealed || uiState.selectedOptionId != null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = when {
                        !uiState.isAnswerRevealed -> "Confirmar resposta"
                        isLastQuestion -> "Ver resultado"
                        else -> "Proxima questao"
                    }
                )
            }
        }
    }
}

@Composable
private fun QuestionHeader(question: QuizQuestion) {
    Card {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = question.prompt,
                style = MaterialTheme.typography.titleLarge
            )

            question.supportingText?.let { supportingText ->
                Text(
                    text = supportingText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = buildString {
                    append(question.difficulty.label)
                    append(" | ")
                    append(question.contentType.label)
                    question.tonality?.let {
                        append(" | ")
                        append(it)
                    }
                },
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AnswerFeedback(
    question: QuizQuestion,
    selectedOptionId: String?
) {
    val answeredCorrectly = selectedOptionId == question.correctOptionId

    Card {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = if (answeredCorrectly) "Resposta correta" else "Resposta incorreta",
                style = MaterialTheme.typography.titleMedium,
                color = if (answeredCorrectly) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.error
                }
            )
            Text(
                text = question.explanation,
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

@Composable
private fun ResultState(
    correctAnswers: Int,
    totalQuestions: Int,
    onRestartSession: () -> Unit,
    onNavigateBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Sessao concluida",
            style = MaterialTheme.typography.headlineMedium
        )
        Text(
            text = "$correctAnswers de $totalQuestions respostas corretas",
            style = MaterialTheme.typography.titleLarge
        )
        Text(
            text = "Use esse resultado como feedback rapido. No MVP, o foco e recorrencia de estudo, nao gamificacao excessiva.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Button(
            onClick = onRestartSession,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Refazer sessao")
        }
        TextButton(onClick = onNavigateBack) {
            Text(text = "Voltar aos filtros")
        }
    }
}

@Composable
private fun EmptyQuizState(
    onNavigateBack: () -> Unit,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Nenhuma questao encontrada",
            style = MaterialTheme.typography.headlineSmall
        )
        Text(
            text = "Os filtros atuais nao retornaram exercicios. Ajuste as opcoes ou gere uma nova sessao.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Button(
            onClick = onRetry,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Tentar novamente")
        }
        TextButton(onClick = onNavigateBack) {
            Text(text = "Voltar aos filtros")
        }
    }
}

@Composable
private fun ErrorState(
    message: String,
    onRetry: () -> Unit,
    onNavigateBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Falha ao carregar o quiz",
            style = MaterialTheme.typography.headlineSmall
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Button(
            onClick = onRetry,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Tentar novamente")
        }
        TextButton(onClick = onNavigateBack) {
            Text(text = "Voltar")
        }
    }
}
