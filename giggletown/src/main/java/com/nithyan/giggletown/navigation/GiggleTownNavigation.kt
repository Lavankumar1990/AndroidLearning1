package com.nithyan.giggletown.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.nithyan.giggletown.audio.AudioEngine
import com.nithyan.giggletown.data.ToddlerSettings
import com.nithyan.giggletown.ui.screens.AbcLearningScreen
import com.nithyan.giggletown.ui.screens.AbcMatchingScreen
import com.nithyan.giggletown.ui.screens.AbcTracingScreen
import com.nithyan.giggletown.ui.screens.HomeScreen
import com.nithyan.giggletown.ui.screens.NumberPopScreen
import com.nithyan.giggletown.ui.screens.NumbersTrainScreen
import com.nithyan.giggletown.ui.screens.ParentZoneScreen

object GiggleTownRoutes {
    const val HOME = "home"
    const val ABC_LEARNING = "abc_learning"
    const val ABC_TRACING = "abc_tracing"
    const val ABC_MATCHING = "abc_matching"
    const val NUMBERS_TRAIN = "numbers_train/{startChapter}"
    const val NUMBER_POP = "number_pop"
    const val PARENT_ZONE = "parent_zone"

    fun numbersTrainRoute(startChapter: Int = 1) = "numbers_train/$startChapter"
}

/**
 * Compose Navigation Host for GiggleTown ABCs & 1-100 with ToddlerSettings integration.
 */
@Composable
fun GiggleTownNavHost(
    audioEngine: AudioEngine,
    toddlerSettings: ToddlerSettings,
    navController: NavHostController = rememberNavController()
) {
    fun safeNavigate(route: String) {
        if (navController.currentDestination?.route != route) {
            navController.navigate(route) {
                launchSingleTop = true
            }
        }
    }

    fun safePopBack() {
        if (navController.previousBackStackEntry != null) {
            navController.popBackStack()
        }
    }

    NavHost(
        navController = navController,
        startDestination = GiggleTownRoutes.HOME
    ) {
        composable(GiggleTownRoutes.HOME) {
            HomeScreen(
                audioEngine = audioEngine,
                toddlerSettings = toddlerSettings,
                onNavigateToAbcLearning = { safeNavigate(GiggleTownRoutes.ABC_LEARNING) },
                onNavigateToAbcTracing = { safeNavigate(GiggleTownRoutes.ABC_TRACING) },
                onNavigateToAbcMatching = { safeNavigate(GiggleTownRoutes.ABC_MATCHING) },
                onNavigateToNumberPop = { safeNavigate(GiggleTownRoutes.NUMBER_POP) },
                onNavigateToNumberTrain = { chapterId ->
                    safeNavigate(GiggleTownRoutes.numbersTrainRoute(chapterId))
                },
                onNavigateToParentZone = { safeNavigate(GiggleTownRoutes.PARENT_ZONE) }
            )
        }

        composable(GiggleTownRoutes.ABC_LEARNING) {
            AbcLearningScreen(
                audioEngine = audioEngine,
                toddlerSettings = toddlerSettings,
                onBackClick = { safePopBack() }
            )
        }

        composable(GiggleTownRoutes.ABC_TRACING) {
            AbcTracingScreen(
                audioEngine = audioEngine,
                toddlerSettings = toddlerSettings,
                onBackClick = { safePopBack() }
            )
        }

        composable(GiggleTownRoutes.ABC_MATCHING) {
            AbcMatchingScreen(
                audioEngine = audioEngine,
                toddlerSettings = toddlerSettings,
                onBackClick = { safePopBack() }
            )
        }

        composable(
            route = GiggleTownRoutes.NUMBERS_TRAIN,
            arguments = listOf(navArgument("startChapter") { type = NavType.IntType; defaultValue = 1 })
        ) { backStackEntry ->
            val startChapter = backStackEntry.arguments?.getInt("startChapter") ?: 1
            NumbersTrainScreen(
                audioEngine = audioEngine,
                initialChapterId = startChapter,
                onBackClick = { safePopBack() }
            )
        }

        composable(GiggleTownRoutes.NUMBER_POP) {
            NumberPopScreen(
                audioEngine = audioEngine,
                onBackClick = { safePopBack() }
            )
        }

        composable(GiggleTownRoutes.PARENT_ZONE) {
            ParentZoneScreen(
                audioEngine = audioEngine,
                toddlerSettings = toddlerSettings,
                onBackClick = { safePopBack() }
            )
        }
    }
}