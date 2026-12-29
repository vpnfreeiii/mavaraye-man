package com.example.ui.theme

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp

/**
 * Selectable app themes. Every theme has a dark and a light variant
 * and works with the existing dark-mode toggle. GALACTIC is the
 * default and matches the original galactic redesign.
 */
enum class CosmicThemeId(val nameFa: String, val nameEn: String) {
    GALACTIC("کهکشانی", "Galactic"),
    TIAM_SEAL("مهر تیام", "Tiam Seal"),
    NEBULA("سحابی بنفش", "Nebula"),
    COSMIC_TEAL("فیروزه کیهانی", "Cosmic Teal"),
    SOLAR_CRIMSON("خورشید سرخ", "Solar Crimson"),
    EMERALD_NIGHT("زمرد شب", "Emerald Night");

    companion object {
        fun fromName(name: String?): CosmicThemeId =
            entries.firstOrNull { it.name == name } ?: GALACTIC
    }
}

/**
 * Everything visual that follows the selected theme: Material scheme
 * seeds, gradients for background/cards/buttons, nebula glow colors
 * and star tints. Components read [LocalCosmicPalette] instead of
 * hard-coded tokens so a theme change recolors the whole app.
 */
data class CosmicPalette(
    val id: CosmicThemeId,
    val dark: Boolean,
    val primary: Color,
    val onPrimary: Color,
    val secondary: Color,
    val tertiary: Color,
    val background: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val onBackground: Color,
    val onSurfaceVariant: Color,
    val outline: Color,
    val outlineVariant: Color,
    /** Vertical page background gradient. */
    val backgroundGradient: List<Color>,
    /** Primary action button gradient (deep enough for white text). */
    val actionGradient: List<Color>,
    /** Hairline card border gradient. */
    val borderGradient: List<Color>,
    /** Four drifting nebula glow colors for CosmicBackground. */
    val nebulaColors: List<Color>,
    val starWarm: Color,
    val starCool: Color
)

val LocalCosmicPalette = compositionLocalOf {
    cosmicPalette(CosmicThemeId.GALACTIC, dark = true)
}

private fun c(hex: Long) = Color(hex)

