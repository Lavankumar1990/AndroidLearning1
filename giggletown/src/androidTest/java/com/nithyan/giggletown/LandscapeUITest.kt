package com.nithyan.giggletown

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.nithyan.giggletown.audio.AudioEngine
import com.nithyan.giggletown.data.ToddlerSettings
import com.nithyan.giggletown.ui.screens.AbcLearningScreen
import com.nithyan.giggletown.ui.screens.AbcMatchingScreen
import com.nithyan.giggletown.ui.screens.AbcTracingScreen
import com.nithyan.giggletown.ui.screens.HomeScreen
import com.nithyan.giggletown.ui.screens.NumberPopScreen
import com.nithyan.giggletown.ui.screens.NumbersTrainScreen
import com.nithyan.giggletown.ui.theme.GiggleTownTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Compose UI Instrumented Tests verifying landscape layout rendering (maxWidth > maxHeight).
 */
@RunWith(AndroidJUnit4::class)
class LandscapeUITest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun homeScreen_rendersCleanlyInLandscape() {
        composeTestRule.setContent {
            val context = LocalContext.current
            val audioEngine = remember { AudioEngine(context) }
            val toddlerSettings = remember { ToddlerSettings() }
            GiggleTownTheme {
                Box(modifier = Modifier.size(width = 800.dp, height = 400.dp)) {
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
        }

        composeTestRule.onNodeWithText("GiggleTown").assertIsDisplayed()
        composeTestRule.onNodeWithText("CAPITAL ABCs").assertIsDisplayed()
        composeTestRule.onNodeWithText("NUMBERS 1 to 100").assertIsDisplayed()
    }

    @Test
    fun abcLearningScreen_rendersCleanlyInLandscape() {
        composeTestRule.setContent {
            val context = LocalContext.current
            val audioEngine = remember { AudioEngine(context) }
            val toddlerSettings = remember { ToddlerSettings() }
            GiggleTownTheme {
                Box(modifier = Modifier.size(width = 800.dp, height = 400.dp)) {
                    AbcLearningScreen(
                        audioEngine = audioEngine,
                        toddlerSettings = toddlerSettings,
                        onBackClick = {}
                    )
                }
            }
        }

        composeTestRule.onNodeWithText("CAPITAL ABCs").assertIsDisplayed()
        composeTestRule.onNodeWithText("Apple").assertIsDisplayed()
        composeTestRule.onNodeWithText("Next ▶").assertIsDisplayed()
    }

    @Test
    fun abcTracingScreen_rendersCleanlyInLandscape() {
        composeTestRule.setContent {
            val context = LocalContext.current
            val audioEngine = remember { AudioEngine(context) }
            val toddlerSettings = remember { ToddlerSettings() }
            GiggleTownTheme {
                Box(modifier = Modifier.size(width = 800.dp, height = 400.dp)) {
                    AbcTracingScreen(
                        audioEngine = audioEngine,
                        toddlerSettings = toddlerSettings,
                        onBackClick = {}
                    )
                }
            }
        }

        composeTestRule.onNodeWithText("Tracing A").assertIsDisplayed()
        composeTestRule.onNodeWithText("Trace with finger! 👆").assertIsDisplayed()
    }

    @Test
    fun abcMatchingScreen_rendersCleanlyInLandscape() {
        composeTestRule.setContent {
            val context = LocalContext.current
            val audioEngine = remember { AudioEngine(context) }
            val toddlerSettings = remember { ToddlerSettings() }
            GiggleTownTheme {
                Box(modifier = Modifier.size(width = 800.dp, height = 400.dp)) {
                    AbcMatchingScreen(
                        audioEngine = audioEngine,
                        toddlerSettings = toddlerSettings,
                        onBackClick = {}
                    )
                }
            }
        }

        composeTestRule.onNodeWithText("Letter Matching").assertIsDisplayed()
        composeTestRule.onNodeWithText("A").assertIsDisplayed()
    }

    @Test
    fun numbersTrainScreen_rendersCleanlyInLandscape() {
        composeTestRule.setContent {
            val context = LocalContext.current
            val audioEngine = remember { AudioEngine(context) }
            GiggleTownTheme {
                Box(modifier = Modifier.size(width = 800.dp, height = 400.dp)) {
                    NumbersTrainScreen(
                        audioEngine = audioEngine,
                        initialChapterId = 1,
                        onBackClick = {}
                    )
                }
            }
        }

        composeTestRule.onNodeWithText("Number Train 🚂").assertIsDisplayed()
        composeTestRule.onNodeWithText("ENGINE").assertIsDisplayed()
    }

    @Test
    fun numberPopScreen_rendersCleanlyInLandscape() {
        composeTestRule.setContent {
            val context = LocalContext.current
            val audioEngine = remember { AudioEngine(context) }
            GiggleTownTheme {
                Box(modifier = Modifier.size(width = 800.dp, height = 400.dp)) {
                    NumberPopScreen(
                        audioEngine = audioEngine,
                        onBackClick = {}
                    )
                }
            }
        }

        composeTestRule.onNodeWithText("Pop to 100! 🎈").assertIsDisplayed()
        composeTestRule.onNodeWithText("1-10").assertIsDisplayed()
    }
}