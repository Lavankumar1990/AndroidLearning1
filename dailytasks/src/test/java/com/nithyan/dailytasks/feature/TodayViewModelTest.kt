package com.nithyan.dailytasks.feature

import com.nithyan.dailytasks.core.speech.SpeechState
import com.nithyan.dailytasks.core.speech.SpeechToTextController
import com.nithyan.dailytasks.domain.model.TaskOccurrence
import com.nithyan.dailytasks.domain.model.TaskStatus
import com.nithyan.dailytasks.domain.usecase.CalculateCompletionUseCase
import com.nithyan.dailytasks.domain.usecase.GetTasksForDateUseCase
import com.nithyan.dailytasks.domain.usecase.UpdateTaskStatusUseCase
import com.nithyan.dailytasks.feature.today.TodayUiIntent
import com.nithyan.dailytasks.feature.today.TodayViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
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
class TodayViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val getTasksForDateUseCase: GetTasksForDateUseCase = mockk(relaxed = true)
    private val updateTaskStatusUseCase: UpdateTaskStatusUseCase = mockk(relaxed = true)
    private val calculateCompletionUseCase: CalculateCompletionUseCase = mockk(relaxed = true)
    private val speechToTextController: SpeechToTextController = mockk(relaxed = true)

    private val speechStateFlow = MutableStateFlow<SpeechState>(SpeechState.Idle)

    private lateinit var viewModel: TodayViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        every { speechToTextController.state } returns speechStateFlow
        coEvery { getTasksForDateUseCase(any()) } returns flowOf(
            listOf(
                TaskOccurrence(id = "occ-1", taskId = "t1", occurrenceDate = "2026-03-01", status = TaskStatus.NOT_STARTED)
            )
        )

        viewModel = TodayViewModel(
            getTasksForDateUseCase = getTasksForDateUseCase,
            updateTaskStatusUseCase = updateTaskStatusUseCase,
            calculateCompletionUseCase = calculateCompletionUseCase,
            speechToTextController = speechToTextController
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `selecting date loads task occurrences for that date`() = runTest {
        viewModel.handleIntent(TodayUiIntent.SelectDate("2026-03-01"))
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals("2026-03-01", viewModel.uiState.value.selectedDate)
        assertEquals(1, viewModel.uiState.value.occurrences.size)
        coVerify { getTasksForDateUseCase.generateOccurrences("2026-03-01") }
    }

    @Test
    fun `updating task status invokes updateTaskStatusUseCase`() = runTest {
        viewModel.handleIntent(TodayUiIntent.UpdateTaskStatus("occ-1", TaskStatus.COMPLETED))
        testDispatcher.scheduler.advanceUntilIdle()

        coVerify { updateTaskStatusUseCase("occ-1", TaskStatus.COMPLETED) }
    }
}
