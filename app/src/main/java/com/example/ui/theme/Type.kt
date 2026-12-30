package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

/**
 * Vazirmatn real weight files are bundled in res/font so the
 * font-width setting visibly changes stroke thickness.
 * Weights run one step heavier than Material defaults so Vazirmatn
 * reads wider and bolder (امین asked for a wider-looking font).
 * Persian-first: letterSpacing is 0 everywhere (tracking breaks Persian
 * letter joining) and line heights are generous so diacritics never clip.
 */
val VazirmatnFontFamily = FontFamily(
    Font(R.font.vazirmatn_light, FontWeight.Light),
    Font(R.font.vazirmatn_regular, FontWeight.Normal),
    Font(R.font.vazirmatn_medium, FontWeight.Medium),
    Font(R.font.vazirmatn_semibold, FontWeight.SemiBold),
    Font(R.font.vazirmatn_bold, FontWeight.Bold),
    Font(R.font.vazirmatn_extrabold, FontWeight.ExtraBold)
)

private fun shiftedWeight(base: FontWeight, weightPercent: Int): FontWeight {
    val steps = listOf(
        FontWeight.Light, FontWeight.Normal, FontWeight.Medium,
        FontWeight.SemiBold, FontWeight.Bold, FontWeight.ExtraBold
    )
    val shift = ((weightPercent - 50) / 25.0).toInt()
    val index = (steps.indexOf(base) + shift).coerceIn(0, steps.lastIndex)
    return steps[index]
}

private fun vazir(
    weight: FontWeight,
    size: Int,
    lineHeight: Int,
    sizePercent: Int = 100,
    weightPercent: Int = 50
) = TextStyle(
    fontFamily = VazirmatnFontFamily,
    fontWeight = shiftedWeight(weight, weightPercent),
    fontSize = (size * sizePercent / 100f).sp,
    lineHeight = (lineHeight * sizePercent / 100f).sp,
    letterSpacing = 0.sp
)

fun cosmicTypography(
    sizePercent: Int = 100,
    weightPercent: Int = 50
): Typography {
    fun v(weight: FontWeight, size: Int, lineHeight: Int) =
        vazir(weight, size, lineHeight, sizePercent, weightPercent)
    return Typography(
    displayLarge = v(FontWeight.Bold, 36, 48),
    displayMedium = v(FontWeight.Bold, 30, 40),
    displaySmall = v(FontWeight.Bold, 26, 36),
    headlineLarge = v(FontWeight.Bold, 24, 34),
    headlineMedium = v(FontWeight.Bold, 21, 30),
    headlineSmall = v(FontWeight.Bold, 19, 28),
    titleLarge = v(FontWeight.Bold, 20, 28),
    titleMedium = v(FontWeight.Bold, 17, 25),
    titleSmall = v(FontWeight.Bold, 15, 22),
    bodyLarge = v(FontWeight.Medium, 16, 27),
    bodyMedium = v(FontWeight.Medium, 14, 24),
    bodySmall = v(FontWeight.Medium, 12, 20),
    labelLarge = v(FontWeight.Bold, 14, 20),
    labelMedium = v(FontWeight.SemiBold, 12, 18),
    labelSmall = v(FontWeight.SemiBold, 11, 16)
    )
}

val Typography = cosmicTypography()
