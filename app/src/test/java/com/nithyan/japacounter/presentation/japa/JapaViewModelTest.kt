package com.nithyan.japacounter.presentation.japa

import androidx.lifecycle.SavedStateHandle
import com.nithyan.japacounter.domain.model.Mantra
import com.nithyan.japacounter.domain.model.UserSettings
import com.nithyan.japacounter.domain.repository.SettingsRepository
import com.nithyan.japacounter.domain.usecase.CompleteJapaSessionUseCase
import com.nithyan.japacounter.domain.usecase.GetMantraUseCase
import com.nithyan.japacounter.domain.usecase.StartJapaSessionUseCase
import io.mockk.coEvery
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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class JapaViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val getMantraUseCase: GetMantraUseCase = mockk()
    private val startJapaSessionUseCase: StartJapaSessionUseCase = mockk()
    private val completeJapaSessionUseCase: CompleteJapaSessionUseCase = mockk(relaxed = true)
    private val settingsRepository: SettingsRepository = mockk(relaxed = true)

    private val sampleMantra = Mantra(
        id = 1L,
        name = "Hare Krishna",
        text = "Hare Krishna Hare Krishna",
        targetCount = 1728,
        malaSize = 108
    )

    private val sampleSettings = UserSettings(
        selectedMantraId = 1L,
        defaultMalaSize = 108,
        hapticEnabled = true,
        soundEnabled = false,
        malaCompletionSoundEnabled = true
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        coEvery { getMantraUseCase(1L) } returns flowOf(sampleMantra)
        coEvery { settingsRepository.userSettings } returns flowOf(sampleSettings)
        coEvery { startJapaSessionUseCase(1L) } returns 100L
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(): JapaViewModel {
        val savedStateHandle = SavedStateHandle(mapOf("mantraId" to 1L))
        return JapaViewModel(
            getMantraUseCase = getMantraUseCase,
            startJapaSessionUseCase = startJapaSessionUseCase,
            completeJapaSessionUseCase = completeJapaSessionUseCase,
            settingsRepository = settingsRepository,
            savedStateHandle = savedStateHandle
        )
    }

    @Test
    fun `incrementCount increases current count and returns false when mala is incomplete`() = runTest {
        val viewModel = createViewModel()
        testDispatcher.scheduler.advanceUntilIdle()

        val malaCompleted = viewModel.incrementCount()

        assertFalse(malaCompleted)
        assertEquals(1, viewModel.uiState.value.currentCount)
        assertEquals(1, viewModel.uiState.value.currentMalaRepetition)
        assertEquals(0, viewModel.uiState.value.completedMalas)
    }

    @Test
    fun `incrementCount completes mala and returns true when count reaches malaSize`() = runTest {
        val viewModel = createViewModel()
        testDispatcher.scheduler.advanceUntilIdle()

        // Increment 107 times
        repeat(107) {
            viewModel.incrementCount()
        }
        assertEquals(107, viewModel.uiState.value.currentCount)
        assertEquals(107, viewModel.uiState.value.currentMalaRepetition)

        // 108th count completes 1 Mala
        val malaCompleted = viewModel.incrementCount()

        assertTrue(malaCompleted)
        assertEquals(108, viewModel.uiState.value.currentCount)
        assertEquals(0, viewModel.uiState.value.currentMalaRepetition)
        assertEquals(1, viewModel.uiState.value.completedMalas)
    }

    @Test
    fun `undoCount decreases count correctly`() = runTest {
        val viewModel = createViewModel()
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.incrementCount()
        viewModel.incrementCount()
        assertEquals(2, viewModel.uiState.value.currentCount)

        viewModel.undoCount()
        assertEquals(1, viewModel.uiState.value.currentCount)
        assertEquals(1, viewModel.uiState.value.currentMalaRepetition)
    }

    @Test
    fun `toggleJapaMode switches between manual and auto mode`() = runTest {
        val viewModel = createViewModel()
        testDispatcher.scheduler.advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isAutoJapaMode)

        viewModel.toggleJapaMode()
        assertTrue(viewModel.uiState.value.isAutoJapaMode)

        viewModel.toggleJapaMode()
        assertFalse(viewModel.uiState.value.isAutoJapaMode)
    }

    @Test
    fun `resetSession resets count and active session state`() = runTest {
        val viewModel = createViewModel()
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.incrementCount()
        viewModel.incrementCount()
        assertTrue(viewModel.uiState.value.isSessionActive)

        viewModel.resetSession()

        assertEquals(0, viewModel.uiState.value.currentCount)
        assertEquals(0, viewModel.uiState.value.currentMalaRepetition)
        assertEquals(0, viewModel.uiState.value.completedMalas)
        assertFalse(viewModel.uiState.value.isSessionActive)
    }
}
