package com.nithyan.dailytasks.feature.settings

enum class AppTheme {
    SYSTEM,
    LIGHT,
    DARK
}

data class SettingsUiState(
    val theme: AppTheme = AppTheme.SYSTEM,
    val isSpeechAvailable: Boolean = true,
    val isNotificationPermissionGranted: Boolean = false,
    val showNotificationDialog: Boolean = false,
    val isFirebaseSyncEnabled: Boolean = false
)

sealed interface SettingsUiIntent {
    data class SelectTheme(val theme: AppTheme) : SettingsUiIntent
    data class UpdateNotificationPermissionStatus(val isGranted: Boolean) : SettingsUiIntent
    data class SetShowNotificationDialog(val show: Boolean) : SettingsUiIntent
}
