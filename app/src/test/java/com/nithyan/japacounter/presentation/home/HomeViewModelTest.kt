package com.nithyan.japacounter.presentation.home

import com.nithyan.japacounter.domain.model.Mantra
import com.nithyan.japacounter.domain.model.UserSettings
import com.nithyan.japacounter.domain.repository.SettingsRepository
import com.nithyan.japacounter.domain.usecase.CalculateCurrentStreakUseCase
import com.nithyan.japacounter.domain.usecase.GetAllMantrasUseCase
import com.nithyan.japacounter.domain.usecase.GetMantraUseCase
import com.nithyan.japacounter.domain.usecase.GetTodayJapaStatsUseCase
import com.nithyan.japacounter.domain.usecase.TodayJapaStats
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val getTodayJapaStatsUseCase: GetTodayJapaStatsUseCase = mockk()
    private val getMantraUseCase: GetMantraUseCase = mockk()
    private val getAllMantrasUseCase: GetAllMantrasUseCase = mockk()
    private val calculateCurrentStreakUseCase: CalculateCurrentStreakUseCase = mockk()
    private val settingsRepository: SettingsRepository = mockk(relaxed = true)

    private val sampleMantras = listOf(
        Mantra(id = 1L, name = "Hare Krishna", text = "Hare Krishna Mahamantra", targetCount = 1728, malaSize = 108)
    )

    private val sampleStats = TodayJapaStats(totalRepetitions = 216, totalMalas = 2)
    private val sampleSettings = UserSettings(selectedMantraId = 1L)

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        coEvery { getTodayJapaStatsUseCase() } returns flowOf(sampleStats)
        coEvery { calculateCurrentStreakUseCase() } returns flowOf(5)
        coEvery { getAllMantrasUseCase() } returns flowOf(sampleMantras)
        coEvery { getMantraUseCase(1L) } returns flowOf(sampleMantras[0])
        coEvery { settingsRepository.userSettings } returns flowOf(sampleSettings)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(): HomeViewModel {
        return HomeViewModel(
            getTodayJapaStatsUseCase = getTodayJapaStatsUseCase,
            getMantraUseCase = getMantraUseCase,
            getAllMantrasUseCase = getAllMantrasUseCase,
            calculateCurrentStreakUseCase = calculateCurrentStreakUseCase,
            settingsRepository = settingsRepository
        )
    }

    @Test
    fun `uiState loads today stats, streak, and active mantra correctly`() = runTest {
        val viewModel = createViewModel()
        val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        testScheduler.advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(216, state.todayStats.totalRepetitions)
        assertEquals(2, state.todayStats.totalMalas)
        assertEquals(5, state.currentStreak)
        assertEquals("Hare Krishna", state.activeMantra?.name)

        collectJob.cancel()
    }

    @Test
    fun `selectMantra updates settings repository`() = runTest {
        val viewModel = createViewModel()
        val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        testScheduler.advanceUntilIdle()

        viewModel.selectMantra(1L)
        testScheduler.advanceUntilIdle()

        coVerify { settingsRepository.updateSelectedMantraId(1L) }

        collectJob.cancel()
    }
}
