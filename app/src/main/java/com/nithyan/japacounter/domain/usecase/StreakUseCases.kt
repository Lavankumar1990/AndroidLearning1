package com.nithyan.japacounter.domain.usecase

import com.nithyan.japacounter.domain.repository.JapaSessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Calendar
import javax.inject.Inject

class CalculateCurrentStreakUseCase @Inject constructor(
    private val repository: JapaSessionRepository
) {
    operator fun invoke(): Flow<Int> {
        return repository.getAllSessions().map { sessions ->
            if (sessions.isEmpty()) return@map 0
            
            // Group by start of day to identify unique days with activity
            val groupedByDate = sessions.groupBy { session ->
                val calendar = Calendar.getInstance().apply {
                    timeInMillis = session.startTime
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                calendar.timeInMillis
            }
            
            val sortedDates = groupedByDate.keys.sortedDescending()
            var currentStreak = 0
            
            val calendar = Calendar.getInstance()
            calendar.set(Calendar.HOUR_OF_DAY, 0)
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)
            calendar.set(Calendar.MILLISECOND, 0)
            
            var expectedDate = calendar.timeInMillis
            val msInDay = 24 * 60 * 60 * 1000L
            
            // If they haven't counted today, check if they counted yesterday
            if (!sortedDates.contains(expectedDate)) {
                expectedDate -= msInDay
            }
            
            for (date in sortedDates) {
                if (date == expectedDate) {
                    currentStreak++
                    expectedDate -= msInDay
                } else {
                    break
                }
            }
            
            currentStreak
        }
    }
}
