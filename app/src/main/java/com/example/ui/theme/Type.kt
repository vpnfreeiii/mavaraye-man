package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

/**
 * Vazirmatn is bundled as a single file (res/font/vazirmatn.ttf);
 * every weight maps to it and Android synthesizes the heavier weights.
 * Weights run one step heavier than Material defaults so Vazirmatn
 * reads wider and bolder (امین asked for a wider-looking font).
 * Persian-first: letterSpacing is 0 everywhere (tracking breaks Persian
 * letter joining) and line heights are generous so diacritics never clip.
 */
val VazirmatnFontFamily = FontFamily(
    Font(R.font.vazirmatn, FontWeight.Normal),
    Font(R.font.vazirmatn, FontWeight.Medium),
    Font(R.font.vazirmatn, FontWeight.SemiBold),
    Font(R.font.vazirmatn, FontWeight.Bold)
)

private fun vazir(
    weight: FontWeight,
    size: Int,
    lineHeight: Int
) = TextStyle(
    fontFamily = VazirmatnFontFamily,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = 0.sp
)

val Typography = Typography(
    displayLarge = vazir(FontWeight.Bold, 36, 48),
    displayMedium = vazir(FontWeight.Bold, 30, 40),
    displaySmall = vazir(FontWeight.Bold, 26, 36),
    headlineLarge = vazir(FontWeight.Bold, 24, 34),
    headlineMedium = vazir(FontWeight.Bold, 21, 30),
    headlineSmall = vazir(FontWeight.Bold, 19, 28),
    titleLarge = vazir(FontWeight.Bold, 20, 28),
    titleMedium = vazir(FontWeight.Bold, 17, 25),
    titleSmall = vazir(FontWeight.Bold, 15, 22),
    bodyLarge = vazir(FontWeight.Medium, 16, 27),
    bodyMedium = vazir(FontWeight.Medium, 14, 24),
    bodySmall = vazir(FontWeight.Medium, 12, 20),
    labelLarge = vazir(FontWeight.Bold, 14, 20),
    labelMedium = vazir(FontWeight.SemiBold, 12, 18),
    labelSmall = vazir(FontWeight.SemiBold, 11, 16)
)
