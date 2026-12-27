package com.nithyan.giggletown

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.nithyan.giggletown.ui.components.ToddlerButton
import com.nithyan.giggletown.ui.theme.GiggleTownTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ToddlerButtonUITest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun toddlerButton_displaysEmojiAndText() {
        composeTestRule.setContent {
            GiggleTownTheme {
                ToddlerButton(
                    text = "Play Now",
                    iconEmoji = "▶️",
                    onClick = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Play Now").assertIsDisplayed()
        composeTestRule.onNodeWithText("▶️").assertIsDisplayed()
    }

    @Test
    fun toddlerButton_performsClickCallback() {
        var clicked = false

        composeTestRule.setContent {
            GiggleTownTheme {
                ToddlerButton(
                    text = "Pop to 100!",
                    iconEmoji = "🎈",
                    onClick = { clicked = true }
                )
            }
        }

        composeTestRule.onNodeWithText("Pop to 100!").performClick()
        assertTrue("OnClick callback should be triggered", clicked)
    }
}