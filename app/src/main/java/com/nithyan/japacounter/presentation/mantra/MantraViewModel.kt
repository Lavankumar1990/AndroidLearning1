package com.nithyan.japacounter.presentation.mantra

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nithyan.japacounter.domain.model.Mantra
import com.nithyan.japacounter.domain.repository.SettingsRepository
import com.nithyan.japacounter.domain.usecase.AddMantraUseCase
import com.nithyan.japacounter.domain.usecase.DeleteMantraUseCase
import com.nithyan.japacounter.domain.usecase.GetAllMantrasUseCase
import com.nithyan.japacounter.domain.usecase.UpdateMantraUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MantraUiState(
    val mantras: List<Mantra> = emptyList(),
    val selectedMantraId: Long = -1L,
    val isLoading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class MantraViewModel @Inject constructor(
    getAllMantrasUseCase: GetAllMantrasUseCase,
    private val addMantraUseCase: AddMantraUseCase,
    private val updateMantraUseCase: UpdateMantraUseCase,
    private val deleteMantraUseCase: DeleteMantraUseCase,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    val uiState: StateFlow<MantraUiState> = combine(
        getAllMantrasUseCase(),
        settingsRepository.userSettings
    ) { mantras, settings ->
        MantraUiState(
            mantras = mantras,
            selectedMantraId = settings.selectedMantraId,
            isLoading = false
        )
    }.catch { e -> 
        emit(MantraUiState(isLoading = false, error = e.message ?: "Unknown error")) 
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MantraUiState()
    )

    private val _addEditMantraError = MutableStateFlow<String?>(null)
    val addEditMantraError = _addEditMantraError.asStateFlow()

    fun addMantra(name: String, text: String, targetCount: Int, malaSize: Int, audioFilePath: String? = null) {
        viewModelScope.launch {
            try {
                _addEditMantraError.value = null
                
                val currentSettings = settingsRepository.userSettings.first()
                
                val newMantra = Mantra(
                    name = name,
                    text = text,
                    targetCount = targetCount,
                    malaSize = malaSize,
                    audioFilePath = audioFilePath
                )
                val newId = addMantraUseCase(newMantra)
                
                // Auto-select if no mantra is selected
                if (currentSettings.selectedMantraId == -1L) {
                    selectMantra(newId)
                }
            } catch (e: Exception) {
                _addEditMantraError.value = e.message
            }
        }
    }

    fun updateMantra(mantra: Mantra, name: String, text: String, targetCount: Int, malaSize: Int, audioFilePath: String? = null) {
        viewModelScope.launch {
            try {
                _addEditMantraError.value = null
                val updatedMantra = mantra.copy(
                    name = name,
                    text = text,
                    targetCount = targetCount,
                    malaSize = malaSize,
                    audioFilePath = audioFilePath ?: mantra.audioFilePath
                )
                updateMantraUseCase(updatedMantra)
            } catch (e: Exception) {
                _addEditMantraError.value = e.message
            }
        }
    }

    fun toggleFavorite(mantra: Mantra) {
        viewModelScope.launch {
            updateMantraUseCase(mantra.copy(isFavorite = !mantra.isFavorite))
        }
    }

    fun deleteMantra(mantra: Mantra) {
        viewModelScope.launch {
            deleteMantraUseCase(mantra)
            
            val currentSettings = settingsRepository.userSettings.first()
            if (currentSettings.selectedMantraId == mantra.id) {
                val remainingMantras = uiState.value.mantras.filter { it.id != mantra.id }
                val nextMantraId = remainingMantras.firstOrNull()?.id ?: -1L
                settingsRepository.updateSelectedMantraId(nextMantraId)
            }
        }
    }
    
    fun selectMantra(id: Long) {
        viewModelScope.launch {
            settingsRepository.updateSelectedMantraId(id)
        }
    }

    fun clearError() {
        _addEditMantraError.value = null
    }
}
