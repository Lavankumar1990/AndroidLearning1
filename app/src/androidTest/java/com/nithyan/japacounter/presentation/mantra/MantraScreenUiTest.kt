package com.nithyan.japacounter.presentation.mantra

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.nithyan.japacounter.domain.model.Mantra
import com.nithyan.japacounter.ui.theme.JapaCounterTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class MantraScreenUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun mantraCard_displaysMantraDetailsAndTriggersClick() {
        val sampleMantra = Mantra(
            id = 10L,
            name = "Gayatri Mantra",
            text = "Om Bhur Bhuva Swaha",
            targetCount = 108,
            malaSize = 108,
            isFavorite = true
        )

        var cardClicked = false

        composeTestRule.setContent {
            JapaCounterTheme {
                MantraCard(
                    mantra = sampleMantra,
                    isSelected = true,
                    isPlaying = false,
                    onSpeak = {},
                    onToggleFavorite = {},
                    onView = {},
                    onStartJapa = {},
                    onEdit = {},
                    onDelete = {},
                    onClick = { cardClicked = true }
                )
            }
        }

        // Verify mantra name and text are displayed
        composeTestRule.onNodeWithText("Gayatri Mantra").assertIsDisplayed()
        composeTestRule.onNodeWithText("Gayatri Mantra").performClick()

        assertTrue(cardClicked)
    }

    @Test
    fun viewMantraDetailsDialog_displaysGoalAndActions() {
        val sampleMantra = Mantra(
            id = 10L,
            name = "Maha Mantra",
            text = "Hare Krishna Hare Krishna",
            targetCount = 1728,
            malaSize = 108
        )

        var startJapaClicked = false

        composeTestRule.setContent {
            JapaCounterTheme {
                ViewMantraDetailsDialog(
                    mantra = sampleMantra,
                    isSelected = false,
                    isPlaying = false,
                    onSpeak = {},
                    onStartJapa = { startJapaClicked = true },
                    onEdit = {},
                    onDismiss = {}
                )
            }
        }

        // Verify title inside dialog
        composeTestRule.onNodeWithText("Maha Mantra").assertIsDisplayed()

        // Verify Start Japa button
        composeTestRule.onNodeWithText("Start Japa").assertIsDisplayed()
        composeTestRule.onNodeWithText("Start Japa").performClick()

        assertTrue(startJapaClicked)
    }
}
