package com.vdevitor.musichero.di

import com.vdevitor.musichero.core.common.DefaultDispatcherProvider
import com.vdevitor.musichero.core.common.DispatcherProvider
import com.vdevitor.musichero.data.local.asset.AssetQuizDataSource
import com.vdevitor.musichero.data.local.preferences.DataStoreUserPreferencesRepository
import com.vdevitor.musichero.data.repository.OfflineQuizRepository
import com.vdevitor.musichero.domain.repository.QuizRepository
import com.vdevitor.musichero.domain.repository.UserPreferencesRepository
import com.vdevitor.musichero.domain.usecase.CreateQuizSessionUseCase
import com.vdevitor.musichero.domain.usecase.GetQuizFilterOptionsUseCase
import com.vdevitor.musichero.feature.home.HomeViewModel
import com.vdevitor.musichero.feature.quiz.QuizViewModel
import kotlinx.serialization.json.Json
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

private val coreModule = module {
    single<DispatcherProvider> { DefaultDispatcherProvider() }
    single {
        Json {
            ignoreUnknownKeys = true
            isLenient = true
        }
    }
}

private val dataModule = module {
    single { AssetQuizDataSource(get(), get(), get()) }
    single<QuizRepository> { OfflineQuizRepository(get()) }
    single<UserPreferencesRepository> { DataStoreUserPreferencesRepository(get()) }
}

private val domainModule = module {
    factory { GetQuizFilterOptionsUseCase() }
    factory { CreateQuizSessionUseCase(get(), get(), get()) }
}

private val featureModule = module {
    viewModel { HomeViewModel(get(), get(), get()) }
    viewModel { QuizViewModel(get()) }
}

val appModules = listOf(
    coreModule,
    dataModule,
    domainModule,
    featureModule
)
