package com.nithyan.animalsounds.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import com.nithyan.animalsounds.data.SoundCategory
import com.nithyan.animalsounds.data.SoundItem
import com.nithyan.animalsounds.data.SoundRepository
import com.nithyan.animalsounds.util.SoundPlayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * State representing the active Quiz Mode round.
 */
data class QuizState(
    val targetSound: SoundItem,
    val options: List<SoundItem>,
    val isAnswered: Boolean = false,
    val selectedOptionId: String? = null,
    val isCorrect: Boolean? = null,
    val streakCount: Int = 0
)

/**
 * Main ViewModel for WildEcho app, managing category selection, quiz state,
 * and audio trigger state.
 */
class MainViewModel : ViewModel() {

    private val _selectedCategory = MutableStateFlow(SoundCategory.FARM)
    val selectedCategory: StateFlow<SoundCategory> = _selectedCategory.asStateFlow()

    private val _isQuizMode = MutableStateFlow(false)
    val isQuizMode: StateFlow<Boolean> = _isQuizMode.asStateFlow()

    private val _isDarkMode = MutableStateFlow<Boolean?>(null) // null = follow system default
    val isDarkMode: StateFlow<Boolean?> = _isDarkMode.asStateFlow()

    private val _quizState = MutableStateFlow<QuizState?>(null)
    val quizState: StateFlow<QuizState?> = _quizState.asStateFlow()

    /**
     * Toggles dark mode override: System Default -> Dark -> Light -> System Default.
     */
    fun toggleDarkMode() {
        _isDarkMode.value = when (_isDarkMode.value) {
            null -> true
            true -> false
            false -> null
        }
    }

    /**
     * Selects a category filter.
     */
    fun selectCategory(category: SoundCategory, soundPlayer: SoundPlayer? = null) {
        soundPlayer?.stopCurrentSound()
        _selectedCategory.value = category
        if (_isQuizMode.value) {
            startNewQuiz(soundPlayer = null, context = null, keepStreak = true)
        }
    }

    /**
     * Toggles Quiz Mode on/off.
     */
    fun toggleQuizMode(soundPlayer: SoundPlayer? = null, context: Context? = null) {
        val newMode = !_isQuizMode.value
        _isQuizMode.value = newMode
        soundPlayer?.stopCurrentSound()
        if (newMode) {
            startNewQuiz(soundPlayer, context, keepStreak = false)
        } else {
            _quizState.value = null
        }
    }

    /**
     * Starts a new Quiz Mode round with 3 options (target sound + 2 distractors).
     */
    fun startNewQuiz(soundPlayer: SoundPlayer?, context: Context?, keepStreak: Boolean = false) {
        val currentCategorySounds = SoundRepository.getSoundsByCategory(_selectedCategory.value)
        val categoryList = if (currentCategorySounds.size >= 3) currentCategorySounds else SoundRepository.allSounds

        val target = categoryList.random()
        val distractors = (categoryList - target).shuffled().take(2)
        val options = (distractors + target).shuffled()

        val currentStreak = if (keepStreak) (_quizState.value?.streakCount ?: 0) else 0

        _quizState.value = QuizState(
            targetSound = target,
            options = options,
            isAnswered = false,
            selectedOptionId = null,
            isCorrect = null,
            streakCount = currentStreak
        )

        // Automatically play target sound when starting a new round
        if (soundPlayer != null && context != null) {
            soundPlayer.playSound(context, target.id, target.soundRes)
        }
    }

    /**
     * Replays the target mystery sound for the current quiz round.
     */
    fun playTargetQuizSound(soundPlayer: SoundPlayer, context: Context) {
        val state = _quizState.value ?: return
        soundPlayer.playSound(context, state.targetSound.id, state.targetSound.soundRes)
    }

    /**
     * Submits toddler's tap choice in Quiz Mode.
     */
    fun submitQuizAnswer(chosenItem: SoundItem, soundPlayer: SoundPlayer, context: Context) {
        val currentState = _quizState.value ?: return
        if (currentState.isAnswered && currentState.isCorrect == true) return

        val isCorrect = (chosenItem.id == currentState.targetSound.id)
        val newStreak = if (isCorrect) currentState.streakCount + 1 else 0

        _quizState.value = currentState.copy(
            isAnswered = true,
            selectedOptionId = chosenItem.id,
            isCorrect = isCorrect,
            streakCount = newStreak
        )

        if (isCorrect) {
            soundPlayer.playVictorySound()
        } else {
            soundPlayer.playTryAgainSound()
        }
    }
}
