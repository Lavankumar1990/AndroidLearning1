package com.nithyan.giggletown

import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.nithyan.giggletown.audio.AudioEngine
import com.nithyan.giggletown.data.ToddlerSettings
import com.nithyan.giggletown.ui.screens.ParentZoneScreen
import com.nithyan.giggletown.ui.theme.GiggleTownTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ParentZoneScreenUITest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun parentZoneScreen_displaysHeaderAndLearningStats() {
        composeTestRule.setContent {
            val context = LocalContext.current
            val audioEngine = remember { AudioEngine(context) }
            val toddlerSettings = remember { ToddlerSettings() }
            GiggleTownTheme {
                ParentZoneScreen(
                    audioEngine = audioEngine,
                    toddlerSettings = toddlerSettings,
                    onBackClick = {}
                )
            }
        }

        composeTestRule.onNodeWithText("🔒 Parent Zone").assertIsDisplayed()
        composeTestRule.onNodeWithText("🔤 Toddler Letter Mode").assertIsDisplayed()
        composeTestRule.onNodeWithText("Capital Letters Only (A-Z) ⭐ Recommended").assertIsDisplayed()
        composeTestRule.onNodeWithText("📊 Toddler Learning Progress").assertIsDisplayed()
    }

    @Test
    fun parentZoneScreen_displaysSettingsAndResetButton() {
        composeTestRule.setContent {
            val context = LocalContext.current
            val audioEngine = remember { AudioEngine(context) }
            val toddlerSettings = remember { ToddlerSettings() }
            GiggleTownTheme {
                ParentZoneScreen(
                    audioEngine = audioEngine,
                    toddlerSettings = toddlerSettings,
                    onBackClick = {}
                )
            }
        }

        composeTestRule.onNodeWithText("🔊 Sound & Voiceover Settings").assertIsDisplayed()
        composeTestRule.onNodeWithText("Enable Audio Voiceovers").assertIsDisplayed()
        composeTestRule.onNodeWithText("Reset Learning Stats").assertIsDisplayed()
    }
}