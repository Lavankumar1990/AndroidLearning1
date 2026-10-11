package com.nithyan.dailytasks.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.nithyan.dailytasks.domain.model.TaskOccurrence
import com.nithyan.dailytasks.domain.model.TaskStatus
import com.nithyan.dailytasks.feature.today.TaskOccurrenceItem
import com.nithyan.dailytasks.ui.theme.JapaCounterTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class TaskOccurrenceItemTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun taskOccurrenceItem_displaysTitleAndDescription() {
        val occurrence = TaskOccurrence(
            id = "occ-1",
            taskId = "task-1",
            occurrenceDate = "2026-03-01",
            status = TaskStatus.NOT_STARTED,
            taskTitle = "Morning Walk",
            taskDescription = "Walk 30 minutes in the park"
        )

        composeTestRule.setContent {
            JapaCounterTheme {
                TaskOccurrenceItem(
                    occurrence = occurrence,
                    onStatusChange = {},
                    onClick = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Morning Walk").assertIsDisplayed()
        composeTestRule.onNodeWithText("Walk 30 minutes in the park").assertIsDisplayed()
        composeTestRule.onNodeWithText("NOT STARTED").assertIsDisplayed()
    }

    @Test
    fun taskOccurrenceItem_statusButtonClick_triggersStatusChange() {
        var newStatusResult: TaskStatus? = null
        val occurrence = TaskOccurrence(
            id = "occ-2",
            taskId = "task-2",
            occurrenceDate = "2026-03-01",
            status = TaskStatus.NOT_STARTED,
            taskTitle = "Read Book"
        )

        composeTestRule.setContent {
            JapaCounterTheme {
                TaskOccurrenceItem(
                    occurrence = occurrence,
                    onStatusChange = { newStatusResult = it },
                    onClick = {}
                )
            }
        }

        composeTestRule.onNodeWithContentDescription("Status").performClick()

        assertEquals(TaskStatus.STARTED, newStatusResult)
    }
}
