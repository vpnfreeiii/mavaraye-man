package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * «ماورای من» — galactic, magical, clean, premium palette.
 *
 * Dark: near-black indigo/violet space, nebula violet/magenta,
 *       starlight cyan/teal, warm gold.
 * Light: luminous pearl/lavender with deep violet + antique gold text.
 *
 * Contrast note: the legacy accent names (CosmicGold, CosmicPurple,
 * StarlightCyan, Element*, status colors) are used directly as text/icon
 * colors in BOTH themes across the app, so each one is a mid-tone that
 * stays readable on near-black indigo AND on pearl/white. Pure bright
 * variants live in the *Light / *OnDark tokens (dark surfaces only),
 * deep variants in *Dark / *OnLight (light surfaces only).
 */

// ---------------------------------------------------------------- gold
/** Mid-tone warm gold: readable as text/icon on dark and on pearl. */
val CosmicGold = Color(0xFF9C7308)
val CosmicGoldDark = Color(0xFF7A5800)
val CosmicGoldLight = Color(0xFFF2CE6B)
/** Bright gold for dark surfaces / gradients only — never text on light. */
val CosmicGoldOnDark = Color(0xFFF5C542)
/** Antique gold for light surfaces. */
val CosmicGoldOnLight = Color(0xFF7A5800)

// -------------------------------------------------------------- violet
/** Nebula violet, readable on both themes. */
val CosmicPurple = Color(0xFF7F4FF0)
val CosmicPurpleDark = Color(0xFF5B21B6)
val CosmicPurpleLight = Color(0xFFB79CFF)
val CosmicPurpleOnDark = Color(0xFFA78BFA)
val CosmicPurpleOnLight = Color(0xFF5B21B6)

// ------------------------------------------------- nebula / starlight
val NebulaMagenta = Color(0xFFC026D3)
val NebulaMagentaOnDark = Color(0xFFE879F9)
val NebulaPink = Color(0xFFDB2777)
val NebulaIndigo = Color(0xFF4338CA)
/** Mid-tone cyan, readable on both themes. */
val StarlightCyan = Color(0xFF0891B2)
val StarlightCyanOnDark = Color(0xFF67E8F9)
val StarlightTeal = Color(0xFF0F766E)
val StarlightTealOnDark = Color(0xFF2DD4BF)

// ------------------------------------------------------------ surfaces
val CosmicDeepBackground = Color(0xFF070512)
val CosmicDarkSurface = Color(0xFF120C26)
val CosmicDarkSurfaceVariant = Color(0xFF1E1738)
val CosmicDarkBorder = Color(0xFF372C5C)

val CosmicLightBackground = Color(0xFFF6F1FF)
val CosmicLightSurface = Color(0xFFFFFBFF)
val CosmicLightSurfaceVariant = Color(0xFFEBE1FA)
val CosmicLightBorder = Color(0xFFC9B8E8)

// ------------------------------------------------------- energy status
val HighFrequencySadGreen = Color(0xFF047857)
val HighFrequencySadGreenBg = Color(0xFF064E3B)
val LowFrequencyNahsRed = Color(0xFFDC2626)
val LowFrequencyNahsRedBg = Color(0xFF7F1D1D)
val NeutralMotaadelAmber = Color(0xFFB45309)
val NeutralMotaadelAmberBg = Color(0xFF78350F)

// -------------------------------------------------------------- elements
val ElementFire = Color(0xFFEA580C)
val ElementEarth = Color(0xFF4D7C0F)
val ElementAir = Color(0xFF0891B2)
val ElementWater = Color(0xFF4F46E5)

// ------------------------------------------------------------- gradients
/** Signature border/ring gradient: gold → violet → cyan. */
val CosmicBorderGradientColors = listOf(
    CosmicGoldOnDark,
    CosmicPurpleOnDark,
    StarlightCyanOnDark
)

/** Primary action gradient: violet → magenta → warm gold. */
val CosmicActionGradientColors = listOf(
    Color(0xFF6D28D9),
    NebulaMagenta,
    Color(0xFFD97706)
)

/** Deep-space backdrop gradient (dark theme). */
val CosmicSpaceGradientColors = listOf(
    Color(0xFF0D0724),
    CosmicDeepBackground,
    Color(0xFF12041F)
)

/** Pearl-lavender backdrop gradient (light theme). */
val CosmicPearlGradientColors = listOf(
    Color(0xFFFBF8FF),
    CosmicLightBackground,
    Color(0xFFE9E2FB)
)

val CosmicBorderBrush: Brush = Brush.linearGradient(CosmicBorderGradientColors)
val CosmicActionBrush: Brush = Brush.linearGradient(CosmicActionGradientColors)
