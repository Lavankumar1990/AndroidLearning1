package com.nithyan.dailytasks.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.nithyan.dailytasks.feature.insights.StatRow
import com.nithyan.dailytasks.ui.theme.JapaCounterTheme
import org.junit.Rule
import org.junit.Test

class StatRowTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun statRow_rendersLabelAndValue() {
        composeTestRule.setContent {
            JapaCounterTheme {
                StatRow(label = "Completed Tasks", value = "12")
            }
        }

        composeTestRule.onNodeWithText("Completed Tasks").assertIsDisplayed()
        composeTestRule.onNodeWithText("12").assertIsDisplayed()
    }
}
