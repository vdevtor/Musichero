package com.vdevitor.musichero.data.repository

import com.vdevitor.musichero.data.local.asset.AssetQuizDataSource
import com.vdevitor.musichero.domain.model.QuizCatalog
import com.vdevitor.musichero.domain.model.QuizFilters
import com.vdevitor.musichero.domain.model.QuizQuestion
import com.vdevitor.musichero.domain.repository.QuizRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class OfflineQuizRepository(
    private val assetQuizDataSource: AssetQuizDataSource
) : QuizRepository {

    private val cacheMutex = Mutex()
    private var cachedCatalog: QuizCatalog? = null

    override fun observeCatalog(): Flow<QuizCatalog> = flow {
        emit(loadCatalog())
    }

    override suspend fun getQuestions(filters: QuizFilters): List<QuizQuestion> {
        return loadCatalog()
            .questions
            .filter { question -> question.matches(filters) }
    }

    private suspend fun loadCatalog(): QuizCatalog {
        cachedCatalog?.let { return it }

        return cacheMutex.withLock {
            cachedCatalog ?: assetQuizDataSource.loadCatalog().also { loadedCatalog ->
                cachedCatalog = loadedCatalog
            }
        }
    }
}
