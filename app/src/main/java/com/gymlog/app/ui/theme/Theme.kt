package com.gymlog.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = AccentLime,
    onPrimary = Color(0xFF0A1F12),
    primaryContainer = AccentLimeDark,
    onPrimaryContainer = AccentLime,
    secondary = AccentBlue,
    onSecondary = Color(0xFF071A2B),
    secondaryContainer = AccentBlueContainer,
    onSecondaryContainer = AccentBlue,
    tertiary = AccentAmber,
    onTertiary = Color(0xFF261C00),
    tertiaryContainer = AccentAmberContainer,
    onTertiaryContainer = AccentAmber,
    background = DarkBg,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceMuted,
    outline = DarkOutline,
    error = AccentRed,
    errorContainer = AccentRedContainer,
    onErrorContainer = AccentRed
)

private val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = Color.White,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = Color(0xFF0B3F22),
    secondary = Color(0xFF1E6FB8),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD8EBFD),
    onSecondaryContainer = Color(0xFF0B365E),
    tertiary = Color(0xFFB57A00),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFF0C7),
    onTertiaryContainer = Color(0xFF4A3100),
    background = LightBg,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceMuted,
    outline = LightOutline,
    error = Color(0xFFC93B3B),
    errorContainer = Color(0xFFFDE2E2),
    onErrorContainer = Color(0xFF5D1313)
)

@Composable
fun GymLogTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = GymLogTypography,
        content = content
    )
}
