package com.nithyan.animalsounds.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = BrightCoral,
    onPrimary = Color.White,
    secondary = SunshineYellow,
    onSecondary = Color(0xFF3E2723),
    tertiary = MintGreen,
    onTertiary = Color.White,
    background = BackgroundCream,
    onBackground = Color(0xFF212121),
    surface = CardSurfaceWhite,
    onSurface = Color(0xFF212121),
    surfaceVariant = Color(0xFFF0F0F0),
    onSurfaceVariant = Color(0xFF555555)
)

private val DarkColorScheme = darkColorScheme(
    primary = BrightCoral,
    onPrimary = Color.White,
    secondary = SunshineYellow,
    onSecondary = Color.Black,
    tertiary = MintGreen,
    onTertiary = Color.White,
    background = Color(0xFF121212),
    onBackground = Color(0xFFEEEEEE),
    surface = Color(0xFF1E1E1E),
    onSurface = Color(0xFFEEEEEE),
    surfaceVariant = Color(0xFF2A2A2A),
    onSurfaceVariant = Color(0xFFCCCCCC)
)

@Composable
fun WildEchoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
