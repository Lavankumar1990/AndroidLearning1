package com.nithyan.japacounter.domain.usecase

import com.nithyan.japacounter.domain.model.SadhanaItem
import com.nithyan.japacounter.domain.model.SadhanaRecord
import com.nithyan.japacounter.domain.model.SadhanaTask
import com.nithyan.japacounter.domain.repository.SadhanaRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SadhanaUseCasesTest {

    private val repository: SadhanaRepository = mockk()

    private lateinit var getSadhanaItemsForDateUseCase: GetSadhanaItemsForDateUseCase
    private lateinit var toggleSadhanaStatusUseCase: ToggleSadhanaStatusUseCase
    private lateinit var updateSadhanaAchievedValueUseCase: UpdateSadhanaAchievedValueUseCase

    @Before
    fun setUp() {
        getSadhanaItemsForDateUseCase = GetSadhanaItemsForDateUseCase(repository)
        toggleSadhanaStatusUseCase = ToggleSadhanaStatusUseCase(repository)
        updateSadhanaAchievedValueUseCase = UpdateSadhanaAchievedValueUseCase(repository)
    }

    @Test
    fun getSadhanaItemsForDateCombinesTasksAndRecords() = runTest {
        val date = "2025-02-24"
        val task1 = SadhanaTask(id = 1L, title = "Bhagavad Gita Reading")
        val task2 = SadhanaTask(id = 2L, title = "Mangala Harathi")

        val record1 = SadhanaRecord(id = 10L, sadhanaTaskId = 1L, date = date, isCompleted = true, achievedValue = 1)

        every { repository.getActiveTasks() } returns flowOf(listOf(task1, task2))
        every { repository.getRecordsForDate(date) } returns flowOf(listOf(record1))

        val result = getSadhanaItemsForDateUseCase(date).first()

        assertEquals(2, result.size)
        assertTrue(result[0].isCompleted)
        assertEquals(10L, result[0].record?.id)
        assertFalse(result[1].isCompleted)
    }

    @Test
    fun toggleSadhanaStatusTogglesFromUncompletedToCompleted() = runTest {
        val date = "2025-02-24"
        val task = SadhanaTask(id = 1L, title = "Mangala Harathi", targetValue = 1)
        val item = SadhanaItem(task = task, record = null)

        coEvery { repository.upsertRecord(any()) } returns 1L

        toggleSadhanaStatusUseCase(item, date)

        coVerify {
            repository.upsertRecord(match { record ->
                record.sadhanaTaskId == 1L &&
                        record.date == date &&
                        record.isCompleted &&
                        record.achievedValue == 1
            })
        }
    }

    @Test
    fun updateSadhanaAchievedValueUpdatesCountAndCompletion() = runTest {
        val date = "2025-02-24"
        val task = SadhanaTask(id = 1L, title = "Gita Reading", targetValue = 5, unit = "Pages")
        val item = SadhanaItem(task = task, record = null)

        coEvery { repository.upsertRecord(any()) } returns 1L

        updateSadhanaAchievedValueUseCase(item, date, 5)

        coVerify {
            repository.upsertRecord(match { record ->
                record.sadhanaTaskId == 1L &&
                        record.date == date &&
                        record.achievedValue == 5 &&
                        record.isCompleted
            })
        }
    }
}