fun cosmicPalette(id: CosmicThemeId, dark: Boolean): CosmicPalette = when (id) {
    CosmicThemeId.GALACTIC -> if (dark) CosmicPalette(
        id, true,
        primary = c(0xFFF5C542), onPrimary = c(0xFF2A1D00),
        secondary = c(0xFFA78BFA), tertiary = c(0xFF67E8F9),
        background = c(0xFF070512), surface = c(0xFF120C26),
        surfaceVariant = c(0xFF1E1738), onBackground = c(0xFFF1EBFF),
        onSurfaceVariant = c(0xFFCFC3E6), outline = c(0xFF8A7BB5),
        outlineVariant = c(0xFF372C5C),
        backgroundGradient = listOf(c(0xFF070512), c(0xFF120C26), c(0xFF1B0F38)),
        actionGradient = listOf(c(0xFF6D28D9), c(0xFFA21CAF), c(0xFFB45309)),
        borderGradient = listOf(c(0xFFF5C542), c(0xFFA78BFA), c(0xFF67E8F9)),
        nebulaColors = listOf(c(0xFF6D28D9), c(0xFFC026D3), c(0xFF0E7490), c(0xFFB45309)),
        starWarm = c(0xFFFFE3A3), starCool = Color.White
    ) else CosmicPalette(
        id, false,
        primary = c(0xFF5B21B6), onPrimary = Color.White,
        secondary = c(0xFF7A5800), tertiary = c(0xFF0E6E8C),
        background = c(0xFFF6F1FF), surface = c(0xFFFFFBFF),
        surfaceVariant = c(0xFFEBE1FA), onBackground = c(0xFF211733),
        onSurfaceVariant = c(0xFF4E4266), outline = c(0xFF7D6CA3),
        outlineVariant = c(0xFFC9B8E8),
        backgroundGradient = listOf(c(0xFFFDFBFF), c(0xFFF3ECFE), c(0xFFE9DEFB)),
        actionGradient = listOf(c(0xFF6D28D9), c(0xFFA21CAF), c(0xFF92400E)),
        borderGradient = listOf(c(0xFFB8860B), c(0xFF7F4FF0), c(0xFF0891B2)),
        nebulaColors = listOf(c(0xFFB79CFF), c(0xFFF0A6F5), c(0xFFA5E3F5), c(0xFFFFE3A3)),
        starWarm = c(0xFFB45309), starCool = c(0xFF6D28D9)
    )

    CosmicThemeId.TIAM_SEAL -> if (dark) CosmicPalette(
        id, true,
        primary = c(0xFFF5C542), onPrimary = c(0xFF241A00),
        secondary = c(0xFFF5F0E6), tertiary = c(0xFFC9A227),
        background = c(0xFF050505), surface = c(0xFF111110),
        surfaceVariant = c(0xFF1D1B16), onBackground = c(0xFFF7F2E7),
        onSurfaceVariant = c(0xFFD8CFBB), outline = c(0xFF9A8B64),
        outlineVariant = c(0xFF3A3423),
        backgroundGradient = listOf(c(0xFF050505), c(0xFF100E0A), c(0xFF1A1508)),
        actionGradient = listOf(c(0xFF6B4E00), c(0xFFA67C00), c(0xFF54400A)),
        borderGradient = listOf(c(0xFFF3D27A), c(0xFFC9A227), c(0xFFF5F0E6)),
        nebulaColors = listOf(c(0xFF8A6D14), c(0xFF5C4A12), c(0xFF3A3423), c(0xFFB45309)),
        starWarm = c(0xFFFFE3A3), starCool = c(0xFFF5F0E6)
    ) else CosmicPalette(
        id, false,
        primary = c(0xFF171410), onPrimary = c(0xFFF7F2E7),
        secondary = c(0xFF7A5800), tertiary = c(0xFF8A6D14),
        background = c(0xFFFAF7EF), surface = c(0xFFFFFFFF),
        surfaceVariant = c(0xFFEFE7D6), onBackground = c(0xFF171410),
        onSurfaceVariant = c(0xFF55492E), outline = c(0xFF8A7A52),
        outlineVariant = c(0xFFD9CBA6),
        backgroundGradient = listOf(c(0xFFFFFEF9), c(0xFFFAF3E2), c(0xFFF1E5C8)),
        actionGradient = listOf(c(0xFF171410), c(0xFF3A2E0A), c(0xFF7A5800)),
        borderGradient = listOf(c(0xFF171410), c(0xFFB8860B), c(0xFF7A5800)),
        nebulaColors = listOf(c(0xFFE8D5A3), c(0xFFD9CBA6), c(0xFFF3D27A), c(0xFFEFE7D6)),
        starWarm = c(0xFF8A6D14), starCool = c(0xFF171410)
    )

    CosmicThemeId.NEBULA -> if (dark) CosmicPalette(
        id, true,
        primary = c(0xFFF0ABFC), onPrimary = c(0xFF3B0764),
        secondary = c(0xFFE879F9), tertiary = c(0xFFA78BFA),
        background = c(0xFF12041F), surface = c(0xFF1E0A33),
        surfaceVariant = c(0xFF2E1247), onBackground = c(0xFFFBEAFF),
        onSurfaceVariant = c(0xFFE3C6F2), outline = c(0xFFB07CC6),
        outlineVariant = c(0xFF4A2566),
        backgroundGradient = listOf(c(0xFF12041F), c(0xFF22083D), c(0xFF360B4D)),
        actionGradient = listOf(c(0xFF7E22CE), c(0xFFA21CAF), c(0xFFBE185D)),
        borderGradient = listOf(c(0xFFF0ABFC), c(0xFFE879F9), c(0xFFA78BFA)),
        nebulaColors = listOf(c(0xFF9333EA), c(0xFFC026D3), c(0xFFDB2777), c(0xFF6D28D9)),
        starWarm = c(0xFFFBCFE8), starCool = Color.White
    ) else CosmicPalette(
        id, false,
        primary = c(0xFFA21CAF), onPrimary = Color.White,
        secondary = c(0xFF7E22CE), tertiary = c(0xFFBE185D),
        background = c(0xFFFDF4FF), surface = c(0xFFFFFBFF),
        surfaceVariant = c(0xFFF5D0FE), onBackground = c(0xFF3B0764),
        onSurfaceVariant = c(0xFF6B21A8), outline = c(0xFFC026D3),
        outlineVariant = c(0xFFF0ABFC),
        backgroundGradient = listOf(c(0xFFFFFBFF), c(0xFFFDF4FF), c(0xFFF5D0FE)),
        actionGradient = listOf(c(0xFF7E22CE), c(0xFFA21CAF), c(0xFFBE185D)),
        borderGradient = listOf(c(0xFFA21CAF), c(0xFFDB2777), c(0xFF7E22CE)),
        nebulaColors = listOf(c(0xFFF0ABFC), c(0xFFF9A8D4), c(0xFFD8B4FE), c(0xFFFBCFE8)),
        starWarm = c(0xFFBE185D), starCool = c(0xFFA21CAF)
    )

    CosmicThemeId.COSMIC_TEAL -> if (dark) CosmicPalette(
        id, true,
        primary = c(0xFF2DD4BF), onPrimary = c(0xFF04211D),
        secondary = c(0xFF67E8F9), tertiary = c(0xFFF5C542),
        background = c(0xFF02181C), surface = c(0xFF06262C),
        surfaceVariant = c(0xFF0B3740), onBackground = c(0xFFE6FFFA),
        onSurfaceVariant = c(0xFFB2E4DE), outline = c(0xFF5FA8A0),
        outlineVariant = c(0xFF174A52),
        backgroundGradient = listOf(c(0xFF02181C), c(0xFF04272E), c(0xFF063A42)),
        actionGradient = listOf(c(0xFF0F766E), c(0xFF0E7490), c(0xFF155E75)),
        borderGradient = listOf(c(0xFF2DD4BF), c(0xFF67E8F9), c(0xFFF5C542)),
        nebulaColors = listOf(c(0xFF0F766E), c(0xFF0891B2), c(0xFF155E75), c(0xFFB45309)),
        starWarm = c(0xFFFFE3A3), starCool = c(0xFFCCFBF1)
    ) else CosmicPalette(
        id, false,
        primary = c(0xFF0F766E), onPrimary = Color.White,
        secondary = c(0xFF0369A1), tertiary = c(0xFF7A5800),
        background = c(0xFFEFFCF9), surface = c(0xFFFFFFFF),
        surfaceVariant = c(0xFFCCFBF1), onBackground = c(0xFF04211D),
        onSurfaceVariant = c(0xFF335E58), outline = c(0xFF5FA8A0),
        outlineVariant = c(0xFF99E5D8),
        backgroundGradient = listOf(c(0xFFFFFFFF), c(0xFFEFFCF9), c(0xFFCCFBF1)),
        actionGradient = listOf(c(0xFF0F766E), c(0xFF0E7490), c(0xFF0369A1)),
        borderGradient = listOf(c(0xFF0F766E), c(0xFF0891B2), c(0xFFB8860B)),
        nebulaColors = listOf(c(0xFF99E5D8), c(0xFFA5E3F5), c(0xFFCCFBF1), c(0xFFFFE3A3)),
        starWarm = c(0xFFB45309), starCool = c(0xFF0F766E)
    )

    CosmicThemeId.SOLAR_CRIMSON -> if (dark) CosmicPalette(
        id, true,
        primary = c(0xFFFB923C), onPrimary = c(0xFF431407),
        secondary = c(0xFFF87171), tertiary = c(0xFFF5C542),
        background = c(0xFF1A0505), surface = c(0xFF2A0D0D),
        surfaceVariant = c(0xFF3D1512), onBackground = c(0xFFFFF1E6),
        onSurfaceVariant = c(0xFFF2C9B8), outline = c(0xFFC07A5F),
        outlineVariant = c(0xFF5C2A1E),
        backgroundGradient = listOf(c(0xFF1A0505), c(0xFF2E0A06), c(0xFF451407)),
        actionGradient = listOf(c(0xFF991B1B), c(0xFFC2410C), c(0xFF92400E)),
        borderGradient = listOf(c(0xFFFB923C), c(0xFFF87171), c(0xFFF5C542)),
        nebulaColors = listOf(c(0xFFB91C1C), c(0xFFEA580C), c(0xFF92400E), c(0xFF7F1D1D)),
        starWarm = c(0xFFFFE3A3), starCool = c(0xFFFFE4D6)
    ) else CosmicPalette(
        id, false,
        primary = c(0xFFB91C1C), onPrimary = Color.White,
        secondary = c(0xFFC2410C), tertiary = c(0xFF92400E),
        background = c(0xFFFFF7ED), surface = c(0xFFFFFBF5),
        surfaceVariant = c(0xFFFFEDD5), onBackground = c(0xFF431407),
        onSurfaceVariant = c(0xFF7C3A21), outline = c(0xFFC07A5F),
        outlineVariant = c(0xFFFDBA74),
        backgroundGradient = listOf(c(0xFFFFFBF5), c(0xFFFFF7ED), c(0xFFFFEDD5)),
        actionGradient = listOf(c(0xFF991B1B), c(0xFFC2410C), c(0xFF92400E)),
        borderGradient = listOf(c(0xFFB91C1C), c(0xFFEA580C), c(0xFFB8860B)),
        nebulaColors = listOf(c(0xFFFDBA74), c(0xFFFCA5A5), c(0xFFFFE3A3), c(0xFFFFEDD5)),
        starWarm = c(0xFFC2410C), starCool = c(0xFFB91C1C)
    )

    CosmicThemeId.EMERALD_NIGHT -> if (dark) CosmicPalette(
        id, true,
        primary = c(0xFF34D399), onPrimary = c(0xFF022C22),
        secondary = c(0xFFA3E635), tertiary = c(0xFFF5C542),
        background = c(0xFF02120B), surface = c(0xFF06231A),
        surfaceVariant = c(0xFF0B3527), onBackground = c(0xFFE7FFF3),
        onSurfaceVariant = c(0xFFB5E3CC), outline = c(0xFF5FA88A),
        outlineVariant = c(0xFF174A36),
        backgroundGradient = listOf(c(0xFF02120B), c(0xFF04241A), c(0xFF063A2A)),
        actionGradient = listOf(c(0xFF065F46), c(0xFF047857), c(0xFF3F6212)),
        borderGradient = listOf(c(0xFF34D399), c(0xFFA3E635), c(0xFFF5C542)),
        nebulaColors = listOf(c(0xFF047857), c(0xFF65A30D), c(0xFF0F766E), c(0xFFB45309)),
        starWarm = c(0xFFFFE3A3), starCool = c(0xFFD1FAE5)
    ) else CosmicPalette(
        id, false,
        primary = c(0xFF047857), onPrimary = Color.White,
        secondary = c(0xFF3F6212), tertiary = c(0xFF7A5800),
        background = c(0xFFF0FDF4), surface = c(0xFFFFFFFF),
        surfaceVariant = c(0xFFD1FAE5), onBackground = c(0xFF022C22),
        onSurfaceVariant = c(0xFF33594A), outline = c(0xFF5FA88A),
        outlineVariant = c(0xFFA7E8C5),
        backgroundGradient = listOf(c(0xFFFFFFFF), c(0xFFF0FDF4), c(0xFFD1FAE5)),
        actionGradient = listOf(c(0xFF065F46), c(0xFF047857), c(0xFF3F6212)),
        borderGradient = listOf(c(0xFF047857), c(0xFF65A30D), c(0xFFB8860B)),
        nebulaColors = listOf(c(0xFFA7E8C5), c(0xFFD9F99D), c(0xFFCCFBF1), c(0xFFFFE3A3)),
        starWarm = c(0xFFB45309), starCool = c(0xFF047857)
    )
}

