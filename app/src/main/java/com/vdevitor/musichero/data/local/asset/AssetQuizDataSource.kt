package com.vdevitor.musichero.data.local.asset

import android.content.Context
import com.vdevitor.musichero.core.common.DispatcherProvider
import com.vdevitor.musichero.data.mapper.toDomain
import com.vdevitor.musichero.data.model.TopicQuizBundleDto
import com.vdevitor.musichero.domain.model.QuizCatalog
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

class AssetQuizDataSource(
    private val context: Context,
    private val json: Json,
    private val dispatchers: DispatcherProvider
) {

    suspend fun loadCatalog(): QuizCatalog = withContext(dispatchers.io) {
        val files = context.assets
            .list(QUIZ_DIRECTORY)
            ?.filter { it.endsWith(JSON_EXTENSION) }
            ?.sorted()
            .orEmpty()

        val bundles = files.map { fileName ->
            val rawContent = context.assets
                .open("$QUIZ_DIRECTORY/$fileName")
                .bufferedReader()
                .use { it.readText() }

            val sanitizedContent = sanitizeJsonPayload(rawContent)

            json.decodeFromString<TopicQuizBundleDto>(sanitizedContent)
        }

        QuizCatalog(
            topics = bundles.map { it.topic.toDomain() },
            questions = bundles.flatMap { bundle ->
                bundle.questions.map { question ->
                    question.toDomain(bundle.topic.id)
                }
            }
        )
    }

    private companion object {
        const val QUIZ_DIRECTORY = "quizzes"
        const val JSON_EXTENSION = ".json"
        const val UTF8_BOM = "\uFEFF"
    }

    private fun sanitizeJsonPayload(rawContent: String): String {
        val contentWithoutBom = rawContent.removePrefix(UTF8_BOM).trim()

        return if (contentWithoutBom.startsWith("\"")) {
            json.decodeFromString<String>(contentWithoutBom)
        } else {
            contentWithoutBom
        }
    }
}
