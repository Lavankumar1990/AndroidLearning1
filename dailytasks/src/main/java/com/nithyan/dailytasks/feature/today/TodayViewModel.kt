package com.nithyan.dailytasks.feature.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nithyan.dailytasks.core.speech.SpeechState
import com.nithyan.dailytasks.core.speech.SpeechToTextController
import com.nithyan.dailytasks.domain.model.TaskStatus
import com.nithyan.dailytasks.domain.usecase.CalculateCompletionUseCase
import com.nithyan.dailytasks.domain.usecase.GetTasksForDateUseCase
import com.nithyan.dailytasks.domain.usecase.UpdateTaskStatusUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class TodayViewModel @Inject constructor(
    private val getTasksForDateUseCase: GetTasksForDateUseCase,
    private val updateTaskStatusUseCase: UpdateTaskStatusUseCase,
    private val calculateCompletionUseCase: CalculateCompletionUseCase,
    private val speechToTextController: SpeechToTextController
) : ViewModel() {

    private val _uiState = MutableStateFlow(TodayUiState())
    val uiState: StateFlow<TodayUiState> = _uiState.asStateFlow()

    private val _effect = Channel<TodayUiEffect>()
    val effect = _effect.receiveAsFlow()

    init {
        observeSpeechState()
        loadDate(LocalDate.now().toString())
    }

    fun handleIntent(intent: TodayUiIntent) {
        when (intent) {
            is TodayUiIntent.SelectDate -> loadDate(intent.date)
            is TodayUiIntent.UpdateTaskStatus -> updateTaskStatus(intent.occurrenceId, intent.newStatus)
            is TodayUiIntent.ToggleVoiceInput -> toggleVoiceInput()
            is TodayUiIntent.ClearVoiceText -> _uiState.update { it.copy(spokenText = "") }
            is TodayUiIntent.Refresh -> loadDate(_uiState.value.selectedDate)
        }
    }

    private fun loadDate(date: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(selectedDate = date, isLoading = true) }
            getTasksForDateUseCase.generateOccurrences(date)
            getTasksForDateUseCase(date).collect { occurrences ->
                val stats = calculateCompletionUseCase(occurrences)
                _uiState.update {
                    it.copy(
                        occurrences = occurrences,
                        stats = stats,
                        isLoading = false
                    )
                }
            }
        }
    }

    private fun updateTaskStatus(occurrenceId: String, newStatus: TaskStatus) {
        viewModelScope.launch {
            updateTaskStatusUseCase(occurrenceId, newStatus)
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
                    is SpeechState.Idle -> _uiState.update { it.copy(isListening = false) }
                    is SpeechState.Listening -> _uiState.update { it.copy(isListening = true) }
                    is SpeechState.Success -> {
                        _uiState.update { it.copy(isListening = false, spokenText = speechState.spokenText) }
                        _effect.send(TodayUiEffect.NavigateToAddTaskWithTitle(speechState.spokenText))
                    }
                    is SpeechState.Error -> {
                        _uiState.update { it.copy(isListening = false) }
                        _effect.send(TodayUiEffect.ShowSnackbar(speechState.message))
                    }
                }
            }
        }
    }
}
