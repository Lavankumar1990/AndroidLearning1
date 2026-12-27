package com.nithyan.japacounter.presentation.sadhana

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nithyan.japacounter.domain.model.DEFAULT_SADHANA_SUGGESTIONS
import com.nithyan.japacounter.domain.model.SadhanaItem
import com.nithyan.japacounter.domain.model.SadhanaTask
import com.nithyan.japacounter.domain.usecase.AddSadhanaTaskUseCase
import com.nithyan.japacounter.domain.usecase.DeleteSadhanaTaskUseCase
import com.nithyan.japacounter.domain.usecase.GetSadhanaItemsForDateUseCase
import com.nithyan.japacounter.domain.usecase.SeedDefaultSadhanaTasksUseCase
import com.nithyan.japacounter.domain.usecase.ToggleSadhanaStatusUseCase
import com.nithyan.japacounter.domain.usecase.UpdateSadhanaAchievedValueUseCase
import com.nithyan.japacounter.domain.usecase.UpdateSadhanaTaskUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject

data class SadhanaUiState(
    val selectedDate: String = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE),
    val items: List<SadhanaItem> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
) {
    val completedCount: Int
        get() = items.count { it.isCompleted }

    val totalCount: Int
        get() = items.size

    val progressPercentage: Float
        get() = if (totalCount > 0) completedCount.toFloat() / totalCount.toFloat() else 0f

    val isToday: Boolean
        get() = selectedDate == LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class SadhanaViewModel @Inject constructor(
    private val getSadhanaItemsForDateUseCase: GetSadhanaItemsForDateUseCase,
    private val toggleSadhanaStatusUseCase: ToggleSadhanaStatusUseCase,
    private val updateSadhanaAchievedValueUseCase: UpdateSadhanaAchievedValueUseCase,
    private val addSadhanaTaskUseCase: AddSadhanaTaskUseCase,
    private val updateSadhanaTaskUseCase: UpdateSadhanaTaskUseCase,
    private val deleteSadhanaTaskUseCase: DeleteSadhanaTaskUseCase,
    private val seedDefaultSadhanaTasksUseCase: SeedDefaultSadhanaTasksUseCase
) : ViewModel() {

    private val _selectedDate = MutableStateFlow(LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE))
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    private val _hasSeeded = MutableStateFlow(false)

    val uiState: StateFlow<SadhanaUiState> = _selectedDate
        .flatMapLatest { date ->
            getSadhanaItemsForDateUseCase(date)
                .map { items ->
                    if (items.isEmpty() && !_hasSeeded.value) {
                        _hasSeeded.value = true
                        seedDefaultsAndReload()
                    }
                    SadhanaUiState(
                        selectedDate = date,
                        items = items,
                        isLoading = false,
                        error = null
                    )
                }
        }
        .catch { e ->
            emit(SadhanaUiState(selectedDate = _selectedDate.value, isLoading = false, error = e.localizedMessage ?: "Unknown error"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = SadhanaUiState(selectedDate = _selectedDate.value)
        )

    private fun seedDefaultsAndReload() {
        viewModelScope.launch {
            try {
                seedDefaultSadhanaTasksUseCase()
            } catch (e: Exception) {
                // Ignore if already seeded or error
            }
        }
    }

    fun selectDate(date: String) {
        _selectedDate.value = date
    }

    fun goToPreviousDay() {
        try {
            val current = LocalDate.parse(_selectedDate.value, DateTimeFormatter.ISO_LOCAL_DATE)
            _selectedDate.value = current.minusDays(1).format(DateTimeFormatter.ISO_LOCAL_DATE)
        } catch (e: Exception) {
            _selectedDate.value = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
        }
    }

    fun goToNextDay() {
        try {
            val current = LocalDate.parse(_selectedDate.value, DateTimeFormatter.ISO_LOCAL_DATE)
            _selectedDate.value = current.plusDays(1).format(DateTimeFormatter.ISO_LOCAL_DATE)
        } catch (e: Exception) {
            _selectedDate.value = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
        }
    }

    fun goToToday() {
        _selectedDate.value = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
    }

    fun toggleStatus(sadhanaItem: SadhanaItem) {
        viewModelScope.launch {
            toggleSadhanaStatusUseCase(sadhanaItem, _selectedDate.value)
        }
    }

    fun updateAchievedValue(sadhanaItem: SadhanaItem, newValue: Int) {
        viewModelScope.launch {
            updateSadhanaAchievedValueUseCase(sadhanaItem, _selectedDate.value, newValue)
        }
    }

    fun addSadhanaTask(
        title: String,
        description: String,
        targetValue: Int,
        unit: String,
        category: String
    ) {
        viewModelScope.launch {
            val newTask = SadhanaTask(
                title = title.trim(),
                description = description.trim(),
                targetValue = targetValue.coerceAtLeast(1),
                unit = unit.ifBlank { "Yes/No" },
                category = category.ifBlank { "General" }
            )
            addSadhanaTaskUseCase(newTask)
        }
    }

    fun updateSadhanaTask(task: SadhanaTask) {
        viewModelScope.launch {
            updateSadhanaTaskUseCase(task)
        }
    }

    fun deleteSadhanaTask(task: SadhanaTask) {
        viewModelScope.launch {
            deleteSadhanaTaskUseCase(task)
        }
    }

    fun formatDateForDisplay(dateString: String): String {
        return try {
            val parsedDate = LocalDate.parse(dateString, DateTimeFormatter.ISO_LOCAL_DATE)
            val today = LocalDate.now()
            when {
                parsedDate.isEqual(today) -> "Today, ${parsedDate.format(DateTimeFormatter.ofPattern("MMM d", Locale.getDefault()))}"
                parsedDate.isEqual(today.minusDays(1)) -> "Yesterday, ${parsedDate.format(DateTimeFormatter.ofPattern("MMM d", Locale.getDefault()))}"
                parsedDate.isEqual(today.plusDays(1)) -> "Tomorrow, ${parsedDate.format(DateTimeFormatter.ofPattern("MMM d", Locale.getDefault()))}"
                else -> parsedDate.format(DateTimeFormatter.ofPattern("EEE, MMM d, yyyy", Locale.getDefault()))
            }
        } catch (e: Exception) {
            dateString
        }
    }
}
