package com.timbo.note.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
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

val NewsreaderFont = GoogleFont("Newsreader")
val PlusJakartaFont = GoogleFont("Plus Jakarta Sans")
val CaveatFont = GoogleFont("Caveat")
val InterFont = GoogleFont("Inter")
val JetBrainsMonoFont = GoogleFont("JetBrains Mono")

val NewsreaderFamily = FontFamily(
    Font(googleFont = NewsreaderFont, fontProvider = provider, weight = FontWeight.Normal),
    Font(googleFont = NewsreaderFont, fontProvider = provider, weight = FontWeight.Medium),
    Font(googleFont = NewsreaderFont, fontProvider = provider, weight = FontWeight.SemiBold),
    Font(googleFont = NewsreaderFont, fontProvider = provider, weight = FontWeight.Bold),
    Font(googleFont = NewsreaderFont, fontProvider = provider, weight = FontWeight.Normal, style = FontStyle.Italic)
)

val SansFamily = FontFamily(
    Font(googleFont = PlusJakartaFont, fontProvider = provider, weight = FontWeight.Normal),
    Font(googleFont = PlusJakartaFont, fontProvider = provider, weight = FontWeight.Medium),
    Font(googleFont = PlusJakartaFont, fontProvider = provider, weight = FontWeight.SemiBold),
    Font(googleFont = PlusJakartaFont, fontProvider = provider, weight = FontWeight.Bold)
)

val CaveatFamily = FontFamily(
    Font(googleFont = CaveatFont, fontProvider = provider, weight = FontWeight.Normal),
    Font(googleFont = CaveatFont, fontProvider = provider, weight = FontWeight.Medium),
    Font(googleFont = CaveatFont, fontProvider = provider, weight = FontWeight.SemiBold),
    Font(googleFont = CaveatFont, fontProvider = provider, weight = FontWeight.Bold)
)

val InterFamily = FontFamily(
    Font(googleFont = InterFont, fontProvider = provider)
)

val MonoFamily = FontFamily(
    Font(googleFont = JetBrainsMonoFont, fontProvider = provider, weight = FontWeight.Normal),
    Font(googleFont = JetBrainsMonoFont, fontProvider = provider, weight = FontWeight.Medium)
)

enum class TimboFontStyle { EDITORIAL, SANS, HANDWRITTEN }

object TimboFont {
    private val _style = mutableStateOf(TimboFontStyle.EDITORIAL)
    var style: TimboFontStyle
        get() = _style.value
        set(value) { _style.value = value }

    val headingFamily: FontFamily
        get() = when (_style.value) {
            TimboFontStyle.EDITORIAL -> NewsreaderFamily
            TimboFontStyle.SANS -> SansFamily
            TimboFontStyle.HANDWRITTEN -> CaveatFamily
        }

    val bodyFamily: FontFamily
        get() = when (_style.value) {
            TimboFontStyle.EDITORIAL -> SansFamily
            TimboFontStyle.SANS -> SansFamily
            TimboFontStyle.HANDWRITTEN -> CaveatFamily
        }

    var family: FontFamily
        get() = bodyFamily
        set(value) {
            _style.value = when (value) {
                CaveatFamily -> TimboFontStyle.HANDWRITTEN
                InterFamily, SansFamily -> TimboFontStyle.SANS
                else -> TimboFontStyle.EDITORIAL
            }
        }

    fun applyChoice(choice: String) {
        _style.value = when (choice) {
            "Caveat", "Handwritten" -> TimboFontStyle.HANDWRITTEN
            "Inter", "Clean Sans", "Sans" -> TimboFontStyle.SANS
            else -> TimboFontStyle.EDITORIAL
        }
    }
}

val TimboHeading get() = TextStyle(
    fontFamily = TimboFont.headingFamily,
    fontSize = 30.sp,
    lineHeight = 36.sp,
    fontWeight = FontWeight.SemiBold,
    letterSpacing = (-0.4).sp,
    color = InkPrimary
)

val TimboTitle get() = TextStyle(
    fontFamily = TimboFont.headingFamily,
    fontSize = 20.sp,
    lineHeight = 27.sp,
    fontWeight = FontWeight.SemiBold,
    color = InkPrimary
)

val TimboBody get() = TextStyle(
    fontFamily = TimboFont.bodyFamily,
    fontSize = 15.sp,
    lineHeight = 23.sp,
    fontWeight = FontWeight.Normal,
    color = InkPrimary
)

val TimboCaption get() = TextStyle(
    fontFamily = TimboFont.bodyFamily,
    fontSize = 13.sp,
    lineHeight = 19.sp,
    fontWeight = FontWeight.Normal,
    color = InkMuted
)

val TimboMono get() = TextStyle(
    fontFamily = MonoFamily,
    fontSize = 13.sp,
    lineHeight = 20.sp,
    fontWeight = FontWeight.Normal,
    color = InkPrimary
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
