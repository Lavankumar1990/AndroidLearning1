package com.nithyan.japacounter.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nithyan.japacounter.domain.model.Mantra
import com.nithyan.japacounter.domain.model.UserSettings
import com.nithyan.japacounter.domain.repository.SettingsRepository
import com.nithyan.japacounter.domain.usecase.CalculateCurrentStreakUseCase
import com.nithyan.japacounter.domain.usecase.GetAllMantrasUseCase
import com.nithyan.japacounter.domain.usecase.GetMantraUseCase
import com.nithyan.japacounter.domain.usecase.GetTodayJapaStatsUseCase
import com.nithyan.japacounter.domain.usecase.TodayJapaStats
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val activeMantra: Mantra? = null,
    val allMantras: List<Mantra> = emptyList(),
    val todayStats: TodayJapaStats = TodayJapaStats(),
    val settings: UserSettings = UserSettings(),
    val currentStreak: Int = 0,
    val isLoading: Boolean = true,
    val error: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel @Inject constructor(
    getTodayJapaStatsUseCase: GetTodayJapaStatsUseCase,
    getMantraUseCase: GetMantraUseCase,
    getAllMantrasUseCase: GetAllMantrasUseCase,
    calculateCurrentStreakUseCase: CalculateCurrentStreakUseCase,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        getTodayJapaStatsUseCase(),
        calculateCurrentStreakUseCase(),
        getAllMantrasUseCase(),
        settingsRepository.userSettings.flatMapLatest { settings ->
            if (settings.selectedMantraId != -1L) {
                combine(getMantraUseCase(settings.selectedMantraId), flowOf(settings)) { mantra, s ->
                    Pair(mantra, s)
                }
            } else {
                flowOf(Pair(null, settings))
            }
        }
    ) { stats, streak, allMantras, mantraAndSettings ->
        HomeUiState(
            todayStats = stats,
            currentStreak = streak,
            allMantras = allMantras,
            activeMantra = mantraAndSettings.first ?: allMantras.firstOrNull { it.id == mantraAndSettings.second.selectedMantraId },
            settings = mantraAndSettings.second,
            isLoading = false
        )
    }
    .catch { e ->
        emit(HomeUiState(isLoading = false, error = e.message ?: "Unknown error"))
    }
    .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState()
    )

    fun selectMantra(id: Long) {
        viewModelScope.launch {
            settingsRepository.updateSelectedMantraId(id)
        }
    }
}
