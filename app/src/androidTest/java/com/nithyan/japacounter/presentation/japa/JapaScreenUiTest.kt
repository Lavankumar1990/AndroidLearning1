package com.nithyan.japacounter.presentation.japa

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.nithyan.japacounter.domain.model.Mantra
import com.nithyan.japacounter.ui.theme.JapaCounterTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class JapaScreenUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun japaCounterContent_displaysMantraAndIncrementsOnTap() {
        val sampleMantra = Mantra(id = 1L, name = "Om Namah Shivaya", text = "Om Namah Shivaya", targetCount = 1080, malaSize = 108)
        val uiState = JapaUiState(
            mantra = sampleMantra,
            currentCount = 5,
            currentMalaRepetition = 5,
            completedMalas = 0,
            malaSize = 108,
            isLoading = false
        )

        var countTapped = false

        composeTestRule.setContent {
            JapaCounterTheme {
                JapaCounterContent(
                    uiState = uiState,
                    onNavigateToAutoJapa = {},
                    onCount = { countTapped = true },
                    onUndo = {}
                )
            }
        }

        // Verify mantra name is displayed
        composeTestRule.onNodeWithText("Om Namah Shivaya").assertIsDisplayed()

        // Tap the counting area
        composeTestRule.onNodeWithText("5").performClick()

        assertTrue(countTapped)
    }
}
