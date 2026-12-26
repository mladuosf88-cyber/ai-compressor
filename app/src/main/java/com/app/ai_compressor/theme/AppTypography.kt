package com.app.ai_compressor.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.app.ai_compressor.R

val ArabicFont = FontFamily(
    Font(R.font.ibm_plex_sans_arabic_regular, FontWeight.Normal),
    Font(R.font.ibm_plex_sans_arabic_medium, FontWeight.Medium),
    Font(R.font.ibm_plex_sans_arabic_semibold, FontWeight.SemiBold),
    Font(R.font.ibm_plex_sans_arabic_bold, FontWeight.Bold)
)

// M3 baseline sizes; Arabic is a "medium language height" script, so line
// heights are ~7% taller than the Latin baseline to avoid clipped glyphs.
private fun m3(size: Int, lineHeight: Int, weight: FontWeight, tracking: Float = 0f) = TextStyle(
    fontFamily = ArabicFont,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = (lineHeight * 1.07f).sp,
    letterSpacing = tracking.em,
    fontFeatureSettings = "tnum"
)

val AppTypography = Typography(
    displayLarge = m3(57, 64, FontWeight.Normal, -0.25f),
    displayMedium = m3(45, 52, FontWeight.Normal),
    displaySmall = m3(36, 44, FontWeight.Normal),
    headlineLarge = m3(32, 40, FontWeight.Normal),
    headlineMedium = m3(28, 36, FontWeight.Normal),
    headlineSmall = m3(24, 32, FontWeight.Normal),
    titleLarge = m3(22, 28, FontWeight.SemiBold),
    titleMedium = m3(16, 24, FontWeight.Medium, 0.15f),
    titleSmall = m3(14, 20, FontWeight.Medium, 0.1f),
    bodyLarge = m3(16, 24, FontWeight.Normal, 0.5f),
    bodyMedium = m3(14, 20, FontWeight.Normal, 0.25f),
    bodySmall = m3(12, 16, FontWeight.Normal, 0.4f),
    labelLarge = m3(14, 20, FontWeight.SemiBold, 0.1f),
    labelMedium = m3(12, 16, FontWeight.Medium, 0.5f),
    labelSmall = m3(11, 16, FontWeight.Medium, 0.5f)
)
