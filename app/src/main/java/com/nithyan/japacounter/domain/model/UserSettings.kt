package com.nithyan.japacounter.domain.model

data class UserSettings(
    val hapticEnabled: Boolean = true,
    val soundEnabled: Boolean = false,
    val malaCompletionSoundEnabled: Boolean = true,
    val defaultMalaSize: Int = 108,
    val dailyGoal: Int = 10800,
    val selectedMantraId: Long = -1L,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val colorTheme: String = "saffron",
    val languageCode: String = "en",
    val isOnboardingCompleted: Boolean = false,
    val runInBackground: Boolean = false,
    val hasSeenTapTutorial: Boolean = false
)

enum class ThemeMode {
    LIGHT, DARK, SYSTEM
}

enum class AppColorTheme(
    val id: String,
    val displayName: String,
    val nativeName: String,
    val primaryColorHex: Long
) {
    SAFFRON_GOLD("saffron", "Saffron Gold", "కేసరి / Saffron", 0xFFFF9800),
    CRIMSON_DIVINE("crimson", "Divine Crimson", "ఎరుపు / Crimson", 0xFFD32F2F),
    KRISHNA_BLUE("blue", "Krishna Blue", "నీలం / Peacock Blue", 0xFF303F9F),
    TULSI_GREEN("green", "Tulsi Green", "ఆకుపచ్చ / Tulsi Green", 0xFF388E3C),
    LOTUS_PURPLE("purple", "Lotus Purple", "నేరేడు / Lotus Purple", 0xFF7B1FA2);

    companion object {
        fun fromId(id: String): AppColorTheme {
            return entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: SAFFRON_GOLD
        }
    }
}

enum class AppLanguage(val code: String, val displayName: String, val nativeName: String) {
    ENGLISH("en", "English", "English"),
    TELUGU("te", "Telugu", "తెలుగు"),
    HINDI("hi", "Hindi", "हिंदी"),
    TAMIL("ta", "Tamil", "தமிழ்"),
    KANNADA("kn", "Kannada", "కన్నడ"),
    MALAYALAM("ml", "Malayalam", "മലയാളം"),
    MARATHI("mr", "Marathi", "మరాఠీ"),
    GUJARATI("gu", "Gujarati", "ગુજરાતી"),
    BENGALI("bn", "Bengali", "বাংলা"),
    PUNJABI("pa", "Punjabi", "ਪੰਜਾਬੀ"),
    ODIA("or", "Odia", "ଓଡ଼ିଆ"),
    SPANISH("es", "Spanish", "Español"),
    FRENCH("fr", "French", "Français"),
    GERMAN("de", "German", "Deutsch"),
    ITALIAN("it", "Italian", "Italiano"),
    RUSSIAN("ru", "Russian", "Русский");

    companion object {
        fun fromCode(code: String): AppLanguage {
            return entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ENGLISH
        }
    }
}
