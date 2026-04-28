package com.example.recipesbook.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColors = lightColorScheme(
    primary = BrandGreen,
    onPrimary = Color.White,
    primaryContainer = BrandGreenPale,
    onPrimaryContainer = BrandGreenDark,

    secondary = BrandGreenMid,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFB7E4C7),
    onSecondaryContainer = BrandGreenDark,

    tertiary = WarmOrange,
    onTertiary = Color.White,
    tertiaryContainer = WarmOrangePale,
    onTertiaryContainer = Color(0xFF7A2D14),

    background = NeutralBackground,
    onBackground = NeutralDark,

    surface = NeutralSurface,
    onSurface = NeutralDark,
    surfaceVariant = Color(0xFFEDF7F0),
    onSurfaceVariant = Color(0xFF3D5247),

    outline = Color(0xFFB0C9BA),
    outlineVariant = NeutralBorder,

    error = Color(0xFFBA1A1A),
    onError = Color.White,
)

private val DarkColors = darkColorScheme(
    primary = DarkGreenAccent,
    onPrimary = Color(0xFF003920),
    primaryContainer = BrandGreenDark,
    onPrimaryContainer = BrandGreenPale,

    secondary = Color(0xFF95D5B2),
    onSecondary = Color(0xFF00391F),
    secondaryContainer = Color(0xFF005234),
    onSecondaryContainer = Color(0xFFB7EFCE),

    tertiary = DarkOrangeAccent,
    onTertiary = Color(0xFF5C1900),
    tertiaryContainer = Color(0xFF832500),
    onTertiaryContainer = Color(0xFFFFDBCE),

    background = DarkBackground,
    onBackground = DarkText,

    surface = DarkSurface,
    onSurface = DarkText,
    surfaceVariant = DarkCard,
    onSurfaceVariant = DarkTextSecondary,

    outline = Color(0xFF426E56),
    outlineVariant = Color(0xFF2A4535),

    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
)

@Composable
fun RecipesBookTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}