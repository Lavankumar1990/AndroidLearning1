package com.nithyan.japacounter.core.utils

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.ConfigurationCompat
import androidx.core.os.LocaleListCompat
import java.util.Locale

fun setAppLanguageLocale(context: Context, languageCode: String) {
    if (languageCode.isBlank()) return

    val targetLang = languageCode.split("-", "_")[0]

    val locale = Locale.forLanguageTag(languageCode)
    Locale.setDefault(locale)

    val currentAppLocales = AppCompatDelegate.getApplicationLocales()
    if (!currentAppLocales.isEmpty) {
        val currentLang = currentAppLocales[0]?.language?.split("-", "_")?.firstOrNull()
        if (targetLang.equals(currentLang, ignoreCase = true)) {
            return
        }
    } else {
        val configLocales = ConfigurationCompat.getLocales(context.resources.configuration)
        if (!configLocales.isEmpty) {
            val configLang = configLocales[0]?.language?.split("-", "_")?.firstOrNull()
            if (targetLang.equals(configLang, ignoreCase = true)) {
                return
            }
        }
    }

    val appLocales = LocaleListCompat.forLanguageTags(languageCode)
    AppCompatDelegate.setApplicationLocales(appLocales)
}
