package com.timbo.note.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

/**
 * The palette is intentionally small: warm paper, soft ink, and one calm green.
 * A tiny observable flag lets the existing design tokens follow the active theme
 * without threading a CompositionLocal through every screen.
 */
object TimboPalette {
    var isDark by mutableStateOf(false)
}

// Light
private val LightBackground = Color(0xFFF7F5F0)
private val LightSurface = Color(0xFFFFFFFF)
private val LightSurfaceMuted = Color(0xFFF0EEE7)
private val LightBorder = Color(0xFFE3E0D7)
private val LightInk = Color(0xFF1F2420)
private val LightMuted = Color(0xFF6C746E)
private val LightGreen = Color(0xFF2E7D4F)
private val LightGreenSoft = Color(0xFFDCEEE2)
private val LightRed = Color(0xFFC0392B)
private val LightPin = Color(0xFFC58A1A)

// Dark
private val DarkBackground = Color(0xFF111512)
private val DarkSurface = Color(0xFF1A1F1B)
private val DarkSurfaceMuted = Color(0xFF232924)
private val DarkBorder = Color(0xFF2E352F)
private val DarkInk = Color(0xFFE8EDE8)
private val DarkMuted = Color(0xFFA2ACA4)
private val DarkGreen = Color(0xFF7CCB97)
private val DarkGreenSoft = Color(0xFF243D2C)
private val DarkRed = Color(0xFFF0A59E)
private val DarkPin = Color(0xFFE4B45C)

val PaperBackground: Color get() = if (TimboPalette.isDark) DarkBackground else LightBackground
val PaperSurface: Color get() = if (TimboPalette.isDark) DarkSurface else LightSurface
val PaperSurfaceMuted: Color get() = if (TimboPalette.isDark) DarkSurfaceMuted else LightSurfaceMuted
val PaperBorder: Color get() = if (TimboPalette.isDark) DarkBorder else LightBorder
val InkPrimary: Color get() = if (TimboPalette.isDark) DarkInk else LightInk
val InkMuted: Color get() = if (TimboPalette.isDark) DarkMuted else LightMuted
val InkAccent: Color get() = if (TimboPalette.isDark) DarkGreen else LightGreen
val InkAccentSoft: Color get() = if (TimboPalette.isDark) DarkGreenSoft else LightGreenSoft
val AlarmRed: Color get() = if (TimboPalette.isDark) DarkRed else LightRed
val PinYellow: Color get() = if (TimboPalette.isDark) DarkPin else LightPin
