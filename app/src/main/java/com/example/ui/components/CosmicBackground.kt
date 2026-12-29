package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalCosmicPalette
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * One precomputed star. [layer] 0 = far (many, tiny, faint, slowest),
 * 1 = mid, 2 = near (few, brighter, fastest, some with cross sparkle).
 * [temp] 0 = cool white, 1 = blue-white, 2 = warm gold.
 */
private data class Star(
    val x: Float,
    val y: Float,
    val radius: Float,
    val baseAlpha: Float,
    val phase: Float,
    val twinkleCycles: Int,
    val temp: Int,
    val layer: Int,
    val sparkle: Boolean
)

/**
 * Drift per layer in whole screen-widths/heights per 3600s clock cycle.
 * Integer cycles mean positions wrap seamlessly when the clock restarts.
 * Near layer ≈ 6px/s on a 1080px-wide screen: clearly alive over a few
 * seconds, still calm. Directions differ slightly per layer.
 */
private val LayerDriftX = floatArrayOf(7f, 13f, 21f)
private val LayerDriftY = floatArrayOf(1f, -2f, 3f)

private val NebulaCenterX = floatArrayOf(0.82f, 0.08f, 0.70f, 0.22f)
private val NebulaCenterY = floatArrayOf(0.10f, 0.34f, 0.78f, 0.96f)
private val NebulaRadii = floatArrayOf(0.62f, 0.52f, 0.58f, 0.44f)
private val NebulaPeriods = floatArrayOf(300f, 360f, 450f, 600f)
private val NebulaAlphasDark = floatArrayOf(0.17f, 0.13f, 0.11f, 0.08f)
private val NebulaAlphasLight = floatArrayOf(0.20f, 0.16f, 0.14f, 0.10f)

/** Deterministic starfield: same sky on every launch. */
private fun makeStars(): List<Star> {
    val random = Random(0xC051C)
    val stars = ArrayList<Star>(176)
    // Far layer: many faint pinpoints.
    repeat(95) {
        stars += Star(
            x = random.nextFloat(),
            y = random.nextFloat(),
            radius = 0.55f + random.nextFloat() * 0.75f,
            baseAlpha = 0.22f + random.nextFloat() * 0.38f,
            phase = random.nextFloat() * (2f * PI.toFloat()),
            twinkleCycles = 600 + random.nextInt(840),
            temp = when (random.nextFloat()) {
                in 0f..0.62f -> 0
                in 0.62f..0.82f -> 1
                else -> 2
            },
            layer = 0,
            sparkle = false
        )
    }
    // Mid layer.
    repeat(55) {
        stars += Star(
            x = random.nextFloat(),
            y = random.nextFloat(),
            radius = 0.9f + random.nextFloat() * 1.0f,
            baseAlpha = 0.38f + random.nextFloat() * 0.45f,
            phase = random.nextFloat() * (2f * PI.toFloat()),
            twinkleCycles = 600 + random.nextInt(840),
            temp = when (random.nextFloat()) {
                in 0f..0.55f -> 0
                in 0.55f..0.78f -> 1
                else -> 2
            },
            layer = 1,
            sparkle = false
        )
    }
    // Near layer: few, bright, a handful with a tiny 4-point sparkle.
    repeat(26) {
        val radius = 1.35f + random.nextFloat() * 1.45f
        stars += Star(
            x = random.nextFloat(),
            y = random.nextFloat(),
            radius = radius,
            baseAlpha = 0.62f + random.nextFloat() * 0.38f,
            phase = random.nextFloat() * (2f * PI.toFloat()),
            twinkleCycles = 600 + random.nextInt(840),
            temp = when (random.nextFloat()) {
                in 0f..0.48f -> 0
                in 0.48f..0.72f -> 1
                else -> 2
            },
            layer = 2,
            sparkle = radius > 2.25f && random.nextFloat() < 0.55f
        )
    }
    return stars
}

