package com.nithyan.giggletown

import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.nithyan.giggletown.audio.AudioEngine
import com.nithyan.giggletown.ui.screens.NumbersTrainScreen
import com.nithyan.giggletown.ui.theme.GiggleTownTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NumbersTrainScreenUITest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun numbersTrainScreen_displaysTitleAndCarriageInstruction() {
        composeTestRule.setContent {
            val context = LocalContext.current
            val audioEngine = remember { AudioEngine(context) }
            GiggleTownTheme {
                NumbersTrainScreen(
                    audioEngine = audioEngine,
                    initialChapterId = 1,
                    onBackClick = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Number Train 🚂").assertIsDisplayed()
        composeTestRule.onNodeWithText("Tap any carriage to count aloud! 🚂").assertIsDisplayed()
        composeTestRule.onNodeWithText("ENGINE").assertIsDisplayed()
    }

    @Test
    fun numbersTrainScreen_displaysChapterTabs() {
        composeTestRule.setContent {
            val context = LocalContext.current
            val audioEngine = remember { AudioEngine(context) }
            GiggleTownTheme {
                NumbersTrainScreen(
                    audioEngine = audioEngine,
                    initialChapterId = 1,
                    onBackClick = {}
                )
            }
        }

        composeTestRule.onNodeWithText("🌟 1 - 10").assertIsDisplayed()
        composeTestRule.onNodeWithText("🦆 11 - 20").assertIsDisplayed()
    }

    @Test
    fun numbersTrainScreen_tappingChapterTab_updatesChapterTitle() {
        composeTestRule.setContent {
            val context = LocalContext.current
            val audioEngine = remember { AudioEngine(context) }
            GiggleTownTheme {
                NumbersTrainScreen(
                    audioEngine = audioEngine,
                    initialChapterId = 1,
                    onBackClick = {}
                )
            }
        }

        composeTestRule.onNodeWithText("🦆 11 - 20").performClick()
        composeTestRule.onNodeWithText("Objects in Chapter: 🦆 Little Ducks").assertIsDisplayed()
    }
}