/** Smooth crossfade between palettes when theme/mode changes. */
fun lerpPalette(from: CosmicPalette, to: CosmicPalette, fraction: Float): CosmicPalette {
    if (fraction <= 0f) return from
    if (fraction >= 1f) return to
    fun l(a: Color, b: Color) = lerp(a, b, fraction)
    fun ll(a: List<Color>, b: List<Color>) = a.zip(b) { x, y -> lerp(x, y, fraction) }
    return to.copy(
        primary = l(from.primary, to.primary),
        onPrimary = l(from.onPrimary, to.onPrimary),
        secondary = l(from.secondary, to.secondary),
        tertiary = l(from.tertiary, to.tertiary),
        background = l(from.background, to.background),
        surface = l(from.surface, to.surface),
        surfaceVariant = l(from.surfaceVariant, to.surfaceVariant),
        onBackground = l(from.onBackground, to.onBackground),
        onSurfaceVariant = l(from.onSurfaceVariant, to.onSurfaceVariant),
        outline = l(from.outline, to.outline),
        outlineVariant = l(from.outlineVariant, to.outlineVariant),
        backgroundGradient = ll(from.backgroundGradient, to.backgroundGradient),
        actionGradient = ll(from.actionGradient, to.actionGradient),
        borderGradient = ll(from.borderGradient, to.borderGradient),
        nebulaColors = ll(from.nebulaColors, to.nebulaColors),
        starWarm = l(from.starWarm, to.starWarm),
        starCool = l(from.starCool, to.starCool)
    )
}
