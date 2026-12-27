package com.nithyan.giggletown

import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.nithyan.giggletown.audio.AudioEngine
import com.nithyan.giggletown.ui.screens.NumberPopScreen
import com.nithyan.giggletown.ui.theme.GiggleTownTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NumberPopScreenUITest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun numberPopScreen_displaysTitleAndRanges() {
        composeTestRule.setContent {
            val context = LocalContext.current
            val audioEngine = remember { AudioEngine(context) }
            GiggleTownTheme {
                NumberPopScreen(
                    audioEngine = audioEngine,
                    onBackClick = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Pop to 100! 🎈").assertIsDisplayed()
        composeTestRule.onNodeWithText("1-10").assertIsDisplayed()
        composeTestRule.onNodeWithText("1-20").assertIsDisplayed()
        composeTestRule.onNodeWithText("1-50").assertIsDisplayed()
        composeTestRule.onNodeWithText("1-100").assertIsDisplayed()
    }

    @Test
    fun numberPopScreen_tappingMode10_updatesTargetText() {
        composeTestRule.setContent {
            val context = LocalContext.current
            val audioEngine = remember { AudioEngine(context) }
            GiggleTownTheme {
                NumberPopScreen(
                    audioEngine = audioEngine,
                    onBackClick = {}
                )
            }
        }

        composeTestRule.onNodeWithText("1-10").performClick()
        composeTestRule.onNodeWithText("Tap number 1 to pop! 🎈").assertIsDisplayed()
    }
}