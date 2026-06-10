package com.motionsync.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.motionsync.app.data.settings.ThemeMode

private val LightScheme = lightColorScheme(
    primary = Color(0xFF1565C0),
    secondary = Color(0xFF2196F3),
    background = Color.White,
    surface = Color(0xFFF7FAFF),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color(0xFF122033),
    onSurface = Color(0xFF122033)
)

private val DarkScheme = darkColorScheme(
    primary = Color(0xFF64B5F6),
    secondary = Color(0xFF90CAF9),
    background = Color(0xFF0D1117),
    surface = Color(0xFF161B22),
    onPrimary = Color(0xFF061018),
    onSecondary = Color(0xFF061018),
    onBackground = Color(0xFFE6EDF3),
    onSurface = Color(0xFFE6EDF3)
)

@Composable
fun MotionCueTheme(
    themeMode: ThemeMode,
    content: @Composable () -> Unit
) {
    val dark = when (themeMode) {
        ThemeMode.System -> isSystemInDarkTheme()
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
    }
    MaterialTheme(
        colorScheme = if (dark) DarkScheme else LightScheme,
        typography = androidx.compose.material3.Typography(),
        content = content
    )
}
