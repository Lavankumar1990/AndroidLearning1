package com.nithyan.japacounter.presentation.mantra

import com.nithyan.japacounter.domain.model.Mantra
import com.nithyan.japacounter.domain.model.UserSettings
import com.nithyan.japacounter.domain.repository.SettingsRepository
import com.nithyan.japacounter.domain.usecase.AddMantraUseCase
import com.nithyan.japacounter.domain.usecase.DeleteMantraUseCase
import com.nithyan.japacounter.domain.usecase.GetAllMantrasUseCase
import com.nithyan.japacounter.domain.usecase.UpdateMantraUseCase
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
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MantraViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val getAllMantrasUseCase: GetAllMantrasUseCase = mockk()
    private val addMantraUseCase: AddMantraUseCase = mockk(relaxed = true)
    private val updateMantraUseCase: UpdateMantraUseCase = mockk(relaxed = true)
    private val deleteMantraUseCase: DeleteMantraUseCase = mockk(relaxed = true)
    private val settingsRepository: SettingsRepository = mockk(relaxed = true)

    private val sampleMantras = listOf(
        Mantra(id = 1L, name = "Hare Krishna", text = "Hare Krishna Mahamantra", targetCount = 1728, malaSize = 108),
        Mantra(id = 2L, name = "Om Namah Shivaya", text = "Om Namah Shivaya", targetCount = 1080, malaSize = 108)
    )

    private val sampleSettings = UserSettings(selectedMantraId = 1L)

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        coEvery { getAllMantrasUseCase() } returns flowOf(sampleMantras)
        coEvery { settingsRepository.userSettings } returns flowOf(sampleSettings)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(): MantraViewModel {
        return MantraViewModel(
            getAllMantrasUseCase = getAllMantrasUseCase,
            addMantraUseCase = addMantraUseCase,
            updateMantraUseCase = updateMantraUseCase,
            deleteMantraUseCase = deleteMantraUseCase,
            settingsRepository = settingsRepository
        )
    }

    @Test
    fun `uiState loads mantras and selected mantra correctly`() = runTest {
        val viewModel = createViewModel()
        val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        testScheduler.advanceUntilIdle()

        assertEquals(2, viewModel.uiState.value.mantras.size)
        assertEquals(1L, viewModel.uiState.value.selectedMantraId)

        collectJob.cancel()
    }

    @Test
    fun `selectMantra updates settings repository`() = runTest {
        val viewModel = createViewModel()
        val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        testScheduler.advanceUntilIdle()

        viewModel.selectMantra(2L)
        testScheduler.advanceUntilIdle()

        coVerify { settingsRepository.updateSelectedMantraId(2L) }

        collectJob.cancel()
    }

    @Test
    fun `toggleFavorite calls updateMantraUseCase with toggled state`() = runTest {
        val viewModel = createViewModel()
        val collectJob = launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect {}
        }
        testScheduler.advanceUntilIdle()

        viewModel.toggleFavorite(sampleMantras[0])
        testScheduler.advanceUntilIdle()

        coVerify { updateMantraUseCase(match { it.id == 1L && it.isFavorite }) }

        collectJob.cancel()
    }
}
