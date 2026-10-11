package com.nithyan.dailytasks.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.nithyan.dailytasks.domain.model.Note
import com.nithyan.dailytasks.feature.notes.NoteItem
import com.nithyan.dailytasks.ui.theme.JapaCounterTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class NoteItemTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun noteItem_displaysTitleAndContent() {
        val note = Note(
            id = "note-1",
            title = "Grocery List",
            content = "Apples, Bananas, Milk, Bread",
            updatedAt = 1700000000000L
        )

        composeTestRule.setContent {
            JapaCounterTheme {
                NoteItem(
                    note = note,
                    onClick = {},
                    onDelete = {}
                )
            }
        }

        composeTestRule.onNodeWithText("Grocery List").assertIsDisplayed()
        composeTestRule.onNodeWithText("Apples, Bananas, Milk, Bread").assertIsDisplayed()
    }

    @Test
    fun noteItem_deleteButtonClick_triggersDeleteCallback() {
        var deleteClicked = false
        val note = Note(
            id = "note-2",
            title = "Project Plan",
            content = "Complete Phase 1 setup"
        )

        composeTestRule.setContent {
            JapaCounterTheme {
                NoteItem(
                    note = note,
                    onClick = {},
                    onDelete = { deleteClicked = true }
                )
            }
        }

        composeTestRule.onNodeWithContentDescription("Delete Note").performClick()

        assertTrue(deleteClicked)
    }
}
