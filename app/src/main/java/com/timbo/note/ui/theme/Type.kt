package com.timbo.note.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.sp
import com.timbo.note.R

val provider = GoogleFont.Provider(
    "com.google.android.gms.fonts",
    "com.google.android.gms",
    R.array.com_google_android_gms_fonts_certs
)

val CaveatFont = GoogleFont("Caveat")
val InterFont = GoogleFont("Inter")

val CaveatFamily = FontFamily(
    Font(googleFont = CaveatFont, fontProvider = provider)
)

val InterFamily = FontFamily(
    Font(googleFont = InterFont, fontProvider = provider)
)

object TimboFont {
    private val _family = mutableStateOf<FontFamily>(InterFamily)
    var family: FontFamily
        get() = _family.value
        set(value) { _family.value = value }
}

val TimboHeading get() = TextStyle(
    fontFamily = TimboFont.family,
    fontSize = 30.sp,
    lineHeight = 38.sp,
    fontWeight = FontWeight.SemiBold,
    letterSpacing = (-0.3f).sp,
    color = InkPrimary
)

val TimboTitle get() = TextStyle(
    fontFamily = TimboFont.family,
    fontSize = 20.sp,
    lineHeight = 28.sp,
    fontWeight = FontWeight.Medium,
    color = InkPrimary
)

val TimboBody get() = TextStyle(
    fontFamily = TimboFont.family,
    fontSize = 15.sp,
    lineHeight = 23.sp,
    fontWeight = FontWeight.Normal,
    color = InkPrimary
)

val TimboCaption get() = TextStyle(
    fontFamily = TimboFont.family,
    fontSize = 13.sp,
    lineHeight = 19.sp,
    fontWeight = FontWeight.Normal,
    color = InkMuted
)

val Typography = Typography(
    displayLarge = TimboHeading.copy(color = Color.Unspecified),
    headlineMedium = TimboTitle.copy(color = Color.Unspecified),
    titleLarge = TimboTitle.copy(color = Color.Unspecified),
    bodyLarge = TimboBody.copy(color = Color.Unspecified),
    bodyMedium = TimboBody.copy(color = Color.Unspecified),
    labelLarge = TimboBody.copy(fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color.Unspecified),
    labelSmall = TimboCaption.copy(color = Color.Unspecified)
)
