package com.nithyan.giggletown

import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.nithyan.giggletown.audio.AudioEngine
import com.nithyan.giggletown.data.ToddlerSettings
import com.nithyan.giggletown.ui.screens.AbcMatchingScreen
import com.nithyan.giggletown.ui.theme.GiggleTownTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AbcMatchingScreenUITest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun abcMatchingScreen_displaysTitleAndInstruction() {
        composeTestRule.setContent {
            val context = LocalContext.current
            val audioEngine = remember { AudioEngine(context) }
            val toddlerSettings = remember { ToddlerSettings() }
            GiggleTownTheme {
                AbcMatchingScreen(
                    audioEngine = audioEngine,
                    toddlerSettings = toddlerSettings,
                    onBackClick = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Letter Matching").assertIsDisplayed()
        composeTestRule.onNodeWithText("Match Letter A to the correct Picture!").assertIsDisplayed()
    }

    @Test
    fun abcMatchingScreen_displaysTargetCard() {
        composeTestRule.setContent {
            val context = LocalContext.current
            val audioEngine = remember { AudioEngine(context) }
            val toddlerSettings = remember { ToddlerSettings() }
            GiggleTownTheme {
                AbcMatchingScreen(
                    audioEngine = audioEngine,
                    toddlerSettings = toddlerSettings,
                    onBackClick = {}
                )
            }
        }

        composeTestRule.onNodeWithText("A").assertIsDisplayed()
        composeTestRule.onNodeWithText("Apple").assertIsDisplayed()
    }
}