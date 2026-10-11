package com.nithyan.japacounter.presentation.history

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.nithyan.japacounter.core.navigation.Screen
import com.nithyan.japacounter.domain.model.JapaSession
import com.nithyan.japacounter.domain.model.Mantra
import com.nithyan.japacounter.domain.usecase.DeleteJapaSessionUseCase
import com.nithyan.japacounter.domain.usecase.GetJapaSessionByIdUseCase
import com.nithyan.japacounter.domain.usecase.GetMantraUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SessionDetailUiState(
    val session: JapaSession? = null,
    val mantra: Mantra? = null,
    val isLoading: Boolean = true,
    val error: String? = null,
    val isDeleted: Boolean = false
)

@HiltViewModel
class JapaSessionDetailViewModel @Inject constructor(
    private val getJapaSessionByIdUseCase: GetJapaSessionByIdUseCase,
    private val getMantraUseCase: GetMantraUseCase,
    private val deleteJapaSessionUseCase: DeleteJapaSessionUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val route = savedStateHandle.toRoute<Screen.SessionDetail>()
    val sessionId: Long = route.sessionId

    private val _uiState = MutableStateFlow(SessionDetailUiState())
    val uiState: StateFlow<SessionDetailUiState> = _uiState

    init {
        loadSessionDetails()
    }

    private fun loadSessionDetails() {
        viewModelScope.launch {
            getJapaSessionByIdUseCase(sessionId).collect { session ->
                if (session == null) {
                    _uiState.update { 
                        it.copy(isLoading = false, error = "Session not found") 
                    }
                } else {
                    _uiState.update { it.copy(session = session, isLoading = false) }
                    loadMantra(session.mantraId)
                }
            }
        }
    }

    private fun loadMantra(mantraId: Long) {
        viewModelScope.launch {
            getMantraUseCase(mantraId).filterNotNull().collect { mantra ->
                _uiState.update { it.copy(mantra = mantra) }
            }
        }
    }

    fun deleteSession() {
        viewModelScope.launch {
            deleteJapaSessionUseCase(sessionId)
            _uiState.update { it.copy(isDeleted = true) }
        }
    }
}
