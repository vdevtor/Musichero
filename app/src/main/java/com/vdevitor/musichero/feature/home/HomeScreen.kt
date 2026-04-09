package com.vdevitor.musichero.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.vdevitor.musichero.core.ui.components.FilterChipSection
import com.vdevitor.musichero.core.ui.components.MetricCard
import com.vdevitor.musichero.domain.model.Difficulty
import com.vdevitor.musichero.domain.model.QuizContentType
import com.vdevitor.musichero.domain.model.QuizTopic

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onStartQuiz: () -> Unit,
    onTopicToggled: (String) -> Unit,
    onDifficultyToggled: (Difficulty) -> Unit,
    onContentTypeToggled: (QuizContentType) -> Unit,
    onTonalityToggled: (String) -> Unit,
    onChordCategoryToggled: (String) -> Unit,
    onStudyGroupToggled: (String) -> Unit,
    onClearFilters: () -> Unit
) {
    var isStudyMapExpanded by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(text = "MusicHero")
                },
                actions = {
                    if (uiState.selectedFilters.hasActiveFilters()) {
                        TextButton(onClick = onClearFilters) {
                            Text(text = "Limpar filtros")
                        }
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
            if (uiState.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                return@Box
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Estude teoria musical em sessoes curtas e recorrentes.",
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Text(
                            text = "A base local em JSON mantem o app simples no MVP e pronta para evoluir sem backend.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                item {
                    MetricCard(
                        title = "Temas cadastrados",
                        value = uiState.totalTopics.toString(),
                        supportingText = "Organizados por topicos independentes."
                    )
                }

                item {
                    MetricCard(
                        title = "Questoes no banco local",
                        value = uiState.totalQuestions.toString(),
                        supportingText = "Carregadas de arquivos JSON versionados no projeto."
                    )
                }

                item {
                    MetricCard(
                        title = "Questoes compativeis",
                        value = uiState.matchingQuestionsCount.toString(),
                        supportingText = "Atualizadas em tempo real conforme os filtros persistidos."
                    )
                }

                item {
                    FilterChipSection(
                        title = "Tema",
                        items = uiState.filterOptions.topics,
                        selectedItems = uiState.filterOptions.topics
                            .filter { topic -> topic.id in uiState.selectedFilters.topicIds }
                            .toSet(),
                        labelForItem = QuizTopic::title,
                        onToggle = { topic -> onTopicToggled(topic.id) }
                    )
                }

                item {
                    FilterChipSection(
                        title = "Dificuldade",
                        items = uiState.filterOptions.difficulties,
                        selectedItems = uiState.selectedFilters.difficulties,
                        labelForItem = Difficulty::label,
                        onToggle = onDifficultyToggled
                    )
                }

                item {
                    FilterChipSection(
                        title = "Tipo de conteudo",
                        items = uiState.filterOptions.contentTypes,
                        selectedItems = uiState.selectedFilters.contentTypes,
                        labelForItem = QuizContentType::label,
                        onToggle = onContentTypeToggled
                    )
                }

                item {
                    FilterChipSection(
                        title = "Tonalidade",
                        items = uiState.filterOptions.tonalities,
                        selectedItems = uiState.selectedFilters.tonalities,
                        labelForItem = { it },
                        onToggle = onTonalityToggled
                    )
                }

                item {
                    FilterChipSection(
                        title = "Categoria de acorde",
                        items = uiState.filterOptions.chordCategories,
                        selectedItems = uiState.selectedFilters.chordCategories,
                        labelForItem = { it },
                        onToggle = onChordCategoryToggled
                    )
                }

                item {
                    FilterChipSection(
                        title = "Grupos de estudo",
                        items = uiState.filterOptions.studyGroups,
                        selectedItems = uiState.selectedFilters.studyGroups,
                        labelForItem = { it },
                        onToggle = onStudyGroupToggled
                    )
                }

                if (!uiState.errorMessage.isNullOrBlank()) {
                    item {
                        Text(
                            text = uiState.errorMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }

                item {
                    StudyMapSectionHeader(
                        isExpanded = isStudyMapExpanded,
                        totalTopics = uiState.topicSummaries.size,
                        onToggle = {
                            isStudyMapExpanded = !isStudyMapExpanded
                        }
                    )
                }

                if (isStudyMapExpanded) {
                    items(
                        items = uiState.topicSummaries,
                        key = { summary -> summary.topic.id }
                    ) { summary ->
                        TopicSummaryCard(summary = summary)
                    }
                }

                item {
                    Button(
                        onClick = onStartQuiz,
                        enabled = uiState.canStartQuiz,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = "Iniciar sessao de quiz")
                    }
                }

                if (!uiState.canStartQuiz) {
                    item {
                        Text(
                            text = "Nenhuma questao atende aos filtros atuais. Ajuste a selecao para continuar.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StudyMapSectionHeader(
    isExpanded: Boolean,
    totalTopics: Int,
    onToggle: () -> Unit
) {
    Card {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Mapa de estudo",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "$totalTopics topicos organizados por tema.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            TextButton(onClick = onToggle) {
                Text(text = if (isExpanded) "Ocultar" else "Expandir")
            }
        }
    }
}

@Composable
private fun TopicSummaryCard(
    summary: TopicSummaryUiModel
) {
    Card {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = summary.topic.title,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = summary.topic.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "${summary.questionCount} questoes disponiveis",
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}
