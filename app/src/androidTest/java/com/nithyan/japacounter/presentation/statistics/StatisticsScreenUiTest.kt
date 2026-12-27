package com.nithyan.japacounter.presentation.statistics

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.nithyan.japacounter.ui.theme.JapaCounterTheme
import org.junit.Rule
import org.junit.Test

class StatisticsScreenUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun statCard_displaysTitleAndValue() {
        composeTestRule.setContent {
            JapaCounterTheme {
                StatCard(
                    title = "Total Japa Count",
                    value = "10,800"
                )
            }
        }

        // Verify value and title are rendered
        composeTestRule.onNodeWithText("10,800").assertIsDisplayed()
        composeTestRule.onNodeWithText("Total Japa Count").assertIsDisplayed()
    }
}
