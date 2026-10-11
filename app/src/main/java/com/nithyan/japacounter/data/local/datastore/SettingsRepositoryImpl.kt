package com.nithyan.japacounter.data.local.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.nithyan.japacounter.domain.model.ThemeMode
import com.nithyan.japacounter.domain.model.UserSettings
import com.nithyan.japacounter.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class SettingsRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : SettingsRepository {

    private object PreferencesKeys {
        val HAPTIC_ENABLED = booleanPreferencesKey("haptic_enabled")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val MALA_COMPLETION_SOUND_ENABLED = booleanPreferencesKey("mala_completion_sound_enabled")
        val DEFAULT_MALA_SIZE = intPreferencesKey("default_mala_size")
        val DAILY_GOAL = intPreferencesKey("daily_goal")
        val SELECTED_MANTRA_ID = longPreferencesKey("selected_mantra_id")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val COLOR_THEME = stringPreferencesKey("color_theme")
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
        val IS_ONBOARDING_COMPLETED = booleanPreferencesKey("is_onboarding_completed")
        val RUN_IN_BACKGROUND = booleanPreferencesKey("run_in_background")
        val HAS_SEEN_TAP_TUTORIAL = booleanPreferencesKey("has_seen_tap_tutorial")
    }

    override val userSettings: Flow<UserSettings> = dataStore.data.map { preferences ->
        UserSettings(
            hapticEnabled = preferences[PreferencesKeys.HAPTIC_ENABLED] ?: true,
            soundEnabled = preferences[PreferencesKeys.SOUND_ENABLED] ?: false,
            malaCompletionSoundEnabled = preferences[PreferencesKeys.MALA_COMPLETION_SOUND_ENABLED] ?: true,
            defaultMalaSize = preferences[PreferencesKeys.DEFAULT_MALA_SIZE] ?: 108,
            dailyGoal = preferences[PreferencesKeys.DAILY_GOAL] ?: 10800,
            selectedMantraId = preferences[PreferencesKeys.SELECTED_MANTRA_ID] ?: -1L,
            themeMode = ThemeMode.valueOf(
                preferences[PreferencesKeys.THEME_MODE] ?: ThemeMode.SYSTEM.name
            ),
            colorTheme = preferences[PreferencesKeys.COLOR_THEME] ?: "saffron",
            languageCode = preferences[PreferencesKeys.LANGUAGE_CODE] ?: "en",
            isOnboardingCompleted = preferences[PreferencesKeys.IS_ONBOARDING_COMPLETED] ?: false,
            runInBackground = preferences[PreferencesKeys.RUN_IN_BACKGROUND] ?: false,
            hasSeenTapTutorial = preferences[PreferencesKeys.HAS_SEEN_TAP_TUTORIAL] ?: false
        )
    }

    override suspend fun updateHapticEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.HAPTIC_ENABLED] = enabled
        }
    }

    override suspend fun updateSoundEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.SOUND_ENABLED] = enabled
        }
    }

    override suspend fun updateMalaCompletionSoundEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.MALA_COMPLETION_SOUND_ENABLED] = enabled
        }
    }

    override suspend fun updateDefaultMalaSize(size: Int) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.DEFAULT_MALA_SIZE] = size
        }
    }

    override suspend fun updateDailyGoal(goal: Int) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.DAILY_GOAL] = goal
        }
    }

    override suspend fun updateSelectedMantraId(id: Long) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.SELECTED_MANTRA_ID] = id
        }
    }

    override suspend fun updateThemeMode(mode: ThemeMode) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.THEME_MODE] = mode.name
        }
    }

    override suspend fun updateColorTheme(themeId: String) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.COLOR_THEME] = themeId
        }
    }

    override suspend fun updateLanguageCode(code: String) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.LANGUAGE_CODE] = code
        }
    }

    override suspend fun updateOnboardingCompleted(completed: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.IS_ONBOARDING_COMPLETED] = completed
        }
    }

    override suspend fun updateRunInBackground(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.RUN_IN_BACKGROUND] = enabled
        }
    }

    override suspend fun updateHasSeenTapTutorial(hasSeen: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.HAS_SEEN_TAP_TUTORIAL] = hasSeen
        }
    }
}
