package com.nithyan.dailytasks.feature.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nithyan.dailytasks.domain.usecase.GetTasksForDateUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class CalendarViewModel @Inject constructor(
    private val getTasksForDateUseCase: GetTasksForDateUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalendarUiState())
    val uiState: StateFlow<CalendarUiState> = _uiState.asStateFlow()

    init {
        selectDate(LocalDate.now().toString())
    }

    fun handleIntent(intent: CalendarUiIntent) {
        when (intent) {
            is CalendarUiIntent.SelectDate -> selectDate(intent.date)
        }
    }

    private fun selectDate(date: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(selectedDate = date, isLoading = true) }
            getTasksForDateUseCase.generateOccurrences(date)
            getTasksForDateUseCase(date).collect { occurrences ->
                _uiState.update { it.copy(occurrences = occurrences, isLoading = false) }
            }
        }
    }
}
