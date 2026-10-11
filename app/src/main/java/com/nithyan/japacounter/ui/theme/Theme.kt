package com.nithyan.japacounter.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.nithyan.japacounter.domain.model.AppColorTheme

// 1. Saffron Gold (Default)
private val SaffronLightColorScheme = lightColorScheme(
    primary = Color(0xFF9E4200),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFDBCB),
    onPrimaryContainer = Color(0xFF341100),
    secondary = Color(0xFF775747),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFDBCB),
    onSecondaryContainer = Color(0xFF2C1609),
    tertiary = Color(0xFFFF9800),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFF3E0),
    onTertiaryContainer = Color(0xFFE65100),
    background = Color(0xFFFFFBFF),
    onBackground = Color(0xFF201A18),
    surface = Color(0xFFFFFBFF),
    onSurface = Color(0xFF201A18)
)

private val SaffronDarkColorScheme = darkColorScheme(
    primary = Color(0xFFFFB690),
    onPrimary = Color(0xFF552000),
    primaryContainer = Color(0xFF793100),
    onPrimaryContainer = Color(0xFFFFDBCB),
    secondary = Color(0xFFE6BEAB),
    onSecondary = Color(0xFF432A1D),
    secondaryContainer = Color(0xFF5D3F31),
    onSecondaryContainer = Color(0xFFFFDBCB),
    tertiary = Color(0xFFFFB74D),
    onTertiary = Color(0xFF4E2600),
    tertiaryContainer = Color(0xFF6D3800),
    onTertiaryContainer = Color(0xFFFFDBCB),
    background = Color(0xFF201A18),
    onBackground = Color(0xFFEDE0DB),
    surface = Color(0xFF201A18),
    onSurface = Color(0xFFEDE0DB)
)

// 2. Crimson Divine
private val CrimsonLightColorScheme = lightColorScheme(
    primary = Color(0xFFB71C1C),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFCDD2),
    onPrimaryContainer = Color(0xFF3B0000),
    secondary = Color(0xFF8D6E63),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD7CCC8),
    onSecondaryContainer = Color(0xFF3E2723),
    tertiary = Color(0xFFD32F2F),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFEBEE),
    onTertiaryContainer = Color(0xFFB71C1C),
    background = Color(0xFFFFFBFF),
    onBackground = Color(0xFF201A18),
    surface = Color(0xFFFFFBFF),
    onSurface = Color(0xFF201A18)
)

private val CrimsonDarkColorScheme = darkColorScheme(
    primary = Color(0xFFFF8A80),
    onPrimary = Color(0xFF680003),
    primaryContainer = Color(0xFF8B0000),
    onPrimaryContainer = Color(0xFFFFCDD2),
    secondary = Color(0xFFD7CCC8),
    onSecondary = Color(0xFF3E2723),
    secondaryContainer = Color(0xFF5D4037),
    onSecondaryContainer = Color(0xFFD7CCC8),
    tertiary = Color(0xFFFF5252),
    onTertiary = Color(0xFF4A0000),
    tertiaryContainer = Color(0xFF7A0000),
    onTertiaryContainer = Color(0xFFFFCDD2),
    background = Color(0xFF1E1010),
    onBackground = Color(0xFFF5E0E0),
    surface = Color(0xFF1E1010),
    onSurface = Color(0xFFF5E0E0)
)

// 3. Krishna Blue
private val BlueLightColorScheme = lightColorScheme(
    primary = Color(0xFF1A237E),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFC5CAE9),
    onPrimaryContainer = Color(0xFF000051),
    secondary = Color(0xFF3949AB),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE8EAF6),
    onSecondaryContainer = Color(0xFF1A237E),
    tertiary = Color(0xFF303F9F),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFC5CAE9),
    onTertiaryContainer = Color(0xFF000051),
    background = Color(0xFFF8F9FE),
    onBackground = Color(0xFF1A1C20),
    surface = Color(0xFFF8F9FE),
    onSurface = Color(0xFF1A1C20)
)

private val BlueDarkColorScheme = darkColorScheme(
    primary = Color(0xFF9FA8DA),
    onPrimary = Color(0xFF000051),
    primaryContainer = Color(0xFF283593),
    onPrimaryContainer = Color(0xFFC5CAE9),
    secondary = Color(0xFF7986CB),
    onSecondary = Color(0xFF1A237E),
    secondaryContainer = Color(0xFF303F9F),
    onSecondaryContainer = Color(0xFFE8EAF6),
    tertiary = Color(0xFF8C9EFF),
    onTertiary = Color(0xFF000051),
    tertiaryContainer = Color(0xFF1A237E),
    onTertiaryContainer = Color(0xFFC5CAE9),
    background = Color(0xFF10121A),
    onBackground = Color(0xFFE2E2EC),
    surface = Color(0xFF10121A),
    onSurface = Color(0xFFE2E2EC)
)

