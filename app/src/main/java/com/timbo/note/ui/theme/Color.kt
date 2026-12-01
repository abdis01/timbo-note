package com.timbo.note.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

/**
 * Archival warm-paper and botanical forest-ink palette.
 * High-contrast, restrained, and free of generic AI neon/purple gradients.
 */
object TimboPalette {
    var isDark by mutableStateOf(false)
}

// Light — Warm Cotton Paper & Forest Ink
private val LightBackground = Color(0xFFF6F3EC)
private val LightSurface = Color(0xFFFFFEFA)
private val LightSurfaceMuted = Color(0xFFECE7DC)
private val LightBorder = Color(0xFFDCD5C6)
private val LightInk = Color(0xFF181C19)
private val LightMuted = Color(0xFF5E6660)
private val LightGreen = Color(0xFF236B42)
private val LightGreenSoft = Color(0xFFDCECE1)
private val LightRed = Color(0xFFB8332A)
private val LightPin = Color(0xFFB57614)
private val LightWarnSoft = Color(0xFFF6ECD8)
private val LightAlertSoft = Color(0xFFF7E4E2)
private val LightNoteSoft = Color(0xFFE6ECEE)
private val LightNoteInk = Color(0xFF2A5161)
private val LightCodeBg = Color(0xFF1D221E)
private val LightCodeInk = Color(0xFFE4ECE5)

// Dark — Deep Pine Slate & Soft Sage Ink
private val DarkBackground = Color(0xFF101411)
private val DarkSurface = Color(0xFF171D18)
private val DarkSurfaceMuted = Color(0xFF202721)
private val DarkBorder = Color(0xFF2D362F)
private val DarkInk = Color(0xFFEAECE8)
private val DarkMuted = Color(0xFF9DA8A0)
private val DarkGreen = Color(0xFF72C992)
private val DarkGreenSoft = Color(0xFF1E3727)
private val DarkRed = Color(0xFFF09D95)
private val DarkPin = Color(0xFFE4B45C)
private val DarkWarnSoft = Color(0xFF2F2616)
private val DarkAlertSoft = Color(0xFF341E1C)
private val DarkNoteSoft = Color(0xFF1C292F)
private val DarkNoteInk = Color(0xFF8EC5DA)
private val DarkCodeBg = Color(0xFF0B0E0C)
private val DarkCodeInk = Color(0xFFD9E4DB)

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

val CalloutWarnSoft: Color get() = if (TimboPalette.isDark) DarkWarnSoft else LightWarnSoft
val CalloutAlertSoft: Color get() = if (TimboPalette.isDark) DarkAlertSoft else LightAlertSoft
val CalloutNoteSoft: Color get() = if (TimboPalette.isDark) DarkNoteSoft else LightNoteSoft
val CalloutNoteInk: Color get() = if (TimboPalette.isDark) DarkNoteInk else LightNoteInk
val CodeSurface: Color get() = if (TimboPalette.isDark) DarkCodeBg else LightCodeBg
val CodeInk: Color get() = if (TimboPalette.isDark) DarkCodeInk else LightCodeInk
