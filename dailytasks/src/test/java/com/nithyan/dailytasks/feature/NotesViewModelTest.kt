package com.nithyan.dailytasks.feature

import com.nithyan.dailytasks.domain.model.Note
import com.nithyan.dailytasks.domain.usecase.DeleteNoteUseCase
import com.nithyan.dailytasks.domain.usecase.GetNotesUseCase
import com.nithyan.dailytasks.feature.notes.NotesUiIntent
import com.nithyan.dailytasks.feature.notes.NotesViewModel
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class NotesViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val getNotesUseCase: GetNotesUseCase = mockk(relaxed = true)
    private val deleteNoteUseCase: DeleteNoteUseCase = mockk(relaxed = true)

    private lateinit var viewModel: NotesViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        every { getNotesUseCase("") } returns flowOf(
            listOf(
                Note(id = "note-1", title = "Meeting Notes", content = "Discuss Phase 1")
            )
        )

        viewModel = NotesViewModel(
            getNotesUseCase = getNotesUseCase,
            deleteNoteUseCase = deleteNoteUseCase
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `search query change updates state and filters notes`() = runTest {
        every { getNotesUseCase("Phase") } returns flowOf(
            listOf(
                Note(id = "note-1", title = "Meeting Notes", content = "Discuss Phase 1")
            )
        )

        viewModel.handleIntent(NotesUiIntent.SearchQueryChanged("Phase"))
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals("Phase", viewModel.uiState.value.searchQuery)
        assertEquals(1, viewModel.uiState.value.notes.size)
    }

    @Test
    fun `delete note intent calls deleteNoteUseCase`() = runTest {
        viewModel.handleIntent(NotesUiIntent.DeleteNote("note-1"))
        testDispatcher.scheduler.advanceUntilIdle()

        coVerify { deleteNoteUseCase("note-1") }
    }
}
