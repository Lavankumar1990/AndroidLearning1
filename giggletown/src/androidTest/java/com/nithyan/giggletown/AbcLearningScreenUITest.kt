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
import com.nithyan.giggletown.ui.screens.AbcLearningScreen
import com.nithyan.giggletown.ui.theme.GiggleTownTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AbcLearningScreenUITest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun abcLearningScreen_displaysCapitalLetterAndWord() {
        composeTestRule.setContent {
            val context = LocalContext.current
            val audioEngine = remember { AudioEngine(context) }
            val toddlerSettings = remember { ToddlerSettings() }
            GiggleTownTheme {
                AbcLearningScreen(
                    audioEngine = audioEngine,
                    toddlerSettings = toddlerSettings,
                    onBackClick = {}
                )
            }
        }

        composeTestRule.onNodeWithText("CAPITAL ABCs").assertIsDisplayed()
        composeTestRule.onNodeWithText("Apple").assertIsDisplayed()
    }

    @Test
    fun abcLearningScreen_displaysPrevAndNextButtons() {
        composeTestRule.setContent {
            val context = LocalContext.current
            val audioEngine = remember { AudioEngine(context) }
            val toddlerSettings = remember { ToddlerSettings() }
            GiggleTownTheme {
                AbcLearningScreen(
                    audioEngine = audioEngine,
                    toddlerSettings = toddlerSettings,
                    onBackClick = {}
                )
            }
        }

        composeTestRule.onNodeWithText("◀ Prev").assertIsDisplayed()
        composeTestRule.onNodeWithText("Next ▶").assertIsDisplayed()
    }

    @Test
    fun abcLearningScreen_tappingNextLetter_advancesLetterToButterfly() {
        composeTestRule.setContent {
            val context = LocalContext.current
            val audioEngine = remember { AudioEngine(context) }
            val toddlerSettings = remember { ToddlerSettings() }
            GiggleTownTheme {
                AbcLearningScreen(
                    audioEngine = audioEngine,
                    toddlerSettings = toddlerSettings,
                    onBackClick = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Apple").assertIsDisplayed()
        composeTestRule.onNodeWithText("Next ▶").performClick()
        composeTestRule.onNodeWithText("Butterfly").assertIsDisplayed()
    }
}