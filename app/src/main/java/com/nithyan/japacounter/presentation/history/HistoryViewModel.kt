package com.nithyan.japacounter.presentation.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nithyan.japacounter.domain.model.JapaSession
import com.nithyan.japacounter.domain.model.Mantra
import com.nithyan.japacounter.domain.repository.JapaSessionRepository
import com.nithyan.japacounter.domain.usecase.GetAllMantrasUseCase
import com.nithyan.japacounter.domain.usecase.GetJapaHistoryGroupedByDateUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class JapaSessionWithMantra(
    val session: JapaSession,
    val mantraName: String
)

data class HistoryUiState(
    val groupedSessions: Map<Long, List<JapaSessionWithMantra>> = emptyMap(),
    val mantras: List<Mantra> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val getJapaHistoryGroupedByDateUseCase: GetJapaHistoryGroupedByDateUseCase,
    private val getAllMantrasUseCase: GetAllMantrasUseCase,
    private val japaSessionRepository: JapaSessionRepository
) : ViewModel() {

    val uiState: StateFlow<HistoryUiState> = combine(
        getJapaHistoryGroupedByDateUseCase(),
        getAllMantrasUseCase()
    ) { grouped, mantras ->
        val mantraMap = mantras.associate { it.id to it.name }
        
        val mappedGrouped = grouped.mapValues { (_, sessions) ->
            sessions.map { session ->
                JapaSessionWithMantra(
                    session = session,
                    mantraName = mantraMap[session.mantraId] ?: "Mantra #${session.mantraId}"
                )
            }
        }
        
        HistoryUiState(groupedSessions = mappedGrouped, mantras = mantras, isLoading = false)
    }
    .catch { e ->
        emit(HistoryUiState(isLoading = false, error = e.message ?: "Unknown error occurred"))
    }
    .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HistoryUiState()
    )

    fun addManualSession(mantraId: Long, repetitionCount: Int, dateMs: Long) {
        viewModelScope.launch {
            val mantras = getAllMantrasUseCase().first()
            val mantra = mantras.find { it.id == mantraId }
            val malaSize = mantra?.malaSize?.takeIf { it > 0 } ?: 108
            val malaCount = repetitionCount / malaSize

            japaSessionRepository.insertSession(
                JapaSession(
                    mantraId = mantraId,
                    startTime = dateMs,
                    endTime = 0L,
                    repetitionCount = repetitionCount,
                    malaCount = malaCount,
                    duration = 0L
                )
            )
        }
    }
}
