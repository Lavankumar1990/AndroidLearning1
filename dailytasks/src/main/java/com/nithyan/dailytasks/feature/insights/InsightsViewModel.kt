package com.nithyan.dailytasks.feature.insights

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nithyan.dailytasks.domain.usecase.CalculateCompletionUseCase
import com.nithyan.dailytasks.domain.usecase.GetTasksForDateUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters
import javax.inject.Inject

@HiltViewModel
class InsightsViewModel @Inject constructor(
    private val getTasksForDateUseCase: GetTasksForDateUseCase,
    private val calculateCompletionUseCase: CalculateCompletionUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(InsightsUiState())
    val uiState: StateFlow<InsightsUiState> = _uiState.asStateFlow()

    init {
        loadPeriod(InsightsPeriod.DAILY)
    }

    fun handleIntent(intent: InsightsUiIntent) {
        when (intent) {
            is InsightsUiIntent.SelectPeriod -> loadPeriod(intent.period)
        }
    }

    private fun loadPeriod(period: InsightsPeriod) {
        viewModelScope.launch {
            _uiState.update { it.copy(selectedPeriod = period, isLoading = true) }
            val today = LocalDate.now()
            val (startDate, endDate) = when (period) {
                InsightsPeriod.DAILY -> today.toString() to today.toString()
                InsightsPeriod.WEEKLY -> {
                    val start = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                    val end = today.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY))
                    start.toString() to end.toString()
                }
                InsightsPeriod.MONTHLY -> {
                    val start = today.with(TemporalAdjusters.firstDayOfMonth())
                    val end = today.with(TemporalAdjusters.lastDayOfMonth())
                    start.toString() to end.toString()
                }
            }

            calculateCompletionUseCase.getOccurrencesForDateRange(startDate, endDate).collect { occurrences ->
                val stats = calculateCompletionUseCase(occurrences)
                _uiState.update { it.copy(stats = stats, isLoading = false) }
            }
        }
    }
}
