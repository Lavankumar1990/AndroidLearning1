package com.nithyan.japacounter.presentation.history

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.nithyan.japacounter.domain.model.JapaSession
import com.nithyan.japacounter.ui.theme.JapaCounterTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class HistoryScreenUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun sessionHistoryCard_displaysSessionDetailsAndHandlesClick() {
        val sampleSession = JapaSession(
            id = 100L,
            mantraId = 1L,
            startTime = System.currentTimeMillis() - 900000L,
            endTime = System.currentTimeMillis(),
            repetitionCount = 108,
            malaCount = 1,
            duration = 900000L // 15 mins
        )
        val item = JapaSessionWithMantra(
            session = sampleSession,
            mantraName = "Hare Krishna Mahamantra"
        )

        var cardClicked = false

        composeTestRule.setContent {
            JapaCounterTheme {
                SessionHistoryCard(
                    sessionWithMantra = item,
                    onClick = { cardClicked = true }
                )
            }
        }

        // Verify mantra name and count details
        composeTestRule.onNodeWithText("Hare Krishna Mahamantra").assertIsDisplayed()
        composeTestRule.onNodeWithText("108 repetitions (1 Malas)").assertIsDisplayed()

        // Tap session card
        composeTestRule.onNodeWithText("Hare Krishna Mahamantra").performClick()
        assertTrue(cardClicked)
    }
}
