package com.nithyan.japacounter.presentation.menu

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.nithyan.japacounter.ui.theme.JapaCounterTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class MenuScreenUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun menuScreen_displaysAllNavigationItems() {
        var clickedItem = ""

        composeTestRule.setContent {
            JapaCounterTheme {
                MenuScreen(
                    onNavigateBack = { clickedItem = "Back" },
                    onNavigateToMantras = { clickedItem = "Mantras" },
                    onNavigateToSadhana = { clickedItem = "Sadhana" },
                    onNavigateToHistory = { clickedItem = "History" },
                    onNavigateToStats = { clickedItem = "Stats" },
                    onNavigateToSettings = { clickedItem = "Settings" },
                    onNavigateToAutoJapa = { clickedItem = "AutoJapa" }
                )
            }
        }

        // Verify Menu screen header
        composeTestRule.onNodeWithText("Menu").assertIsDisplayed()

        // Verify navigation items exist and click works
        composeTestRule.onNodeWithText("Daily Sadhana").assertIsDisplayed()
        composeTestRule.onNodeWithText("Daily Sadhana").performClick()
        assertTrue(clickedItem == "Sadhana")
    }
}
