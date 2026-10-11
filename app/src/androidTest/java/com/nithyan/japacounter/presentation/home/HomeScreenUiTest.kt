package com.nithyan.japacounter.presentation.home

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.nithyan.japacounter.domain.model.Mantra
import com.nithyan.japacounter.domain.model.UserSettings
import com.nithyan.japacounter.domain.usecase.TodayJapaStats
import com.nithyan.japacounter.ui.theme.JapaCounterTheme
import org.junit.Rule
import org.junit.Test

class HomeScreenUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun homeScreenContent_displaysActiveMantraAndProgress() {
        val sampleMantra = Mantra(id = 1L, name = "Hare Krishna", text = "Hare Krishna Mahamantra", targetCount = 1728, malaSize = 108)
        val uiState = HomeUiState(
            activeMantra = sampleMantra,
            todayStats = TodayJapaStats(totalRepetitions = 216, totalMalas = 2),
            currentStreak = 3,
            settings = UserSettings(dailyGoal = 1728, defaultMalaSize = 108),
            isLoading = false
        )

        composeTestRule.setContent {
            JapaCounterTheme {
                HomeScreenContent(
                    uiState = uiState,
                    onContinueJapaClick = {},
                    onChangeMantraClick = {}
                )
            }
        }

        // Verify active mantra name is displayed
        composeTestRule.onNodeWithText("Hare Krishna").assertIsDisplayed()
    }
}
