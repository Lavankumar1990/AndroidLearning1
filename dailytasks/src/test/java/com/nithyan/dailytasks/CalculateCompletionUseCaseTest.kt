package com.nithyan.dailytasks

import com.nithyan.dailytasks.domain.model.TaskOccurrence
import com.nithyan.dailytasks.domain.model.TaskStatus
import com.nithyan.dailytasks.domain.repository.TaskRepository
import com.nithyan.dailytasks.domain.usecase.CalculateCompletionUseCase
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Test

class CalculateCompletionUseCaseTest {

    private val taskRepository: TaskRepository = mockk()
    private val useCase = CalculateCompletionUseCase(taskRepository)

    @Test
    fun `calculate completion stats for empty list returns zero percentage`() {
        val result = useCase(emptyList())

        assertEquals(0, result.totalScheduled)
        assertEquals(0, result.completedCount)
        assertEquals(0f, result.percentage, 0.01f)
    }

    @Test
    fun `calculate completion stats correctly computes completed percentage`() {
        val occurrences = listOf(
            TaskOccurrence(id = "1", taskId = "t1", occurrenceDate = "2026-03-01", status = TaskStatus.COMPLETED),
            TaskOccurrence(id = "2", taskId = "t2", occurrenceDate = "2026-03-01", status = TaskStatus.STARTED),
            TaskOccurrence(id = "3", taskId = "t3", occurrenceDate = "2026-03-01", status = TaskStatus.NOT_STARTED),
            TaskOccurrence(id = "4", taskId = "t4", occurrenceDate = "2026-03-01", status = TaskStatus.COMPLETED)
        )

        val result = useCase(occurrences)

        assertEquals(4, result.totalScheduled)
        assertEquals(2, result.completedCount)
        assertEquals(1, result.startedCount)
        assertEquals(1, result.notStartedCount)
        assertEquals(50.0f, result.percentage, 0.01f)
    }
}
