package com.fretbook.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.fretbook.app.ui.editor.EditorScreen
import com.fretbook.app.ui.home.HomeScreen

object Routes {
    const val HOME = "home"
    const val SETTINGS = "settings"
    const val EDITOR = "editor"          // editor?songId=123
    const val EDITOR_ARG = "songId"
    fun editor(songId: Long = 0) = "editor?songId=$songId"

    const val PRACTICE = "practice"
    fun practice(songId: Long) = "practice/$songId"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = Routes.HOME) {

        composable(Routes.HOME) {
            HomeScreen(
                onAddClick = { navController.navigate(Routes.editor(0)) },
                onSongClick = { id -> navController.navigate(Routes.editor(id)) },
                onPlayClick = { id -> navController.navigate(Routes.practice(id)) },
                onSettingsClick = { navController.navigate(Routes.SETTINGS) },
            )
        }

        composable(
            route = "${Routes.EDITOR}?${Routes.EDITOR_ARG}={${Routes.EDITOR_ARG}}",
            arguments = listOf(navArgument(Routes.EDITOR_ARG) {
                type = NavType.LongType
                defaultValue = 0L
            })
        ) { entry ->
            val songId = entry.arguments?.getLong(Routes.EDITOR_ARG) ?: 0L
            EditorScreen(
                songId = songId,
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() },
                onDeleted = { navController.popBackStack() },
                onPractice = { id -> navController.navigate(Routes.practice(id)) }
            )
        }

        composable(
            route = "${Routes.PRACTICE}/{songId}",
            arguments = listOf(navArgument("songId") { type = NavType.LongType })
        ) { entry ->
            val songId = entry.arguments?.getLong("songId") ?: 0L
            com.fretbook.app.ui.practice.PracticeScreen(
                songId = songId,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.SETTINGS) {
            com.fretbook.app.ui.settings.SettingsScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}