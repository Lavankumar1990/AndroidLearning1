package com.nithyan.japacounter.core.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.nithyan.japacounter.presentation.history.HistoryScreen
import com.nithyan.japacounter.presentation.history.JapaSessionDetailScreen
import com.nithyan.japacounter.presentation.home.HomeScreen
import com.nithyan.japacounter.presentation.japa.JapaScreen
import com.nithyan.japacounter.presentation.mantra.MantraScreen
import com.nithyan.japacounter.presentation.menu.MenuScreen
import com.nithyan.japacounter.presentation.onboarding.OnboardingLanguageScreen
import com.nithyan.japacounter.presentation.sadhana.SadhanaScreen
import com.nithyan.japacounter.presentation.settings.SettingsScreen
import com.nithyan.japacounter.presentation.statistics.StatisticsScreen

@Composable
fun JapaCounterNavHost(
    navController: NavHostController,
    startDestination: Screen = Screen.Home
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable<Screen.Onboarding> {
            OnboardingLanguageScreen(
                onOnboardingComplete = {
                    runCatching {
                        navController.navigate(Screen.Home) {
                            popUpTo(Screen.Onboarding) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable<Screen.Home> {
            HomeScreen(
                onNavigateToJapa = { navController.navigate(Screen.Japa()) },
                onNavigateToMantras = { navController.navigate(Screen.Mantras) },
                onNavigateToMenu = { navController.navigate(Screen.Menu) },
                onNavigateToHistory = { navController.navigate(Screen.History) },
                onNavigateToSadhana = { navController.navigate(Screen.Sadhana) },
                onNavigateToSessionDetail = { sessionId ->
                    navController.navigate(Screen.SessionDetail(sessionId))
                }
            )
        }

        composable<Screen.Menu> {
            MenuScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToMantras = { navController.navigate(Screen.Mantras) },
                onNavigateToSadhana = { navController.navigate(Screen.Sadhana) },
                onNavigateToHistory = { navController.navigate(Screen.History) },
                onNavigateToStats = { navController.navigate(Screen.Statistics) },
                onNavigateToSettings = { navController.navigate(Screen.Settings) },
                onNavigateToAutoJapa = { navController.navigate(Screen.AutoJapa()) }
            )
        }

        composable<Screen.Sadhana> {
            SadhanaScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        composable<Screen.Japa> {
            JapaScreen(
                initialAutoMode = false,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToAutoJapa = { navController.navigate(Screen.AutoJapa()) }
            )
        }

        composable<Screen.AutoJapa> {
            JapaScreen(
                initialAutoMode = true,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToAutoJapa = {}
            )
        }
        
        composable<Screen.Mantras> {
            MantraScreen(
                onNavigateBack = { navController.popBackStack() },
                onStartJapa = { mantraId ->
                    navController.navigate(Screen.Japa(mantraId))
                }
            )
        }
        
        composable<Screen.History> {
            HistoryScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToSessionDetail = { sessionId ->
                    navController.navigate(Screen.SessionDetail(sessionId))
                }
            )
        }

        composable<Screen.SessionDetail> { backStackEntry ->
            val route = backStackEntry.toRoute<Screen.SessionDetail>()
            JapaSessionDetailScreen(
                sessionId = route.sessionId,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        composable<Screen.Statistics> {
            StatisticsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        composable<Screen.Settings> {
            SettingsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
