package com.nithyan.japacounter.presentation.japa

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.nithyan.japacounter.core.navigation.Screen
import com.nithyan.japacounter.domain.model.Mantra
import com.nithyan.japacounter.domain.model.UserSettings
import com.nithyan.japacounter.domain.repository.SettingsRepository
import com.nithyan.japacounter.domain.usecase.CompleteJapaSessionUseCase
import com.nithyan.japacounter.domain.usecase.GetMantraUseCase
import com.nithyan.japacounter.domain.usecase.StartJapaSessionUseCase
import com.nithyan.japacounter.service.AutoJapaService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class JapaUiState(
    val mantra: Mantra? = null,
    val currentCount: Int = 0,
    val currentMalaRepetition: Int = 0,
    val completedMalas: Int = 0,
    val malaSize: Int = 108,
    val isLoading: Boolean = true,
    val error: String? = null,
    val isSessionActive: Boolean = false,
    val isSessionComplete: Boolean = false,
    val sessionStartTimeMs: Long = 0L,
    val sessionDurationMs: Long = 0L,
    val showMalaCongratsDialog: Boolean = false,
    val isAutoJapaMode: Boolean = false,
    val isAutoCounting: Boolean = false,
    val isVoiceEnabled: Boolean = false,
    val bufferTimeMs: Long = 1000L,
    val runInBackground: Boolean = false,
    val hasSeenTapTutorial: Boolean = false,
    val hapticEnabled: Boolean = true,
    val soundEnabled: Boolean = false,
    val malaCompletionSoundEnabled: Boolean = true
)

