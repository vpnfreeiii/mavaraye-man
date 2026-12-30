package com.example.ui.theme

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp

/** Soft, premium rounding across the whole app (12–28dp). */
private val CosmicShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

/** Full Material3 scheme derived from a [CosmicPalette]. */
private fun schemeFromPalette(p: CosmicPalette): ColorScheme {
    val base = if (p.dark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = p.primary,
        onPrimary = p.onPrimary,
        primaryContainer = lerp(p.surface, p.primary, if (p.dark) 0.30f else 0.18f),
        onPrimaryContainer = p.onBackground,
        secondary = p.secondary,
        onSecondary = if (p.dark) lerp(p.background, Color.Black, 0.35f) else Color.White,
        secondaryContainer = lerp(p.surface, p.secondary, if (p.dark) 0.28f else 0.18f),
        onSecondaryContainer = p.onBackground,
        tertiary = p.tertiary,
        onTertiary = if (p.dark) lerp(p.background, Color.Black, 0.35f) else Color.White,
        tertiaryContainer = lerp(p.surface, p.tertiary, if (p.dark) 0.28f else 0.18f),
        onTertiaryContainer = p.onBackground,
        error = if (p.dark) Color(0xFFFFB4AB) else Color(0xFFBA1A1A),
        onError = if (p.dark) Color(0xFF690005) else Color.White,
        errorContainer = if (p.dark) Color(0xFF93000A) else Color(0xFFFFDAD6),
        onErrorContainer = if (p.dark) Color(0xFFFFDAD6) else Color(0xFF410002),
        background = p.background,
        onBackground = p.onBackground,
        surface = p.surface,
        onSurface = p.onBackground,
        surfaceVariant = p.surfaceVariant,
        onSurfaceVariant = p.onSurfaceVariant,
        surfaceTint = p.secondary,
        inverseSurface = p.onBackground,
        inverseOnSurface = p.background,
        inversePrimary = p.primary,
        outline = p.outline,
        outlineVariant = p.outlineVariant,
        scrim = Color.Black,
        surfaceBright = lerp(p.surface, p.onBackground, 0.10f),
        surfaceDim = lerp(p.surface, p.background, 0.45f),
        surfaceContainerLowest = lerp(p.background, Color.Black, if (p.dark) 0.35f else 0f),
        surfaceContainerLow = lerp(p.surface, p.background, 0.35f),
        surfaceContainer = p.surface,
        surfaceContainerHigh = lerp(p.surface, p.surfaceVariant, 0.55f),
        surfaceContainerHighest = p.surfaceVariant
    )
}

/**
 * App theme: selectable [CosmicThemeId] x dark/light. Switching theme
 * or mode crossfades every palette color over ~650ms so the whole
 * app (scheme, background, gradients) melts into the new look.
 */
@Composable
fun CosmicAbjadTheme(
    darkTheme: Boolean = true,
    themeId: CosmicThemeId = CosmicThemeId.GALACTIC,
    fontSizePercent: Int = 100,
    fontWeightPercent: Int = 50,
    content: @Composable () -> Unit
) {
    val target = remember(themeId, darkTheme) { cosmicPalette(themeId, darkTheme) }
    var from by remember { mutableStateOf(target) }
    val progress = remember { Animatable(1f) }

    LaunchedEffect(target) {
        if (from != target) {
            from = lerpPalette(from, target, progress.value)
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing)
            )
            from = target
        }
    }

    val palette = lerpPalette(from, target, progress.value)

    CompositionLocalProvider(LocalCosmicPalette provides palette) {
        MaterialTheme(
            colorScheme = schemeFromPalette(palette),
            typography = cosmicTypography(fontSizePercent, fontWeightPercent),
            shapes = CosmicShapes,
            content = content
        )
    }
}
