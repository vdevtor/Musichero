package com.vdevitor.musichero.app

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.vdevitor.musichero.core.designsystem.theme.MusicHeroTheme
import com.vdevitor.musichero.core.navigation.AppDestination
import com.vdevitor.musichero.feature.home.HomeRoute
import com.vdevitor.musichero.feature.quiz.QuizRoute

@Composable
fun MusicHeroApp() {
    MusicHeroTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            val navController = rememberNavController()

            NavHost(
                navController = navController,
                startDestination = AppDestination.Home.route
            ) {
                composable(AppDestination.Home.route) {
                    HomeRoute(
                        onStartQuiz = {
                            navController.navigate(AppDestination.Quiz.route)
                        }
                    )
                }

                composable(AppDestination.Quiz.route) {
                    QuizRoute(
                        onNavigateBack = {
                            navController.popBackStack()
                        }
                    )
                }
            }
        }
    }
}
