package com.nithyan.animalsounds.data

import androidx.annotation.DrawableRes
import androidx.annotation.RawRes

/**
 * Data model for an audio sound entry.
 *
 * @property id Unique string identifier for the item.
 * @property name Human-readable name displayed on the card (e.g. "Cow").
 * @property soundText Onomatopoeia string displayed to toddlers (e.g. "Moo!").
 * @property category Category enum ([SoundCategory.FARM], [SoundCategory.WILD], etc.).
 * @property imageRes Drawable resource ID for the illustration.
 * @property soundRes Raw audio resource ID in res/raw (or placeholder).
 * @property emoji Quick emoji icon representing the sound (fallback when [useDrawable] is false).
 * @property useDrawable When true, renders [imageRes] instead of [emoji] in cards and quizzes.
 */
data class SoundItem(
    val id: String,
    val name: String,
    val soundText: String,
    val category: SoundCategory,
    @param:DrawableRes val imageRes: Int,
    @param:RawRes val soundRes: Int,
    val emoji: String = "🐾",
    val useDrawable: Boolean = false,
)
