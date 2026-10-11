package com.nithyan.japacounter

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import com.nithyan.japacounter.core.navigation.JapaCounterNavHost
import com.nithyan.japacounter.core.navigation.Screen
import com.nithyan.japacounter.core.utils.setAppLanguageLocale
import com.nithyan.japacounter.domain.model.AppColorTheme
import com.nithyan.japacounter.domain.model.ThemeMode
import com.nithyan.japacounter.domain.repository.SettingsRepository
import com.nithyan.japacounter.service.AutoJapaService
import com.nithyan.japacounter.ui.theme.JapaCounterTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    @Inject
    lateinit var settingsRepository: SettingsRepository

    private var navigateToAutoJapaMantraId by mutableStateOf<Long?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleNotificationIntent(intent)

        setContent {
            val settings by settingsRepository.userSettings.collectAsStateWithLifecycle(
                initialValue = null
            )
            
            val isDarkTheme = when (settings?.themeMode) {
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
                ThemeMode.SYSTEM, null -> isSystemInDarkTheme()
            }

            val colorTheme = AppColorTheme.fromId(settings?.colorTheme ?: "saffron")

            LaunchedEffect(settings?.languageCode) {
                settings?.languageCode?.let { code ->
                    setAppLanguageLocale(this@MainActivity, code)
                }
            }

            JapaCounterTheme(
                darkTheme = isDarkTheme,
                colorTheme = colorTheme
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    if (settings != null) {
                        key(settings!!.isOnboardingCompleted) {
                            val navController = rememberNavController()
                            val initialMantraId = navigateToAutoJapaMantraId
                            val startDestination = if (settings!!.isOnboardingCompleted) {
                                if (initialMantraId != null) {
                                    Screen.AutoJapa(initialMantraId)
                                } else {
                                    Screen.Home
                                }
                            } else {
                                Screen.Onboarding
                            }

                            LaunchedEffect(navigateToAutoJapaMantraId) {
                                navigateToAutoJapaMantraId?.let { mantraId ->
                                    if (settings!!.isOnboardingCompleted) {
                                        navController.navigate(Screen.AutoJapa(mantraId)) {
                                            popUpTo(Screen.Home) { inclusive = false }
                                        }
                                        navigateToAutoJapaMantraId = null
                                    }
                                }
                            }

                            JapaCounterNavHost(
                                navController = navController,
                                startDestination = startDestination
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleNotificationIntent(intent)
    }

    private fun handleNotificationIntent(intent: Intent?) {
        val isServiceRunning = AutoJapaService.serviceState.value.isRunning
        val serviceMantraId = AutoJapaService.serviceState.value.mantra?.id
        
        if (intent?.action == AutoJapaService.ACTION_OPEN_AUTO_JAPA) {
            val mantraId = intent.getLongExtra(AutoJapaService.EXTRA_MANTRA_ID, -1L).takeIf { it != -1L } ?: serviceMantraId
            navigateToAutoJapaMantraId = mantraId ?: -1L
        } else if (isServiceRunning && serviceMantraId != null) {
            navigateToAutoJapaMantraId = serviceMantraId
        }
    }
}
