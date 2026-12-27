package com.nithyan.japacounter.presentation.settings

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Language
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.nithyan.japacounter.ui.theme.JapaCounterTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class SettingsScreenUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun clickablePreference_displaysTitleSubtitleAndRespondsToClick() {
        var clicked = false

        composeTestRule.setContent {
            JapaCounterTheme {
                ClickablePreference(
                    title = "App Language",
                    subtitle = "English (English)",
                    icon = Icons.Default.Language,
                    onClick = { clicked = true }
                )
            }
        }

        // Verify title and subtitle are displayed
        composeTestRule.onNodeWithText("App Language").assertIsDisplayed()
        composeTestRule.onNodeWithText("English (English)").assertIsDisplayed()

        // Click preference
        composeTestRule.onNodeWithText("App Language").performClick()
        assertTrue(clicked)
    }
}