// 4. Tulsi Green
private val GreenLightColorScheme = lightColorScheme(
    primary = Color(0xFF1B5E20),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFC8E6C9),
    onPrimaryContainer = Color(0xFF003300),
    secondary = Color(0xFF388E3C),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE8F5E9),
    onSecondaryContainer = Color(0xFF1B5E20),
    tertiary = Color(0xFF2E7D32),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFC8E6C9),
    onTertiaryContainer = Color(0xFF003300),
    background = Color(0xFFF6FBF6),
    onBackground = Color(0xFF191C19),
    surface = Color(0xFFF6FBF6),
    onSurface = Color(0xFF191C19)
)

private val GreenDarkColorScheme = darkColorScheme(
    primary = Color(0xFFA5D6A7),
    onPrimary = Color(0xFF003300),
    primaryContainer = Color(0xFF2E7D32),
    onPrimaryContainer = Color(0xFFC8E6C9),
    secondary = Color(0xFF81C784),
    onSecondary = Color(0xFF1B5E20),
    secondaryContainer = Color(0xFF388E3C),
    onSecondaryContainer = Color(0xFFE8F5E9),
    tertiary = Color(0xFFB9F6CA),
    onTertiary = Color(0xFF003300),
    tertiaryContainer = Color(0xFF1B5E20),
    onTertiaryContainer = Color(0xFFC8E6C9),
    background = Color(0xFF101811),
    onBackground = Color(0xFFE1E4E1),
    surface = Color(0xFF101811),
    onSurface = Color(0xFFE1E4E1)
)

// 5. Lotus Purple
private val PurpleLightColorScheme = lightColorScheme(
    primary = Color(0xFF4A148C),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE1BEE7),
    onPrimaryContainer = Color(0xFF1A0033),
    secondary = Color(0xFF7B1FA2),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF3E5F5),
    onSecondaryContainer = Color(0xFF4A148C),
    tertiary = Color(0xFF6A1B9A),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFE1BEE7),
    onTertiaryContainer = Color(0xFF1A0033),
    background = Color(0xFFFAF7FC),
    onBackground = Color(0xFF1D1A20),
    surface = Color(0xFFFAF7FC),
    onSurface = Color(0xFF1D1A20)
)

private val PurpleDarkColorScheme = darkColorScheme(
    primary = Color(0xFFCE93D8),
    onPrimary = Color(0xFF1A0033),
    primaryContainer = Color(0xFF6A1B9A),
    onPrimaryContainer = Color(0xFFE1BEE7),
    secondary = Color(0xFFBA68C8),
    onSecondary = Color(0xFF4A148C),
    secondaryContainer = Color(0xFF7B1FA2),
    onSecondaryContainer = Color(0xFFF3E5F5),
    tertiary = Color(0xFFEA80FC),
    onTertiary = Color(0xFF1A0033),
    tertiaryContainer = Color(0xFF4A148C),
    onTertiaryContainer = Color(0xFFE1BEE7),
    background = Color(0xFF18101E),
    onBackground = Color(0xFFE8E0EC),
    surface = Color(0xFF18101E),
    onSurface = Color(0xFFE8E0EC)
)

@Composable
fun JapaCounterTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    colorTheme: AppColorTheme = AppColorTheme.SAFFRON_GOLD,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        else -> when (colorTheme) {
            AppColorTheme.SAFFRON_GOLD -> if (darkTheme) SaffronDarkColorScheme else SaffronLightColorScheme
            AppColorTheme.CRIMSON_DIVINE -> if (darkTheme) CrimsonDarkColorScheme else CrimsonLightColorScheme
            AppColorTheme.KRISHNA_BLUE -> if (darkTheme) BlueDarkColorScheme else BlueLightColorScheme
            AppColorTheme.TULSI_GREEN -> if (darkTheme) GreenDarkColorScheme else GreenLightColorScheme
            AppColorTheme.LOTUS_PURPLE -> if (darkTheme) PurpleDarkColorScheme else PurpleLightColorScheme
        }
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            window.navigationBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
