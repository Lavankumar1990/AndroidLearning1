package com.nithyan.dailytasks.data

import com.nithyan.dailytasks.data.local.dao.TaskDao
import com.nithyan.dailytasks.data.local.entity.TaskEntity
import com.nithyan.dailytasks.data.local.entity.TaskOccurrenceEntity
import com.nithyan.dailytasks.data.repository.TaskRepositoryImpl
import com.nithyan.dailytasks.domain.model.RecurrenceType
import com.nithyan.dailytasks.domain.model.Task
import com.nithyan.dailytasks.domain.model.TaskStatus
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class TaskRepositoryImplTest {

    private val taskDao: TaskDao = mockk(relaxed = true)
    private lateinit var repository: TaskRepositoryImpl

    @Before
    fun setup() {
        repository = TaskRepositoryImpl(taskDao)
    }

    @Test
    fun `createTask inserts task entity and generates occurrence for start date`() = runTest {
        val task = Task(
            id = "task-1",
            title = "Morning Meditation",
            description = "15 minutes",
            recurrenceType = RecurrenceType.DAILY,
            startDate = "2026-03-01"
        )

        coEvery { taskDao.getAllActiveTasks() } returns listOf(
            TaskEntity(
                id = "task-1",
                title = "Morning Meditation",
                description = "15 minutes",
                recurrenceType = "DAILY",
                startDate = "2026-03-01",
                createdAt = 1000L,
                updatedAt = 1000L
            )
        )

        repository.createTask(task)

        coVerify { taskDao.insertTask(any()) }
        coVerify { taskDao.insertOccurrence(any()) }
    }

    @Test
    fun `updateOccurrenceStatus calls dao update with correct status and completedAt timestamp`() = runTest {
        repository.updateOccurrenceStatus("occ-1", TaskStatus.COMPLETED)

        coVerify {
            taskDao.updateOccurrenceStatus(
                occurrenceId = "occ-1",
                status = "COMPLETED",
                completedAt = any(),
                updatedAt = any()
            )
        }
    }

    @Test
    fun `deleteTask deactivates task in dao`() = runTest {
        repository.deleteTask("task-123")

        coVerify { taskDao.deactivateTask("task-123") }
    }

    @Test
    fun `generateOccurrencesForDate skips tasks starting in the future`() = runTest {
        val futureTask = TaskEntity(
            id = "task-future",
            title = "Future Task",
            description = "",
            recurrenceType = "DAILY",
            startDate = "2026-04-01", // Future date
            createdAt = 1000L,
            updatedAt = 1000L
        )

        coEvery { taskDao.getAllActiveTasks() } returns listOf(futureTask)

        repository.generateOccurrencesForDate("2026-03-01")

        coVerify(exactly = 0) { taskDao.insertOccurrence(any()) }
    }
}
