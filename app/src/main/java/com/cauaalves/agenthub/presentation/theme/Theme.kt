package com.cauaalves.agenthub.presentation.theme

import android.app.Activity
import android.os.Build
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

private val DarkColorScheme = darkColorScheme(
    primary = AppColors.Primary,
    onPrimary = AppColors.PrimaryForeground,
    secondary = AppColors.Secondary,
    onSecondary = AppColors.SecondaryForeground,
    tertiary = AppColors.Accent,
    surface = AppColors.Card,
    onSurface = AppColors.Foreground,
    surfaceVariant = AppColors.Secondary,
    onSurfaceVariant = AppColors.MutedForeground,
    background = AppColors.Background,
    onBackground = AppColors.Foreground,
    error = AppColors.Destructive,
    onError = AppColors.DestructiveForeground,
    outline = AppColors.Border,
    outlineVariant = AppColors.Input,
    scrim = AppColors.Background.copy(alpha = 0.8f),
    inverseSurface = AppColors.Foreground,
    inverseOnSurface = AppColors.Background,
    inversePrimary = AppColors.Primary.copy(alpha = 0.8f),
)

private val LightColorScheme = lightColorScheme(
    primary = AppColors.Primary,
    onPrimary = AppColors.PrimaryForeground,
    secondary = AppColors.Secondary,
    onSecondary = AppColors.SecondaryForeground,
    tertiary = AppColors.Accent,
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF09090B),
    surfaceVariant = Color(0xFFF4F4F5),
    onSurfaceVariant = Color(0xFF71717B),
    background = Color(0xFFFFFFFF),
    onBackground = Color(0xFF09090B),
    error = AppColors.Destructive,
    onError = AppColors.DestructiveForeground,
    outline = Color(0xFFE4E4E7),
)

@Composable
fun AgentHubTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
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
