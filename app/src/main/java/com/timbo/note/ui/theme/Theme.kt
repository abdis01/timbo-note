package com.timbo.note.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.timbo.note.domain.util.ThemeMode

private val TimboLightColorScheme = lightColorScheme(
    primary = Color(0xFF236B42),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCECE1),
    onPrimaryContainer = Color(0xFF103821),
    secondary = Color(0xFF475C4E),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE6ECE7),
    onSecondaryContainer = Color(0xFF181C19),
    tertiary = Color(0xFFB57614),
    onTertiary = Color.White,
    background = Color(0xFFF6F3EC),
    onBackground = Color(0xFF181C19),
    surface = Color(0xFFFFFEFA),
    onSurface = Color(0xFF181C19),
    surfaceVariant = Color(0xFFECE7DC),
    onSurfaceVariant = Color(0xFF5E6660),
    outline = Color(0xFFB0A899),
    outlineVariant = Color(0xFFDCD5C6),
    error = Color(0xFFB8332A),
    onError = Color.White
)

private val TimboDarkColorScheme = darkColorScheme(
    primary = Color(0xFF72C992),
    onPrimary = Color(0xFF0B2214),
    primaryContainer = Color(0xFF1E3727),
    onPrimaryContainer = Color(0xFFD7F3DF),
    secondary = Color(0xFFAFC3B5),
    onSecondary = Color(0xFF19261E),
    secondaryContainer = Color(0xFF26332A),
    onSecondaryContainer = Color(0xFFEAECE8),
    tertiary = Color(0xFFE4B45C),
    onTertiary = Color(0xFF2E2200),
    background = Color(0xFF101411),
    onBackground = Color(0xFFEAECE8),
    surface = Color(0xFF171D18),
    onSurface = Color(0xFFEAECE8),
    surfaceVariant = Color(0xFF202721),
    onSurfaceVariant = Color(0xFF9DA8A0),
    outline = Color(0xFF6B756D),
    outlineVariant = Color(0xFF2D362F),
    error = Color(0xFFF09D95),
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

    // Assign before the content composes so the first frame uses the right palette.
    TimboPalette.isDark = darkTheme

    MaterialTheme(
        colorScheme = if (darkTheme) TimboDarkColorScheme else TimboLightColorScheme,
        typography = Typography,
        content = content
    )
}
