package com.nithyan.dailytasks.feature.today

import com.nithyan.dailytasks.domain.model.TaskOccurrence
import com.nithyan.dailytasks.domain.model.TaskStatus
import com.nithyan.dailytasks.domain.usecase.CompletionStats
import java.time.LocalDate

data class TodayUiState(
    val selectedDate: String = LocalDate.now().toString(),
    val occurrences: List<TaskOccurrence> = emptyList(),
    val stats: CompletionStats = CompletionStats(0, 0, 0, 0, 0f),
    val isLoading: Boolean = false,
    val isListening: Boolean = false,
    val spokenText: String = "",
    val error: String? = null
)

sealed interface TodayUiIntent {
    data class SelectDate(val date: String) : TodayUiIntent
    data class UpdateTaskStatus(val occurrenceId: String, val newStatus: TaskStatus) : TodayUiIntent
    data object ToggleVoiceInput : TodayUiIntent
    data object ClearVoiceText : TodayUiIntent
    data object Refresh : TodayUiIntent
}

sealed interface TodayUiEffect {
    data class ShowSnackbar(val message: String) : TodayUiEffect
    data class NavigateToAddTaskWithTitle(val title: String) : TodayUiEffect
}
