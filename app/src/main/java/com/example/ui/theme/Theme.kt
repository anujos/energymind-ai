package com.example.ui.theme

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

private val PolishColorScheme = lightColorScheme(
    primary = PolishPrimary,
    onPrimary = Color.White,
    primaryContainer = PolishPrimaryContainer,
    onPrimaryContainer = PolishOnPrimaryContainer,
    secondary = PolishEmerald,
    onSecondary = Color.White,
    secondaryContainer = PolishEmeraldContainer,
    onSecondaryContainer = PolishEmeraldText,
    tertiary = PolishBlue,
    onTertiary = Color.White,
    background = PolishBg,
    onBackground = PolishTextPrimary,
    surface = PolishSurface,
    onSurface = PolishTextPrimary,
    surfaceVariant = PolishSurfaceVariant,
    onSurfaceVariant = PolishTextSecondary,
    outline = PolishBorder,
    outlineVariant = PolishBorderStrong,
    error = PolishCritical,
    onError = Color.White,
    errorContainer = PolishCriticalContainer,
    onErrorContainer = PolishCriticalText
)

@Composable
fun EnergyMindTheme(
    darkTheme: Boolean = false, // Default to Professional Polish theme
    content: @Composable () -> Unit
) {
    val colorScheme = PolishColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = PolishSurface.toArgb()
                window.navigationBarColor = PolishSurface.toArgb()
                val insetsController = WindowCompat.getInsetsController(window, view)
                insetsController.isAppearanceLightStatusBars = true
                insetsController.isAppearanceLightNavigationBars = true
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

