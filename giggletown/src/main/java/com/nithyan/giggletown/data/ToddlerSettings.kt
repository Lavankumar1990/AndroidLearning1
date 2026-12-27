package com.nithyan.giggletown.data

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember

enum class LetterMode {
    CAPITAL_ONLY, // A, B, C (Default for toddlers 2.5 - 3.5 yrs)
    BOTH_CASES    // Aa, Bb, Cc
}

/**
 * Settings manager for GiggleTown ABCs & 1-100.
 * Controls letter display mode (Capital Only by default vs Both Cases).
 */
class ToddlerSettings {
    private val _letterMode = mutableStateOf(LetterMode.CAPITAL_ONLY)
    val letterModeState: State<LetterMode> get() = _letterMode

    var letterMode: LetterMode
        get() = _letterMode.value
        set(value) {
            _letterMode.value = value
        }

    val isCapitalOnly: Boolean
        get() = _letterMode.value == LetterMode.CAPITAL_ONLY
}

@Composable
fun rememberToddlerSettings(): ToddlerSettings {
    return remember { ToddlerSettings() }
}