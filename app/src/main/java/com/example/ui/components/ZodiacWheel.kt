package com.example.ui.components

import android.graphics.Paint
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import com.example.ui.theme.CosmicBorderGradientColors
import com.example.ui.theme.CosmicGoldOnDark
import com.example.ui.theme.CosmicGoldOnLight
import com.example.ui.theme.ElementAir
import com.example.ui.theme.ElementEarth
import com.example.ui.theme.ElementFire
import com.example.ui.theme.ElementWater
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/** Aries → Pisces. U+FE0E forces text (not emoji) presentation. */
private val ZodiacGlyphs = listOf(
    "♈︎", "♉︎", "♊︎", "♋︎", "♌︎", "♍︎",
    "♎︎", "♏︎", "♐︎", "♑︎", "♒︎", "♓︎"
)

/** Fire, earth, air, water repeating from Aries. */
private val ZodiacElementColors = listOf(
    ElementFire, ElementEarth, ElementAir, ElementWater,
    ElementFire, ElementEarth, ElementAir, ElementWater,
    ElementFire, ElementEarth, ElementAir, ElementWater
)

/**
 * The twelve-sign zodiac wheel: element-tinted segments, upright glyphs,
 * gradient outer ring, quiet inner circle with a gold sun dot.
 *
 * The wheel turns extremely slowly (one revolution per 120s) when
 * [animateRotation] is on; glyphs stay upright at their rotated
 * positions so they are always readable. [selectedIndex] (0 = Aries …
 * 11 = Pisces) highlights that segment with a pulsing glow and a
 * brighter glyph. Adapts to dark/light via background luminance.
 */
@Composable
fun ZodiacWheel(
    modifier: Modifier = Modifier,
    selectedIndex: Int? = null,
    animateRotation: Boolean = true
) {
    val scheme = MaterialTheme.colorScheme
    val dark = scheme.background.luminance() < 0.5f
    val onSurface = scheme.onSurface
    val outline = scheme.outline

    val transition = rememberInfiniteTransition(label = "zodiacWheel")
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 120_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wheelRotation"
    )
    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "selectedPulse"
    )
    val angle = if (animateRotation) rotation else 0f

    val glyphPaint = remember {
        Paint().apply {
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        }
    }

    Canvas(modifier = modifier) {
        val diameter = min(size.width, size.height)
        val center = Offset(size.width / 2f, size.height / 2f)
        val outerRadius = diameter / 2f - 2f
        val ringThickness = diameter * 0.185f
        val segmentRadius = outerRadius - ringThickness / 2f
        val innerRadius = outerRadius - ringThickness

        // Soft halo behind the wheel.
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF6D28D9).copy(alpha = if (dark) 0.22f else 0.14f),
                    Color.Transparent
                ),
                center = center,
                radius = outerRadius * 1.08f
            ),
            radius = outerRadius * 1.08f,
            center = center
        )

        // Segments. Aries starts centered at the top (-90°).
        for (i in 0 until 12) {
            val startAngle = -90f - 15f + i * 30f + angle
            val element = ZodiacElementColors[i]
            val selected = selectedIndex == i
            val fillAlpha = when {
                selected -> 0.55f + 0.30f * pulse
                dark -> 0.26f
                else -> 0.20f
            }
            drawArc(
                color = element.copy(alpha = fillAlpha),
                startAngle = startAngle + 1.2f,
                sweepAngle = 30f - 2.4f,
                useCenter = false,
                topLeft = Offset(center.x - segmentRadius, center.y - segmentRadius),
                size = Size(segmentRadius * 2f, segmentRadius * 2f),
                style = Stroke(width = ringThickness, cap = StrokeCap.Butt)
            )
            if (selected) {
                // Pulsing glow ring over the selected segment.
                drawArc(
                    color = (if (dark) CosmicGoldOnDark else CosmicGoldOnLight)
                        .copy(alpha = 0.35f + 0.45f * pulse),
                    startAngle = startAngle + 1.2f,
                    sweepAngle = 30f - 2.4f,
                    useCenter = false,
                    topLeft = Offset(center.x - outerRadius, center.y - outerRadius),
                    size = Size(outerRadius * 2f, outerRadius * 2f),
                    style = Stroke(width = diameter * 0.012f + 2f)
                )
            }
        }

        // Separator ticks between segments.
        for (i in 0 until 12) {
            val rad = Math.toRadians((-90f - 15f + i * 30f + angle).toDouble())
            val from = Offset(
                center.x + (innerRadius * cos(rad)).toFloat(),
                center.y + (innerRadius * sin(rad)).toFloat()
            )
            val to = Offset(
                center.x + (outerRadius * cos(rad)).toFloat(),
                center.y + (outerRadius * sin(rad)).toFloat()
            )
            drawLine(
                color = outline.copy(alpha = if (dark) 0.55f else 0.7f),
                start = from,
                end = to,
                strokeWidth = 1.5f
            )
        }

        // Gradient outer ring + inner circle.
        drawCircle(
            brush = Brush.sweepGradient(CosmicBorderGradientColors, center),
            radius = outerRadius,
            center = center,
            style = Stroke(width = diameter * 0.010f + 1.5f)
        )
        drawCircle(
            color = outline.copy(alpha = if (dark) 0.6f else 0.8f),
            radius = innerRadius,
            center = center,
            style = Stroke(width = 1.5f)
        )

        // Inner disc: faint nebula wash + gold sun dot at the center.
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF6D28D9).copy(alpha = if (dark) 0.20f else 0.10f),
                    Color.Transparent
                ),
                center = center,
                radius = innerRadius
            ),
            radius = innerRadius,
            center = center
        )
        drawCircle(
            color = (if (dark) CosmicGoldOnDark else CosmicGoldOnLight)
                .copy(alpha = 0.85f),
            radius = diameter * 0.016f + 2f,
            center = center
        )
        drawCircle(
            brush = Brush.sweepGradient(CosmicBorderGradientColors, center),
            radius = diameter * 0.045f,
            center = center,
            style = Stroke(width = 1.5f)
        )

        // Glyphs: upright, positioned at each segment's rotated center.
        glyphPaint.textSize = diameter * 0.082f
        val fontMetrics = glyphPaint.fontMetrics
        val baselineShift = -(fontMetrics.ascent + fontMetrics.descent) / 2f
        with(drawContext.canvas.nativeCanvas) {
            for (i in 0 until 12) {
                val midAngle = -90f + i * 30f + angle
                val rad = Math.toRadians(midAngle.toDouble())
                val gx = center.x + (segmentRadius * cos(rad)).toFloat()
                val gy = center.y + (segmentRadius * sin(rad)).toFloat()
                val selected = selectedIndex == i
                glyphPaint.color = when {
                    selected && dark -> CosmicGoldOnDark.toArgb()
                    selected -> CosmicGoldOnLight.toArgb()
                    else -> onSurface.copy(alpha = if (dark) 0.92f else 0.85f).toArgb()
                }
                drawText(ZodiacGlyphs[i], gx, gy + baselineShift, glyphPaint)
            }
        }
    }
}
