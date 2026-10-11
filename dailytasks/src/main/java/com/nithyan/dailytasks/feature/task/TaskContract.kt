package com.nithyan.dailytasks.feature.task

import com.nithyan.dailytasks.domain.model.RecurrenceType
import com.nithyan.dailytasks.domain.model.Task
import com.nithyan.dailytasks.domain.model.TaskOccurrence
import com.nithyan.dailytasks.domain.model.TaskStatus
import java.time.LocalDate

data class AddTaskUiState(
    val title: String = "",
    val description: String = "",
    val startDate: String = LocalDate.now().toString(),
    val recurrenceType: RecurrenceType = RecurrenceType.DAILY, // Default to Daily first
    val selectedDays: Set<Int> = emptySet(), // 1=Mon, 7=Sun
    val isListening: Boolean = false,
    val isSaved: Boolean = false,
    val error: String? = null
)

sealed interface AddTaskUiIntent {
    data class UpdateTitle(val title: String) : AddTaskUiIntent
    data class UpdateDescription(val description: String) : AddTaskUiIntent
    data class UpdateStartDate(val date: String) : AddTaskUiIntent
    data class UpdateRecurrence(val recurrenceType: RecurrenceType) : AddTaskUiIntent
    data class ToggleDaySelection(val dayOfWeek: Int) : AddTaskUiIntent
    data object ToggleVoiceInput : AddTaskUiIntent
    data object SaveTask : AddTaskUiIntent
}

data class TaskDetailUiState(
    val task: Task? = null,
    val occurrence: TaskOccurrence? = null,
    val selectedDays: Set<Int> = emptySet(),
    val status: TaskStatus = TaskStatus.NOT_STARTED,
    val comment: String = "",
    val isActiveForFuture: Boolean = true,
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val error: String? = null
)

sealed interface TaskDetailUiIntent {
    data class LoadTask(val taskId: String) : TaskDetailUiIntent
    data class UpdateStatus(val newStatus: TaskStatus) : TaskDetailUiIntent
    data class UpdateComment(val comment: String) : TaskDetailUiIntent
    data class ToggleFutureActive(val active: Boolean) : TaskDetailUiIntent
    data object SaveDetails : TaskDetailUiIntent
    data class DeleteTask(val taskId: String) : TaskDetailUiIntent
}
