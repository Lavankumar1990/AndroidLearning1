package com.nithyan.japacounter.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nithyan.japacounter.domain.model.ThemeMode
import com.nithyan.japacounter.domain.model.UserSettings
import com.nithyan.japacounter.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    val userSettings: StateFlow<UserSettings> = settingsRepository.userSettings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserSettings()
        )

    fun updateHapticEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateHapticEnabled(enabled)
        }
    }

    fun updateSoundEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateSoundEnabled(enabled)
        }
    }

    fun updateMalaCompletionSoundEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.updateMalaCompletionSoundEnabled(enabled)
        }
    }

    fun updateDefaultMalaSize(size: Int) {
        viewModelScope.launch {
            settingsRepository.updateDefaultMalaSize(size)
        }
    }

    fun updateDailyGoal(goal: Int) {
        viewModelScope.launch {
            settingsRepository.updateDailyGoal(goal)
        }
    }

    fun updateThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            settingsRepository.updateThemeMode(mode)
        }
    }

    fun updateColorTheme(themeId: String) {
        viewModelScope.launch {
            settingsRepository.updateColorTheme(themeId)
        }
    }

    fun updateLanguageCode(code: String) {
        viewModelScope.launch {
            settingsRepository.updateLanguageCode(code)
        }
    }
}
