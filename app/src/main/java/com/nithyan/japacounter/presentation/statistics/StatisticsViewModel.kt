package com.nithyan.japacounter.presentation.statistics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nithyan.japacounter.domain.model.Mantra
import com.nithyan.japacounter.domain.usecase.GetAllMantrasUseCase
import com.nithyan.japacounter.domain.usecase.GetJapaHistoryGroupedByDateUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.util.Calendar
import javax.inject.Inject

data class MantraStat(
    val mantraId: Long,
    val mantraName: String,
    val totalRepetitions: Int,
    val totalMalas: Int,
    val sessionCount: Int
)

data class StatisticsUiState(
    val totalRepetitions: Int = 0,
    val totalMalas: Int = 0,
    val totalSessions: Int = 0,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val mantraStats: List<MantraStat> = emptyList(),
    val allMantras: List<Mantra> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class StatisticsViewModel @Inject constructor(
    getJapaHistoryGroupedByDateUseCase: GetJapaHistoryGroupedByDateUseCase,
    getAllMantrasUseCase: GetAllMantrasUseCase
) : ViewModel() {

    val uiState: StateFlow<StatisticsUiState> = combine(
        getJapaHistoryGroupedByDateUseCase(),
        getAllMantrasUseCase()
    ) { grouped, mantras ->
        var totalReps = 0
        var totalMalas = 0
        var totalSessions = 0

        val allSessions = grouped.values.flatten()
        val mantraMap = mantras.associate { it.id to it.name }
        val sessionsByMantra = allSessions.groupBy { it.mantraId }

        val mantraStatList = sessionsByMantra.map { (mantraId, sessions) ->
            val reps = sessions.sumOf { it.repetitionCount }
            val malas = sessions.sumOf { it.malaCount }
            val name = mantraMap[mantraId] ?: "Mantra #$mantraId"

            MantraStat(
                mantraId = mantraId,
                mantraName = name,
                totalRepetitions = reps,
                totalMalas = malas,
                sessionCount = sessions.size
            )
        }.sortedByDescending { it.totalRepetitions }

        grouped.values.forEach { sessions ->
            totalSessions += sessions.size
            sessions.forEach { session ->
                totalReps += session.repetitionCount
                totalMalas += session.malaCount
            }
        }

        // Calculate streak
        val sortedDates = grouped.keys.sortedDescending()
        var currentStreak = 0
        var longestStreak = 0
        var tempStreak = 0

        if (sortedDates.isNotEmpty()) {
            val calendar = Calendar.getInstance()
            calendar.set(Calendar.HOUR_OF_DAY, 0)
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)
            calendar.set(Calendar.MILLISECOND, 0)

            var expectedDate = calendar.timeInMillis
            val msInDay = 24 * 60 * 60 * 1000L

            if (!sortedDates.contains(expectedDate)) {
                expectedDate -= msInDay
            }

            for (date in sortedDates) {
                if (date == expectedDate) {
                    tempStreak++
                    expectedDate -= msInDay
                } else {
                    if (tempStreak > longestStreak) longestStreak = tempStreak
                    tempStreak = 1
                    expectedDate = date - msInDay
                }
            }
            if (tempStreak > longestStreak) longestStreak = tempStreak

            expectedDate = calendar.timeInMillis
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
        }

        StatisticsUiState(
            totalRepetitions = totalReps,
            totalMalas = totalMalas,
            totalSessions = totalSessions,
            currentStreak = currentStreak,
            longestStreak = longestStreak,
            mantraStats = mantraStatList,
            allMantras = mantras,
            isLoading = false
        )
    }
    .catch { e ->
        emit(StatisticsUiState(isLoading = false, error = e.message ?: "Unknown error occurred"))
    }
    .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = StatisticsUiState()
    )
}
