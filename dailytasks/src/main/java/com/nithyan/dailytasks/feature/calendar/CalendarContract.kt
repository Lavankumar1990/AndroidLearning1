package com.nithyan.dailytasks.feature.calendar

import com.nithyan.dailytasks.domain.model.TaskOccurrence
import java.time.LocalDate

data class CalendarUiState(
    val selectedDate: String = LocalDate.now().toString(),
    val occurrences: List<TaskOccurrence> = emptyList(),
    val isLoading: Boolean = false
)

sealed interface CalendarUiIntent {
    data class SelectDate(val date: String) : CalendarUiIntent
}
