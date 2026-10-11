package com.nithyan.japacounter.domain.repository

import com.nithyan.japacounter.domain.model.ThemeMode
import com.nithyan.japacounter.domain.model.UserSettings
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val userSettings: Flow<UserSettings>

    suspend fun updateHapticEnabled(enabled: Boolean)
    suspend fun updateSoundEnabled(enabled: Boolean)
    suspend fun updateMalaCompletionSoundEnabled(enabled: Boolean)
    suspend fun updateDefaultMalaSize(size: Int)
    suspend fun updateDailyGoal(goal: Int)
    suspend fun updateSelectedMantraId(id: Long)
    suspend fun updateThemeMode(mode: ThemeMode)
    suspend fun updateColorTheme(themeId: String)
    suspend fun updateLanguageCode(code: String)
    suspend fun updateOnboardingCompleted(completed: Boolean)
    suspend fun updateRunInBackground(enabled: Boolean)
    suspend fun updateHasSeenTapTutorial(hasSeen: Boolean)
}
