package com.example.ui.components

import android.graphics.Paint
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import com.example.ui.theme.LocalCosmicPalette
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
 * palette gradient outer ring, quiet inner circle with a gold sun dot.
 *
 * When [selectedIndex] (0 = Aries … 11 = Pisces) is set, the wheel
 * springs (shortest path) so that sign settles at the top, with a
 * pulsing glow on its segment. With no selection it drifts extremely
 * slowly (one revolution per 180s) when [animateRotation] is on.
 * Glyphs stay upright at their rotated positions, always readable.
 * Ring accents follow [LocalCosmicPalette]; element colors stay fixed.
 */
@Composable
fun ZodiacWheel(
    modifier: Modifier = Modifier,
    selectedIndex: Int? = null,
    animateRotation: Boolean = true
) {
    val palette = LocalCosmicPalette.current
    val dark = palette.dark
    val onSurface = palette.onBackground
    val outline = palette.outline
    val accent = palette.primary
    val ringColors = palette.borderGradient + palette.borderGradient.first()

    // One cumulative angle: springs to the selected sign, otherwise
    // drifts slowly. No jumps when selection appears or clears.
    val wheelAngle = remember { Animatable(0f) }
    LaunchedEffect(selectedIndex) {
        if (selectedIndex != null) {
            val desired = -selectedIndex * 30f
            val delta = ((desired - wheelAngle.value + 540f) % 360f) - 180f
            wheelAngle.animateTo(
                targetValue = wheelAngle.value + delta,
                animationSpec = spring(dampingRatio = 0.82f, stiffness = 90f)
            )
        }
    }
    LaunchedEffect(selectedIndex == null, animateRotation) {
        if (selectedIndex == null && animateRotation) {
            while (true) {
                wheelAngle.animateTo(
                    targetValue = wheelAngle.value + 360f,
                    animationSpec = tween(
                        durationMillis = 180_000,
                        easing = LinearEasing
                    )
                )
            }
        }
    }
    val angle = wheelAngle.value

    val transition = rememberInfiniteTransition(label = "zodiacWheel")
    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "selectedPulse"
    )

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
                    palette.secondary.copy(alpha = if (dark) 0.22f else 0.14f),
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
                // Wide soft glow + bright pulsing ring over the segment.
                drawArc(
                    color = accent.copy(alpha = 0.10f + 0.14f * pulse),
                    startAngle = startAngle + 1.2f,
                    sweepAngle = 30f - 2.4f,
                    useCenter = false,
                    topLeft = Offset(center.x - segmentRadius, center.y - segmentRadius),
                    size = Size(segmentRadius * 2f, segmentRadius * 2f),
                    style = Stroke(width = ringThickness * 1.35f, cap = StrokeCap.Butt)
                )
                drawArc(
                    color = accent.copy(alpha = 0.35f + 0.45f * pulse),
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
            brush = Brush.sweepGradient(ringColors, center),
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
                    palette.secondary.copy(alpha = if (dark) 0.20f else 0.10f),
                    Color.Transparent
                ),
                center = center,
                radius = innerRadius
            ),
            radius = innerRadius,
            center = center
        )
        drawCircle(
            color = accent.copy(alpha = 0.85f),
            radius = diameter * 0.016f + 2f,
            center = center
        )
        drawCircle(
            brush = Brush.sweepGradient(ringColors, center),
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
                glyphPaint.color = if (selected) {
                    accent.toArgb()
                } else {
                    onSurface.copy(alpha = if (dark) 0.92f else 0.85f).toArgb()
                }
                drawText(ZodiacGlyphs[i], gx, gy + baselineShift, glyphPaint)
            }
        }
    }
}
