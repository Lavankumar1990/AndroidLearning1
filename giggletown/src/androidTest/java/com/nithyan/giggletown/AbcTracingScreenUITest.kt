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
import com.nithyan.giggletown.ui.screens.AbcTracingScreen
import com.nithyan.giggletown.ui.theme.GiggleTownTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AbcTracingScreenUITest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun abcTracingScreen_displaysTitleAndInstruction() {
        composeTestRule.setContent {
            val context = LocalContext.current
            val audioEngine = remember { AudioEngine(context) }
            val toddlerSettings = remember { ToddlerSettings() }
            GiggleTownTheme {
                AbcTracingScreen(
                    audioEngine = audioEngine,
                    toddlerSettings = toddlerSettings,
                    onBackClick = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Tracing A").assertIsDisplayed()
        composeTestRule.onNodeWithText("Trace with your finger! 👆").assertIsDisplayed()
    }

    @Test
    fun abcTracingScreen_displaysClearAndNavButtons() {
        composeTestRule.setContent {
            val context = LocalContext.current
            val audioEngine = remember { AudioEngine(context) }
            val toddlerSettings = remember { ToddlerSettings() }
            GiggleTownTheme {
                AbcTracingScreen(
                    audioEngine = audioEngine,
                    toddlerSettings = toddlerSettings,
                    onBackClick = {}
                )
            }
        }

        composeTestRule.onNodeWithText("🧹").assertIsDisplayed()
        composeTestRule.onNodeWithText("◀ Prev").assertIsDisplayed()
        composeTestRule.onNodeWithText("Next Letter ▶").assertIsDisplayed()
    }

    @Test
    fun abcTracingScreen_tappingNextLetter_updatesTitleToB() {
        composeTestRule.setContent {
            val context = LocalContext.current
            val audioEngine = remember { AudioEngine(context) }
            val toddlerSettings = remember { ToddlerSettings() }
            GiggleTownTheme {
                AbcTracingScreen(
                    audioEngine = audioEngine,
                    toddlerSettings = toddlerSettings,
                    onBackClick = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Tracing A").assertIsDisplayed()
        composeTestRule.onNodeWithText("Next Letter ▶").performClick()
        composeTestRule.onNodeWithText("Tracing B").assertIsDisplayed()
    }
}