package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.graphicsLayer
import com.example.ui.theme.CosmicPearlGradientColors
import com.example.ui.theme.CosmicSpaceGradientColors
import com.example.ui.theme.NebulaMagenta
import com.example.ui.theme.NebulaMagentaOnDark
import com.example.ui.theme.StarlightCyanOnDark
import com.example.ui.theme.StarlightTealOnDark
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

private data class Star(
    val x: Float,          // 0..1 of width
    val y: Float,          // 0..1 of height
    val radius: Float,     // px-ish, scaled by density factor in draw
    val phase: Float,      // twinkle phase 0..2π
    val speed: Float,      // twinkle speed multiplier
    val warm: Boolean      // gold-tinted vs white/cyan
)

/** Deterministic starfield: same sky on every launch, no flicker on recompose. */
private fun makeStars(count: Int = 120): List<Star> {
    val random = Random(0xC051C)
    return List(count) {
        Star(
            x = random.nextFloat(),
            y = random.nextFloat(),
            radius = 0.8f + random.nextFloat() * 1.9f,
            phase = random.nextFloat() * (2f * PI.toFloat()),
            speed = 0.6f + random.nextFloat() * 1.1f,
            warm = random.nextFloat() < 0.22f
        )
    }
}

/**
 * Full-bleed galactic backdrop: vertical space/pearl gradient, soft
 * nebula radial glows that drift very slowly, and a twinkling starfield.
 * Adapts to the current theme via background luminance — deep space in
 * dark mode, pearl lavender with faint violet stars in light mode.
 *
 * Place it behind content, e.g. Box { CosmicBackground(Modifier.fillMaxSize()); content }.
 * Cheap: 120 stars, all state remembered, nothing allocated per frame
 * beyond the gradient brushes (which depend on size).
 */
@Composable
fun CosmicBackground(modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val dark = scheme.background.luminance() < 0.5f
    val stars = remember { makeStars() }

    val transition = rememberInfiniteTransition(label = "cosmicBackground")
    // Twinkle clock: 0..1 over 7s, ping-pong.
    val twinkle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "twinkle"
    )
    // Nebula drift clock: 0..1 over 36s, ping-pong.
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 36000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "drift"
    )

    val violetGlow = if (dark) Color(0xFF6D28D9) else Color(0xFFB79CFF)
    val magentaGlow = if (dark) NebulaMagenta else Color(0xFFF0A6F5)
    val cyanGlow = if (dark) Color(0xFF0E7490) else Color(0xFFA5E3F5)
    val goldGlow = if (dark) Color(0xFFB45309) else Color(0xFFFFE3A3)
    val nebulaAlpha = if (dark) 0.34f else 0.30f

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val maxDim = maxOf(w, h)

        // Base gradient.
        drawRect(
            brush = Brush.verticalGradient(
                if (dark) CosmicSpaceGradientColors else CosmicPearlGradientColors
            )
        )

        // Drifting nebula glows (radial, fading to transparent).
        val dx = (drift - 0.5f) * w * 0.10f
        val dy = (drift - 0.5f) * h * 0.06f
        fun nebula(center: Offset, radius: Float, color: Color, alpha: Float) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(color.copy(alpha = alpha), Color.Transparent),
                    center = center,
                    radius = radius
                ),
                radius = radius,
                center = center
            )
        }
        nebula(Offset(w * 0.82f + dx, h * 0.10f + dy), maxDim * 0.62f, violetGlow, nebulaAlpha)
        nebula(Offset(w * 0.08f - dx, h * 0.34f - dy), maxDim * 0.52f, magentaGlow, nebulaAlpha * 0.72f)
        nebula(Offset(w * 0.70f - dy, h * 0.78f + dx), maxDim * 0.58f, cyanGlow, nebulaAlpha * 0.62f)
        nebula(Offset(w * 0.22f + dy, h * 0.96f - dx), maxDim * 0.44f, goldGlow, nebulaAlpha * 0.45f)

        // Stars.
        val time = twinkle * 2f * PI.toFloat()
        val scale = (maxDim / 900f).coerceIn(0.7f, 1.6f)
        for (star in stars) {
            val wave = 0.55f + 0.45f * sin(time * star.speed + star.phase)
            val alpha = if (dark) {
                (0.25f + 0.75f * wave).coerceIn(0f, 1f)
            } else {
                (0.10f + 0.30f * wave).coerceIn(0f, 1f)
            }
            val color = when {
                dark && star.warm -> Color(0xFFFFE3A3)
                dark -> Color.White
                star.warm -> Color(0xFFB45309)
                else -> Color(0xFF6D28D9)
            }
            val center = Offset(star.x * w, star.y * h)
            val r = star.radius * scale
            // Soft halo on the brighter stars.
            if (star.radius > 2.0f) {
                drawCircle(
                    color = color.copy(alpha = alpha * 0.16f),
                    radius = r * 3.2f,
                    center = center
                )
            }
            drawCircle(color = color.copy(alpha = alpha), radius = r, center = center)
        }

        // A few accent sparkles in cyan/magenta (dark) for depth.
        if (dark) {
            drawCircle(
                color = StarlightCyanOnDark.copy(alpha = 0.5f),
                radius = 1.6f * scale,
                center = Offset(w * 0.64f, h * 0.22f)
            )
            drawCircle(
                color = NebulaMagentaOnDark.copy(alpha = 0.45f),
                radius = 1.4f * scale,
                center = Offset(w * 0.30f, h * 0.55f)
            )
            drawCircle(
                color = StarlightTealOnDark.copy(alpha = 0.4f),
                radius = 1.3f * scale,
                center = Offset(w * 0.88f, h * 0.62f)
            )
        }
    }
}

/**
 * Gentle entrance: fade + slide up + slight scale, with optional stagger
 * delay. Wrap cards/sections: AnimatedEntrance(delayMillis = index * 60) { ... }
 */
@Composable
fun AnimatedEntrance(
    delayMillis: Int = 0,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (delayMillis > 0) delay(delayMillis.toLong())
        visible = true
    }
    val progress by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 520),
        label = "entrance"
    )
    Box(
        modifier = modifier.graphicsLayer {
            alpha = progress
            translationY = (1f - progress) * 42f
            val s = 0.97f + 0.03f * progress
            scaleX = s
            scaleY = s
        }
    ) {
        content()
    }
}
