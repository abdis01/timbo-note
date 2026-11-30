package com.timbo.note.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.timbo.note.domain.util.ThemeMode

private val TimboLightColorScheme = lightColorScheme(
    primary = Color(0xFF2E7D4F),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCEEE2),
    onPrimaryContainer = Color(0xFF143D22),
    secondary = Color(0xFF4F6355),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE7EDE8),
    onSecondaryContainer = Color(0xFF1F2420),
    tertiary = Color(0xFFC58A1A),
    onTertiary = Color.White,
    background = Color(0xFFF7F5F0),
    onBackground = Color(0xFF1F2420),
    surface = Color.White,
    onSurface = Color(0xFF1F2420),
    surfaceVariant = Color(0xFFF0EEE7),
    onSurfaceVariant = Color(0xFF6C746E),
    outline = Color(0xFFB8BDB8),
    outlineVariant = Color(0xFFE3E0D7),
    error = Color(0xFFC0392B),
    onError = Color.White
)

private val TimboDarkColorScheme = darkColorScheme(
    primary = Color(0xFF7CCB97),
    onPrimary = Color(0xFF0D2415),
    primaryContainer = Color(0xFF243D2C),
    onPrimaryContainer = Color(0xFFD7F3DF),
    secondary = Color(0xFFB4C7B9),
    onSecondary = Color(0xFF1B2A20),
    secondaryContainer = Color(0xFF2B3A2F),
    onSecondaryContainer = Color(0xFFE8EDE8),
    tertiary = Color(0xFFE4B45C),
    onTertiary = Color(0xFF2E2200),
    background = Color(0xFF111512),
    onBackground = Color(0xFFE8EDE8),
    surface = Color(0xFF1A1F1B),
    onSurface = Color(0xFFE8EDE8),
    surfaceVariant = Color(0xFF232924),
    onSurfaceVariant = Color(0xFFA2ACA4),
    outline = Color(0xFF6F7971),
    outlineVariant = Color(0xFF2E352F),
    error = Color(0xFFF0A59E),
    onError = Color(0xFF3A0A06)
)

@Composable
fun MyApplicationTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit,
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    // Assign before the content composes so the first frame already uses the
    // right palette (a SideEffect would leave one frame in the old colours).
    TimboPalette.isDark = darkTheme

    MaterialTheme(
        colorScheme = if (darkTheme) TimboDarkColorScheme else TimboLightColorScheme,
        typography = Typography,
        content = content
    )
}
