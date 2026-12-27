package com.nithyan.giggletown.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val CheerfulColorScheme = lightColorScheme(
    primary = SkyBluePrimary,
    onPrimary = DarkNavyText,
    primaryContainer = CardSkyBlue,
    secondary = WarmOrange,
    onSecondary = DarkNavyText,
    secondaryContainer = CardOrange,
    tertiary = MintGreen,
    onTertiary = DarkNavyText,
    tertiaryContainer = CardGreen,
    background = SkyBlueBackground,
    onBackground = DarkNavyText,
    surface = CardSkyBlue,
    onSurface = DarkNavyText
)

@Composable
fun GiggleTownTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CheerfulColorScheme,
        typography = Typography,
        content = content
    )
}