/** One scheduled shooting star inside the repeating 600s schedule. */
private data class ShootingStar(
    val startSec: Float,
    val durationSec: Float,
    val x0: Float,
    val y0: Float,
    val dirX: Float,
    val slope: Float,
    val travel: Float
)

/**
 * Pseudo-random but deterministic schedule: a small shooting star every
 * ~7–14s, 0.8–1.2s flight, random side/direction/slope. Repeats every
 * 600s (which divides the 3600s clock, so no jump on restart).
 */
private fun makeShootingStars(): List<ShootingStar> {
    val random = Random(0x54007)
    val events = ArrayList<ShootingStar>(64)
    var t = 3f + random.nextFloat() * 5f
    while (t < 596f) {
        val dirX = if (random.nextBoolean()) 1f else -1f
        events += ShootingStar(
            startSec = t,
            durationSec = 0.8f + random.nextFloat() * 0.4f,
            x0 = if (dirX > 0f) 0.05f + random.nextFloat() * 0.5f
            else 0.45f + random.nextFloat() * 0.5f,
            y0 = 0.04f + random.nextFloat() * 0.38f,
            dirX = dirX,
            slope = 0.45f + random.nextFloat() * 0.3f,
            travel = 0.30f + random.nextFloat() * 0.12f
        )
        t += 7f + random.nextFloat() * 7f
    }
    return events
}

private fun frac(value: Float): Float = value - floor(value)

/**
 * Full-bleed living sky, telescope / iPhone-Weather style:
 * palette gradient, extremely subtle drifting nebula glows with a slow
 * hue shift, and a 3-layer parallax starfield whose stars continuously
 * drift (near layer fastest), wrap seamlessly at the edges, and twinkle
 * gently — never blink. Occasionally a tiny soft shooting star crosses.
 *
 * One continuous clock (0..3600s, linear, restarting) drives everything;
 * all periods divide 3600s so the restart is invisible. Stars and the
 * shooting-star schedule are precomputed; per frame only a few gradient
 * brushes are allocated. Colors come from [LocalCosmicPalette], so theme
 * changes melt the sky into the new palette. Light mode is a daytime
 * galactic sky: dawn wash, sun glow, slow drifting clouds, faint
 * daytime stars and a barely-there shooting star.
 */
