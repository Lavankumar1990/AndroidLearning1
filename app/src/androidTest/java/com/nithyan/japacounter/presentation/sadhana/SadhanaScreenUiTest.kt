package com.nithyan.japacounter.presentation.sadhana

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.nithyan.japacounter.domain.model.SadhanaItem
import com.nithyan.japacounter.domain.model.SadhanaRecord
import com.nithyan.japacounter.domain.model.SadhanaTask
import com.nithyan.japacounter.ui.theme.JapaCounterTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class SadhanaScreenUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun sadhanaProgressCard_displaysCompletionPercentage() {
        composeTestRule.setContent {
            JapaCounterTheme {
                SadhanaDailyProgressCard(
                    completedCount = 3,
                    totalCount = 5,
                    progressPercentage = 60f
                )
            }
        }

        // Verify completion count is displayed
        composeTestRule.onNodeWithText("3 of 5 Tasks Completed").assertIsDisplayed()
        composeTestRule.onNodeWithText("60%").assertIsDisplayed()
    }

    @Test
    fun sadhanaTaskCard_displaysTaskTitleAndTogglesStatus() {
        val sampleTask = SadhanaTask(
            id = 1L,
            title = "Morning Meditation",
            category = "Meditation",
            targetValue = 1,
            unit = "Yes/No"
        )
        val sampleRecord = SadhanaRecord(
            id = 1L,
            sadhanaTaskId = 1L,
            date = "2026-03-31",
            isCompleted = true,
            achievedValue = 1
        )
        val sampleItem = SadhanaItem(
            task = sampleTask,
            record = sampleRecord
        )

        var toggled = false

        composeTestRule.setContent {
            JapaCounterTheme {
                SadhanaTaskCard(
                    item = sampleItem,
                    onToggleStatus = { toggled = true },
                    onIncrementCount = {},
                    onDecrementCount = {},
                    onOpenDetail = {},
                    onEditTask = {},
                    onDeleteTask = {}
                )
            }
        }

        // Verify title is displayed
        composeTestRule.onNodeWithText("Morning Meditation").assertIsDisplayed()
        composeTestRule.onNodeWithText("Morning Meditation").performClick()

        assertTrue(toggled)
    }
}
