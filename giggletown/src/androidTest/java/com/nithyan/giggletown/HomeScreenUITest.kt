package com.nithyan.giggletown

import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.nithyan.giggletown.audio.AudioEngine
import com.nithyan.giggletown.data.ToddlerSettings
import com.nithyan.giggletown.ui.screens.HomeScreen
import com.nithyan.giggletown.ui.theme.GiggleTownTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeScreenUITest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun homeScreen_displaysTitleAndMascot() {
        composeTestRule.setContent {
            val context = LocalContext.current
            val audioEngine = remember { AudioEngine(context) }
            val toddlerSettings = remember { ToddlerSettings() }
            GiggleTownTheme {
                HomeScreen(
                    audioEngine = audioEngine,
                    toddlerSettings = toddlerSettings,
                    onNavigateToAbcLearning = {},
                    onNavigateToAbcTracing = {},
                    onNavigateToAbcMatching = {},
                    onNavigateToNumberPop = {},
                    onNavigateToNumberTrain = {},
                    onNavigateToParentZone = {}
                )
            }
        }

        composeTestRule.onNodeWithText("GiggleTown").assertIsDisplayed()
        composeTestRule.onNodeWithText("ABCs & 1-100").assertIsDisplayed()
    }

    @Test
    fun homeScreen_displaysAbcAndNumberModules() {
        composeTestRule.setContent {
            val context = LocalContext.current
            val audioEngine = remember { AudioEngine(context) }
            val toddlerSettings = remember { ToddlerSettings() }
            GiggleTownTheme {
                HomeScreen(
                    audioEngine = audioEngine,
                    toddlerSettings = toddlerSettings,
                    onNavigateToAbcLearning = {},
                    onNavigateToAbcTracing = {},
                    onNavigateToAbcMatching = {},
                    onNavigateToNumberPop = {},
                    onNavigateToNumberTrain = {},
                    onNavigateToParentZone = {}
                )
            }
        }

        composeTestRule.onNodeWithText("CAPITAL ABCs").assertIsDisplayed()
        composeTestRule.onNodeWithText("NUMBERS 1 to 100").assertIsDisplayed()
    }

    @Test
    fun homeScreen_displaysToddlerButtons() {
        composeTestRule.setContent {
            val context = LocalContext.current
            val audioEngine = remember { AudioEngine(context) }
            val toddlerSettings = remember { ToddlerSettings() }
            GiggleTownTheme {
                HomeScreen(
                    audioEngine = audioEngine,
                    toddlerSettings = toddlerSettings,
                    onNavigateToAbcLearning = {},
                    onNavigateToAbcTracing = {},
                    onNavigateToAbcMatching = {},
                    onNavigateToNumberPop = {},
                    onNavigateToNumberTrain = {},
                    onNavigateToParentZone = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Letter Matching").assertIsDisplayed()
        composeTestRule.onNodeWithText("Tracing A-Z").assertIsDisplayed()
        composeTestRule.onNodeWithText("Phonics Songs").assertIsDisplayed()
        composeTestRule.onNodeWithText("1-10 Count").assertIsDisplayed()
        composeTestRule.onNodeWithText("Pop to 100!").assertIsDisplayed()
        composeTestRule.onNodeWithText("Number Train Ride").assertIsDisplayed()
    }

    @Test
    fun homeScreen_tappingParentsButton_opensParentGateDialog() {
        composeTestRule.setContent {
            val context = LocalContext.current
            val audioEngine = remember { AudioEngine(context) }
            val toddlerSettings = remember { ToddlerSettings() }
            GiggleTownTheme {
                HomeScreen(
                    audioEngine = audioEngine,
                    toddlerSettings = toddlerSettings,
                    onNavigateToAbcLearning = {},
                    onNavigateToAbcTracing = {},
                    onNavigateToAbcMatching = {},
                    onNavigateToNumberPop = {},
                    onNavigateToNumberTrain = {},
                    onNavigateToParentZone = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Parents").performClick()
        composeTestRule.onNodeWithText("🔒 Grown-Ups Gate").assertIsDisplayed()
    }
}