@HiltViewModel
class JapaViewModel @Inject constructor(
    private val getMantraUseCase: GetMantraUseCase,
    private val startJapaSessionUseCase: StartJapaSessionUseCase,
    private val completeJapaSessionUseCase: CompleteJapaSessionUseCase,
    private val settingsRepository: SettingsRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val route = savedStateHandle.toRoute<Screen.Japa>()
    private val mantraId: Long? = route.mantraId

    private val _uiState = MutableStateFlow(JapaUiState())
    val uiState: StateFlow<JapaUiState> = _uiState

    private var sessionId: Long = -1L
    private var sessionStartTime: Long = -1L

    init {
        loadData()
        observeAutoJapaService()
    }

    private fun loadData() {
        viewModelScope.launch {
            if (mantraId == null || mantraId == -1L) {
                val settings = settingsRepository.userSettings.first()
                if (settings.selectedMantraId != -1L) {
                    observeMantra(settings.selectedMantraId, settings)
                } else {
                    _uiState.update { 
                        it.copy(
                            isLoading = false, 
                            error = "No Mantra Selected. Please select a mantra first.",
                            malaSize = settings.defaultMalaSize,
                            runInBackground = settings.runInBackground,
                            hasSeenTapTutorial = settings.hasSeenTapTutorial,
                            hapticEnabled = settings.hapticEnabled,
                            soundEnabled = settings.soundEnabled,
                            malaCompletionSoundEnabled = settings.malaCompletionSoundEnabled
                        ) 
                    }
                }
            } else {
                val settings = settingsRepository.userSettings.first()
                observeMantra(mantraId, settings)
            }
        }
    }

    private fun observeAutoJapaService() {
        viewModelScope.launch {
            AutoJapaService.serviceState.collect { serviceState ->
                if (serviceState.isRunning) {
                    _uiState.update { currentState ->
                        currentState.copy(
                            mantra = serviceState.mantra ?: currentState.mantra,
                            currentCount = serviceState.currentCount,
                            currentMalaRepetition = serviceState.currentMalaRepetition,
                            completedMalas = serviceState.completedMalas,
                            malaSize = serviceState.malaSize,
                            isAutoCounting = !serviceState.isPaused,
                            isVoiceEnabled = serviceState.isVoiceEnabled,
                            bufferTimeMs = serviceState.bufferTimeMs,
                            isSessionActive = true,
                            isAutoJapaMode = true
                        )
                    }
                } else if (_uiState.value.isAutoJapaMode && _uiState.value.runInBackground) {
                    _uiState.update { it.copy(isAutoCounting = false) }
                }
            }
        }
    }

    private suspend fun observeMantra(id: Long, settings: UserSettings) {
        getMantraUseCase(id).filterNotNull().collect { mantra ->
            _uiState.update {
                it.copy(
                    mantra = mantra,
                    malaSize = mantra.malaSize.takeIf { size -> size > 0 } ?: settings.defaultMalaSize,
                    isLoading = false,
                    runInBackground = settings.runInBackground,
                    hasSeenTapTutorial = settings.hasSeenTapTutorial,
                    hapticEnabled = settings.hapticEnabled,
                    soundEnabled = settings.soundEnabled,
                    malaCompletionSoundEnabled = settings.malaCompletionSoundEnabled
                )
            }
        }
    }

    fun dismissTapTutorial() {
        _uiState.update { it.copy(hasSeenTapTutorial = true) }
        viewModelScope.launch {
            settingsRepository.updateHasSeenTapTutorial(true)
        }
    }

    fun startSession() {
        val mantra = _uiState.value.mantra ?: return
        
        sessionStartTime = System.currentTimeMillis()
        _uiState.update {
            it.copy(
                isSessionActive = true,
                sessionStartTimeMs = sessionStartTime,
                isSessionComplete = false,
                showMalaCongratsDialog = false
            )
        }

        viewModelScope.launch {
            sessionId = startJapaSessionUseCase(mantra.id)
            autoPersistSession()
        }
    }

    fun incrementCount(): Boolean {
        if (!_uiState.value.isSessionActive) {
            startSession()
        }

        var malaCompleted = false
        _uiState.update { currentState ->
            val newTotalCount = currentState.currentCount + 1
            var newMalaRepetition = currentState.currentMalaRepetition + 1
            var newCompletedMalas = currentState.completedMalas

            if (newMalaRepetition >= currentState.malaSize) {
                newMalaRepetition = 0
                newCompletedMalas += 1
                malaCompleted = true
            }

            currentState.copy(
                currentCount = newTotalCount,
                currentMalaRepetition = newMalaRepetition,
                completedMalas = newCompletedMalas,
                showMalaCongratsDialog = malaCompleted || currentState.showMalaCongratsDialog
            )
        }

        autoPersistSession()
        return malaCompleted
    }

    fun undoCount() {
        if (!_uiState.value.isSessionActive || _uiState.value.currentCount == 0) return

        _uiState.update { currentState ->
            val newTotalCount = currentState.currentCount - 1
            var newMalaRepetition = currentState.currentMalaRepetition - 1
            var newCompletedMalas = currentState.completedMalas

            if (newMalaRepetition < 0) {
                if (newCompletedMalas > 0) {
                    newCompletedMalas -= 1
                    newMalaRepetition = currentState.malaSize - 1
                } else {
                    newMalaRepetition = 0
                }
            }

            currentState.copy(
                currentCount = newTotalCount,
                currentMalaRepetition = newMalaRepetition,
                completedMalas = newCompletedMalas
            )
        }

        autoPersistSession()
    }

    fun setInitialAutoJapaMode(isAuto: Boolean) {
        _uiState.update { it.copy(isAutoJapaMode = isAuto) }
    }

    fun toggleJapaMode(context: Context? = null) {
        _uiState.update { currentState ->
            val newAutoMode = !currentState.isAutoJapaMode
            if (!newAutoMode && context != null) {
                AutoJapaService.stopService(context)
            }
            currentState.copy(
                isAutoJapaMode = newAutoMode,
                isAutoCounting = if (!newAutoMode) false else currentState.isAutoCounting
            )
        }
    }

    fun enableAndStartBackgroundJapa(context: Context) {
        _uiState.update { it.copy(runInBackground = true, isAutoCounting = true, isSessionActive = true) }
        viewModelScope.launch {
            settingsRepository.updateRunInBackground(true)
        }

        val mantra = _uiState.value.mantra ?: return
        AutoJapaService.startService(
            context = context,
            mantraId = mantra.id,
            bufferMs = _uiState.value.bufferTimeMs,
            isVoice = _uiState.value.isVoiceEnabled
        )
    }

    fun stopBackgroundJapa(context: Context) {
        _uiState.update { it.copy(runInBackground = false) }
        viewModelScope.launch {
            settingsRepository.updateRunInBackground(false)
        }
        AutoJapaService.stopService(context)
    }

    fun toggleRunInBackground(context: Context) {
        val newRunInBackground = !_uiState.value.runInBackground
        _uiState.update { it.copy(runInBackground = newRunInBackground) }

        viewModelScope.launch {
            settingsRepository.updateRunInBackground(newRunInBackground)
        }

        val state = _uiState.value
        val mantra = state.mantra
        if (state.isAutoCounting && mantra != null) {
            if (newRunInBackground) {
                AutoJapaService.startService(
                    context = context,
                    mantraId = mantra.id,
                    bufferMs = state.bufferTimeMs,
                    isVoice = state.isVoiceEnabled
                )
            } else {
                AutoJapaService.stopService(context)
            }
        }
    }

    fun toggleAutoCounting(context: Context) {
        val state = _uiState.value
        val mantra = state.mantra ?: return
        val newCounting = !state.isAutoCounting
        _uiState.update { it.copy(isAutoCounting = newCounting) }

        if (state.runInBackground) {
            val serviceState = AutoJapaService.serviceState.value
            if (!serviceState.isRunning) {
                if (newCounting) {
                    AutoJapaService.startService(
                        context = context,
                        mantraId = mantra.id,
                        bufferMs = state.bufferTimeMs,
                        isVoice = state.isVoiceEnabled
                    )
                }
            } else {
                if (newCounting) {
                    AutoJapaService.playService(context)
                } else {
                    AutoJapaService.pauseService(context)
                }
            }
        } else {
            if (AutoJapaService.serviceState.value.isRunning) {
                AutoJapaService.stopService(context)
            }
        }
    }

    fun toggleVoiceEnabled(context: Context? = null) {
        val newVoice = !_uiState.value.isVoiceEnabled
        _uiState.update { it.copy(isVoiceEnabled = newVoice) }
        if (context != null && AutoJapaService.serviceState.value.isRunning) {
            AutoJapaService.updateSettings(context, _uiState.value.bufferTimeMs, newVoice)
        }
    }

    fun updateBufferTimeMs(bufferMs: Long, context: Context? = null) {
        _uiState.update { it.copy(bufferTimeMs = bufferMs) }
        if (context != null && AutoJapaService.serviceState.value.isRunning) {
            AutoJapaService.updateSettings(context, bufferMs, _uiState.value.isVoiceEnabled)
        }
    }

    fun dismissMalaCongratsDialog() {
        _uiState.update { it.copy(showMalaCongratsDialog = false) }
    }

    private fun autoPersistSession() {
        val state = _uiState.value
        val mantra = state.mantra ?: return
        if (state.currentCount <= 0 || sessionId == -1L) return

        viewModelScope.launch {
            completeJapaSessionUseCase(
                sessionId = sessionId,
                mantraId = mantra.id,
                startTime = sessionStartTime,
                repetitionCount = state.currentCount,
                malaCount = state.completedMalas
            )
        }
    }

    fun resetSession(context: Context? = null) {
        if (context != null) {
            AutoJapaService.stopService(context)
        }
        _uiState.update {
            it.copy(
                currentCount = 0,
                currentMalaRepetition = 0,
                completedMalas = 0,
                isSessionActive = false,
                isSessionComplete = false,
                showMalaCongratsDialog = false,
                isAutoCounting = false
            )
        }
        sessionId = -1L
        sessionStartTime = -1L
    }

    fun completeSession(context: Context? = null) {
        if (context != null) {
            AutoJapaService.stopService(context)
        }
        if (!_uiState.value.isSessionActive) return

        val state = _uiState.value
        val mantra = state.mantra ?: return

        viewModelScope.launch {
            if (state.currentCount > 0) {
                completeJapaSessionUseCase(
                    sessionId = sessionId,
                    mantraId = mantra.id,
                    startTime = sessionStartTime,
                    repetitionCount = state.currentCount,
                    malaCount = state.completedMalas
                )
            }
            
            _uiState.update {
                it.copy(
                    isSessionActive = false,
                    isSessionComplete = true,
                    sessionDurationMs = System.currentTimeMillis() - sessionStartTime,
                    showMalaCongratsDialog = false,
                    isAutoCounting = false
                )
            }
        }
    }
}
