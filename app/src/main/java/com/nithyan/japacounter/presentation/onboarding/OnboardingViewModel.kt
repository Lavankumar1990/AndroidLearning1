package com.nithyan.japacounter.presentation.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nithyan.japacounter.domain.model.AppLanguage
import com.nithyan.japacounter.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _selectedLanguage = MutableStateFlow(AppLanguage.ENGLISH)
    val selectedLanguage: StateFlow<AppLanguage> = _selectedLanguage.asStateFlow()

    fun selectLanguage(language: AppLanguage) {
        _selectedLanguage.value = language
    }

    fun completeOnboarding(onSuccess: () -> Unit) {
        viewModelScope.launch {
            val language = _selectedLanguage.value
            settingsRepository.updateLanguageCode(language.code)
            settingsRepository.updateOnboardingCompleted(true)
            onSuccess()
        }
    }
}
