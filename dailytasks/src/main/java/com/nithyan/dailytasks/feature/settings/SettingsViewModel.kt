package com.nithyan.dailytasks.feature.settings

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    fun handleIntent(intent: SettingsUiIntent) {
        when (intent) {
            is SettingsUiIntent.SelectTheme -> {
                _uiState.update { it.copy(theme = intent.theme) }
            }
            is SettingsUiIntent.UpdateNotificationPermissionStatus -> {
                _uiState.update { it.copy(isNotificationPermissionGranted = intent.isGranted) }
            }
            is SettingsUiIntent.SetShowNotificationDialog -> {
                _uiState.update { it.copy(showNotificationDialog = intent.show) }
            }
        }
    }
}
