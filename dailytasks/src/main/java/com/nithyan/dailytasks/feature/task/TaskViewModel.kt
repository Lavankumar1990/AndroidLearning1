package com.nithyan.dailytasks.feature.task

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nithyan.dailytasks.core.speech.SpeechState
import com.nithyan.dailytasks.core.speech.SpeechToTextController
import com.nithyan.dailytasks.domain.model.Task
import com.nithyan.dailytasks.domain.repository.TaskRepository
import com.nithyan.dailytasks.domain.usecase.CreateTaskUseCase
import com.nithyan.dailytasks.domain.usecase.DeleteTaskUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class AddTaskViewModel @Inject constructor(
    private val createTaskUseCase: CreateTaskUseCase,
    private val speechToTextController: SpeechToTextController
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddTaskUiState())
    val uiState: StateFlow<AddTaskUiState> = _uiState.asStateFlow()

    init {
        observeSpeechState()
    }

    fun handleIntent(intent: AddTaskUiIntent) {
        when (intent) {
            is AddTaskUiIntent.UpdateTitle -> _uiState.update { it.copy(title = intent.title) }
            is AddTaskUiIntent.UpdateDescription -> _uiState.update { it.copy(description = intent.description) }
            is AddTaskUiIntent.UpdateStartDate -> _uiState.update { it.copy(startDate = intent.date) }
            is AddTaskUiIntent.UpdateRecurrence -> _uiState.update { it.copy(recurrenceType = intent.recurrenceType) }
            is AddTaskUiIntent.ToggleDaySelection -> toggleDay(intent.dayOfWeek)
            is AddTaskUiIntent.ToggleVoiceInput -> toggleVoiceInput()
            is AddTaskUiIntent.SaveTask -> saveTask()
        }
    }

    private fun toggleDay(dayOfWeek: Int) {
        _uiState.update { current ->
            val updatedDays = if (current.selectedDays.contains(dayOfWeek)) {
                current.selectedDays - dayOfWeek
            } else {
                current.selectedDays + dayOfWeek
            }
            current.copy(selectedDays = updatedDays)
        }
    }

    private fun toggleVoiceInput() {
        if (_uiState.value.isListening) {
            speechToTextController.stopListening()
        } else {
            speechToTextController.startListening()
        }
    }

    private fun observeSpeechState() {
        viewModelScope.launch {
            speechToTextController.state.collect { speechState ->
                when (speechState) {
                    is SpeechState.Listening -> _uiState.update { it.copy(isListening = true) }
                    is SpeechState.Success -> {
                        _uiState.update {
                            it.copy(
                                isListening = false,
                                title = if (it.title.isBlank()) speechState.spokenText else "${it.title} ${speechState.spokenText}"
                            )
                        }
                    }
                    is SpeechState.Error -> _uiState.update { it.copy(isListening = false, error = speechState.message) }
                    else -> _uiState.update { it.copy(isListening = false) }
                }
            }
        }
    }

    private fun saveTask() {
        val state = _uiState.value
        if (state.title.isBlank()) {
            _uiState.update { it.copy(error = "Title cannot be empty") }
            return
        }

        viewModelScope.launch {
            val task = Task(
                id = UUID.randomUUID().toString(),
                title = state.title.trim(),
                description = state.description.trim(),
                recurrenceType = state.recurrenceType,
                selectedDays = state.selectedDays,
                startDate = state.startDate
            )
            createTaskUseCase(task, state.selectedDays)
            _uiState.update { it.copy(isSaved = true) }
        }
    }
}

@HiltViewModel
class TaskDetailViewModel @Inject constructor(
    private val taskRepository: TaskRepository,
    private val deleteTaskUseCase: DeleteTaskUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(TaskDetailUiState())
    val uiState: StateFlow<TaskDetailUiState> = _uiState.asStateFlow()

    fun handleIntent(intent: TaskDetailUiIntent) {
        when (intent) {
            is TaskDetailUiIntent.LoadTask -> loadTask(intent.taskId)
            is TaskDetailUiIntent.UpdateStatus -> _uiState.update { it.copy(status = intent.newStatus) }
            is TaskDetailUiIntent.UpdateComment -> _uiState.update { it.copy(comment = intent.comment) }
            is TaskDetailUiIntent.ToggleFutureActive -> _uiState.update { it.copy(isActiveForFuture = intent.active) }
            is TaskDetailUiIntent.SaveDetails -> saveDetails()
            is TaskDetailUiIntent.DeleteTask -> deleteTask(intent.taskId) {}
        }
    }

    fun loadTask(taskId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            taskRepository.getTaskById(taskId).collect { task ->
                if (task != null) {
                    _uiState.update {
                        it.copy(
                            task = task,
                            selectedDays = task.selectedDays,
                            isActiveForFuture = task.active,
                            isLoading = false
                        )
                    }
                }
            }
        }

        viewModelScope.launch {
            taskRepository.getLatestOccurrenceForTask(taskId).collect { occurrence ->
                if (occurrence != null) {
                    _uiState.update {
                        it.copy(
                            occurrence = occurrence,
                            status = occurrence.status,
                            comment = occurrence.comment
                        )
                    }
                }
            }
        }
    }

    private fun saveDetails() {
        val state = _uiState.value
        val task = state.task ?: return
        val occurrence = state.occurrence

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            // 1. Update task active status for future occurrences
            taskRepository.updateTaskActiveStatus(task.id, state.isActiveForFuture)

            // 2. Update status and comments for current occurrence if present
            if (occurrence != null) {
                taskRepository.updateOccurrenceStatusAndComment(
                    occurrenceId = occurrence.id,
                    newStatus = state.status,
                    comment = state.comment
                )
            }

            _uiState.update { it.copy(isLoading = false, isSaved = true) }
        }
    }

    fun deleteTask(taskId: String, onDeleted: () -> Unit) {
        viewModelScope.launch {
            deleteTaskUseCase(taskId)
            onDeleted()
        }
    }
}
