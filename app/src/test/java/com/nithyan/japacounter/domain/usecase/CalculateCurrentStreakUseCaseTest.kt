package com.nithyan.japacounter.domain.usecase

import com.nithyan.japacounter.domain.model.JapaSession
import com.nithyan.japacounter.domain.repository.JapaSessionRepository
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.util.Calendar

class CalculateCurrentStreakUseCaseTest {

    private lateinit var repository: JapaSessionRepository
    private lateinit var useCase: CalculateCurrentStreakUseCase

    @Before
    fun setup() {
        repository = mockk()
        useCase = CalculateCurrentStreakUseCase(repository)
    }

    @Test
    fun `empty sessions returns 0 streak`() = runTest {
        every { repository.getAllSessions() } returns flowOf(emptyList())
        val streak = useCase().first()
        assertEquals(0, streak)
    }

    @Test
    fun `single session today returns 1 streak`() = runTest {
        val today = Calendar.getInstance().timeInMillis
        val session = createSession(today)
        every { repository.getAllSessions() } returns flowOf(listOf(session))

        val streak = useCase().first()
        assertEquals(1, streak)
    }

    @Test
    fun `sessions for today and yesterday returns 2 streak`() = runTest {
        val msInDay = 24 * 60 * 60 * 1000L
        val today = Calendar.getInstance().timeInMillis
        val yesterday = today - msInDay

        val sessions = listOf(
            createSession(today),
            createSession(yesterday)
        )
        every { repository.getAllSessions() } returns flowOf(sessions)

        val streak = useCase().first()
        assertEquals(2, streak)
    }

    @Test
    fun `missed day breaks streak`() = runTest {
        val msInDay = 24 * 60 * 60 * 1000L
        val today = Calendar.getInstance().timeInMillis
        val twoDaysAgo = today - (2 * msInDay)
        val threeDaysAgo = today - (3 * msInDay)

        // Today is active, but yesterday was missed.
        val sessions = listOf(
            createSession(today),
            createSession(twoDaysAgo),
            createSession(threeDaysAgo)
        )
        every { repository.getAllSessions() } returns flowOf(sessions)

        // Should just be 1 (today)
        val streak = useCase().first()
        assertEquals(1, streak)
    }

    private fun createSession(startTime: Long): JapaSession {
        return JapaSession(
            id = 1,
            mantraId = 1,
            startTime = startTime,
            endTime = startTime + 1000,
            repetitionCount = 108,
            malaCount = 1,
            duration = 1000
        )
    }
}
