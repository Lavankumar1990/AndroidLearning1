package com.nithyan.japacounter.domain.usecase

import com.nithyan.japacounter.domain.model.JapaSession
import com.nithyan.japacounter.domain.repository.JapaSessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Calendar
import javax.inject.Inject

class GetTodayJapaStatsUseCase @Inject constructor(
    private val repository: JapaSessionRepository
) {
    operator fun invoke(): Flow<TodayJapaStats> {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val startOfDay = calendar.timeInMillis
        
        calendar.add(Calendar.DAY_OF_YEAR, 1)
        val endOfDay = calendar.timeInMillis - 1

        return repository.getSessionsForDay(startOfDay, endOfDay).map { sessions ->
            val totalRepetitions = sessions.sumOf { it.repetitionCount }
            val totalMalas = sessions.sumOf { it.malaCount }
            TodayJapaStats(
                totalRepetitions = totalRepetitions,
                totalMalas = totalMalas,
                recentSessions = sessions.take(5) // Just take 5 most recent for the dashboard
            )
        }
    }
}

data class TodayJapaStats(
    val totalRepetitions: Int = 0,
    val totalMalas: Int = 0,
    val recentSessions: List<JapaSession> = emptyList()
)