@Composable
fun CosmicBackground(modifier: Modifier = Modifier) {
    val palette = LocalCosmicPalette.current
    val dark = palette.dark
    val stars = remember { makeStars() }
    val shootingStars = remember { makeShootingStars() }

    val transition = rememberInfiniteTransition(label = "cosmicBackground")
    // Continuous time in seconds; one-direction drift, no ping-pong.
    val timeSec by transition.animateFloat(
        initialValue = 0f,
        targetValue = 3600f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3_600_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "skyClock"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val maxDim = maxOf(w, h)
        val t = timeSec
        val twoPi = 2f * PI.toFloat()

        // Base palette gradient.
        drawRect(brush = Brush.verticalGradient(palette.backgroundGradient))

        if (!dark) {
            // Daytime galactic sky: a soft dawn wash over the palette
            // gradient — sky blue up top melting into a warm horizon —
            // so light mode feels like morning in the same universe,
            // not a washed-out night sky.
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(
                        Color(0xFF7FC4FF).copy(alpha = 0.78f),
                        Color(0xFFBFE3FF).copy(alpha = 0.58f),
                        Color.Transparent,
                        Color(0xFFFFC95E).copy(alpha = 0.90f)
                    )
                )
            )

            // Sun glow in the top corner, warm and diffuse.
            val sunCenter = Offset(w * 0.82f, h * 0.13f)
            val sunRadius = maxDim * 0.55f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFC95E).copy(alpha = 0.90f),
                        Color(0xFFFFE0A3).copy(alpha = 0.45f),
                        Color.Transparent
                    ),
                    center = sunCenter,
                    radius = sunRadius
                ),
                radius = sunRadius,
                center = sunCenter
            )
            drawCircle(
                color = Color(0xFFFFC95E).copy(alpha = 0.95f),
                radius = maxDim * 0.048f,
                center = Offset(w * 0.82f, h * 0.13f)
            )
            drawCircle(
                color = Color(0xFFFFE3A3).copy(alpha = 0.55f),
                radius = maxDim * 0.062f,
                center = Offset(w * 0.82f, h * 0.13f),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = maxDim * 0.006f)
            )

            // Slow drifting clouds: soft white ellipses hugging the
            // top and bottom edges so text stays readable. Integer
            // drift cycles keep the wrap seamless on the sky clock.
            val cloudYs = floatArrayOf(0.06f, 0.13f, 0.88f, 0.95f, 0.20f)
            val cloudXs = floatArrayOf(0.15f, 0.72f, 0.30f, 0.82f, 0.48f)
            val cloudWs = floatArrayOf(0.85f, 0.65f, 0.95f, 0.70f, 0.55f)
            val cloudCycles = floatArrayOf(18f, 24f, 18f, 24f, 30f)
            for (i in cloudYs.indices) {
                val cx = frac(cloudXs[i] + cloudCycles[i] * t / 3600f) * (w * 1.6f) - w * 0.3f
                val cy = h * cloudYs[i] + sin(twoPi * t / 900f + i * 2.1f) * h * 0.006f
                val cw = w * cloudWs[i]
                val ch = h * 0.055f
                for (puff in 0 until 3) {
                    val puffCx = cx + (puff - 1) * cw * 0.24f
                    val puffCy = cy + if (puff == 1) -ch * 0.35f else ch * 0.12f
                    val puffW = cw * if (puff == 1) 0.52f else 0.42f
                    val puffH = ch * if (puff == 1) 1.25f else 0.95f
                    drawOval(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF9CC8EE).copy(alpha = 0.38f),
                                Color.Transparent
                            ),
                            center = Offset(puffCx, puffCy + puffH * 0.22f),
                            radius = puffW * 0.5f
                        ),
                        topLeft = Offset(puffCx - puffW * 0.5f, puffCy - puffH * 0.28f),
                        size = androidx.compose.ui.geometry.Size(puffW, puffH)
                    )
                    drawOval(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.92f),
                                Color(0xFFDCEEFF).copy(alpha = 0.45f),
                                Color.Transparent
                            ),
                            center = Offset(puffCx, puffCy),
                            radius = puffW * 0.5f
                        ),
                        topLeft = Offset(puffCx - puffW * 0.5f, puffCy - puffH * 0.5f),
                        size = androidx.compose.ui.geometry.Size(puffW, puffH)
                    )
                }
            }
        }

        // Nebula glows: very subtle, slow positional drift + hue shift
        // toward the next palette color. Periods divide the clock cycle.
        val nebulaAlphas = if (dark) NebulaAlphasDark else NebulaAlphasLight
        val nebulaColors = palette.nebulaColors
        for (i in 0 until 4) {
            val angle = twoPi * t / NebulaPeriods[i] + i * 1.7f
            val center = Offset(
                w * NebulaCenterX[i] + cos(angle) * w * 0.035f,
                h * NebulaCenterY[i] + sin(angle) * h * 0.02f
            )
            val hueMix = 0.5f + 0.5f * sin(twoPi * t / 900f + i * 1.3f)
            val color = lerp(
                nebulaColors[i % nebulaColors.size],
                nebulaColors[(i + 1) % nebulaColors.size],
                hueMix * 0.55f
            )
            val radius = maxDim * NebulaRadii[i]
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        color.copy(alpha = nebulaAlphas[i]),
                        Color.Transparent
                    ),
                    center = center,
                    radius = radius
                ),
                radius = radius,
                center = center
            )
        }

        // Stars: parallax drift with seamless wrap + gentle twinkle.
        val scale = (maxDim / 900f).coerceIn(0.7f, 1.6f)
        val alphaScale = if (dark) 1f else 0.52f
        val blueWhite = lerp(palette.starCool, Color(0xFFBFD9FF), 0.45f)
        for (star in stars) {
            val layer = star.layer
            val px = frac(star.x + LayerDriftX[layer] * t / 3600f) * w
            val py = frac(star.y + LayerDriftY[layer] * t / 3600f) * h
            val wave = 0.78f + 0.22f *
                sin(star.phase + twoPi * star.twinkleCycles * t / 3600f)
            val alpha = (star.baseAlpha * wave * alphaScale).coerceIn(0f, 1f)
            val color = when (star.temp) {
                2 -> palette.starWarm
                1 -> blueWhite
                else -> palette.starCool
            }
            val center = Offset(px, py)
            val r = star.radius * scale
            if (star.radius > 1.9f) {
                drawCircle(
                    color = color.copy(alpha = alpha * 0.14f),
                    radius = r * 3.1f,
                    center = center
                )
            }
            drawCircle(color = color.copy(alpha = alpha), radius = r, center = center)

            // Tiny 4-point cross sparkle on the brightest near stars.
            if (star.sparkle) {
                val sparkleAlpha = alpha * (if (dark) 0.5f else 0.35f)
                val arm = r * 3.6f
                val stroke = 1.1f * scale
                drawLine(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            color.copy(alpha = sparkleAlpha),
                            Color.Transparent
                        ),
                        start = Offset(px - arm, py),
                        end = Offset(px + arm, py)
                    ),
                    start = Offset(px - arm, py),
                    end = Offset(px + arm, py),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
                drawLine(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            color.copy(alpha = sparkleAlpha),
                            Color.Transparent
                        ),
                        start = Offset(px, py - arm),
                        end = Offset(px, py + arm)
                    ),
                    start = Offset(px, py - arm),
                    end = Offset(px, py + arm),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round
                )
            }
        }

        // Occasional tiny shooting star with a fading gradient trail.
        val cycleT = t % 600f
        for (event in shootingStars) {
            val local = cycleT - event.startSec
            if (local < 0f || local > event.durationSec) continue
            val p = local / event.durationSec
            val eased = p * (2f - p)
            val envelope = sin(PI.toFloat() * p).pow(0.7f)
            val travelPx = event.travel * w
            val head = Offset(
                event.x0 * w + event.dirX * travelPx * eased,
                event.y0 * h + travelPx * event.slope * eased
            )
            val norm = sqrt(1f + event.slope * event.slope)
            val trailPx = w * 0.14f * (0.55f + 0.45f * envelope)
            val tail = Offset(
                head.x - event.dirX / norm * trailPx,
                head.y - event.slope / norm * trailPx
            )
            val headAlpha = envelope * if (dark) 0.85f else 0.28f
            val meteorColor = lerp(palette.starCool, palette.starWarm, 0.35f)
            // Soft glow under the trail.
            drawLine(
                color = meteorColor.copy(alpha = headAlpha * 0.12f),
                start = tail,
                end = head,
                strokeWidth = 5f * scale,
                cap = StrokeCap.Round
            )
            drawLine(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        meteorColor.copy(alpha = headAlpha)
                    ),
                    start = tail,
                    end = head
                ),
                start = tail,
                end = head,
                strokeWidth = 2f * scale,
                cap = StrokeCap.Round
            )
            drawCircle(
                color = meteorColor.copy(alpha = headAlpha),
                radius = 2f * scale,
                center = head
            )
            break
        }
    }
}

/**
 * Spring entrance: fade + slide up + slight scale, with optional
 * stagger delay. No blur: a blur render effect over translucent
 * glass cards smeared dark bands under the text.
 * Wrap cards/sections: AnimatedEntrance(delayMillis = index * 60) { ... }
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
        animationSpec = CosmicMotion.entranceSpring,
        label = "entrance"
    )
    Box(
        modifier = modifier
            .graphicsLayer {
                alpha = progress.coerceIn(0f, 1f)
                translationY = (1f - progress) * 42f
                val s = 0.965f + 0.035f * progress
                scaleX = s
                scaleY = s
            }
    ) {
        content()
    }
}
