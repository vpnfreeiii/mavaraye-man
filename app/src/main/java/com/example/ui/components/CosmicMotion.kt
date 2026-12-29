package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.CosmicGoldOnDark
import com.example.ui.theme.CosmicPurple
import kotlin.math.roundToInt

/**
 * Shared motion language (v2): iOS-grade springs everywhere.
 * Use these specs instead of ad-hoc tweens so the whole app moves
 * with one physical feel.
 */
object CosmicMotion {
    /** Screen / large surface transitions. */
    val screenSpring = spring<Float>(
        dampingRatio = 0.86f, stiffness = Spring.StiffnessMediumLow
    )
    /** Card entrances, result reveals. */
    val entranceSpring = spring<Float>(
        dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow
    )
    /** Buttons, chips, indicators — snappy with a hint of overshoot. */
    val pressSpring = spring<Float>(
        dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium
    )
    /** Indicator pills / tabs morphing between positions. */
    val indicatorSpring = spring<Float>(
        dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium
    )
    val countTween = tween<Int>(durationMillis = 950, easing = FastOutSlowInEasing)
}

/**
 * The channel seal (SOLTHEIAMENSIS) as a static, premium badge:
 * circular-clipped logo, double gold ring, soft violet glow.
 * Never rotates — it is the app's fixed emblem.
 */
@Composable
fun ChannelLogo(
    modifier: Modifier = Modifier,
    size: Dp = 96.dp,
    glow: Boolean = true
) {
    Box(
        modifier = modifier
            .size(size)
            .then(
                if (glow) Modifier.shadow(
                    elevation = 14.dp,
                    shape = CircleShape,
                    ambientColor = CosmicGoldOnDark.copy(alpha = 0.45f),
                    spotColor = CosmicPurple.copy(alpha = 0.55f)
                ) else Modifier
            )
            .clip(CircleShape)
            .background(Color(0xFFFCFAF6))
            .border(
                width = 2.dp,
                brush = Brush.linearGradient(
                    listOf(
                        Color(0xFFF3D27A), Color(0xFFC9A227),
                        Color(0xFF8A6D14), Color(0xFFF3D27A)
                    )
                ),
                shape = CircleShape
            )
    ) {
        Image(
            painter = painterResource(id = R.drawable.channel_logo),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

/** Animated integer count-up for scores and abjad totals. */
@Composable
fun AnimatedCountText(
    value: Int,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.headlineMedium,
    color: Color = MaterialTheme.colorScheme.onBackground,
    fontWeight: FontWeight? = FontWeight.Bold,
    format: (Int) -> String = { it.toString() }
) {
    val animated by animateIntAsState(
        targetValue = value,
        animationSpec = CosmicMotion.countTween,
        label = "countUp"
    )
    Text(
        text = format(animated),
        modifier = modifier,
        style = style,
        color = color,
        fontWeight = fontWeight
    )
}

/**
 * Slow, gentle levitation for hero glyphs / moon / planet motifs.
 * [amplitude] in px; period ~3.4s ping-pong. Cheap: one float.
 */
@Composable
fun Floaty(
    modifier: Modifier = Modifier,
    amplitude: Float = 7f,
    content: @Composable () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "floaty")
    val offset by transition.animateFloat(
        initialValue = -amplitude,
        targetValue = amplitude,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "floatyOffset"
    )
    Box(modifier = modifier.graphicsLayer { translationY = offset }) { content() }
}

/**
 * Diagonal light sweep that glides across a surface (buttons, hero
 * cards). Place inside a clipped Box, above the background.
 * One pass every ~3.6s with a rest gap; very cheap.
 */
@Composable
fun ShimmerSweep(modifier: Modifier = Modifier, alpha: Float = 0.22f) {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val progress by transition.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerProgress"
    )
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val band = w * 0.45f
        val x = progress * (w + band) - band
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.Transparent,
                    Color.White.copy(alpha = alpha),
                    Color.Transparent
                ),
                start = Offset(x, h),
                end = Offset(x + band, 0f)
            )
        )
    }
}

/**
 * Animated score/progress arc (0f..1f) with rounded caps and a faint
 * track — for compatibility scores and similar hero numbers.
 */
@Composable
fun ScoreArc(
    progress: Float,
    modifier: Modifier = Modifier,
    size: Dp = 132.dp,
    strokeWidth: Dp = 10.dp,
    colors: List<Color> = listOf(CosmicPurple, CosmicGoldOnDark),
    trackColor: Color = Color.White.copy(alpha = 0.14f)
) {
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessLow),
        label = "scoreArc"
    )
    Canvas(modifier = modifier.size(size)) {
        val stroke = strokeWidth.toPx()
        val inset = stroke / 2f + 2f
        val arcSize = Size(size.toPx() - inset * 2, size.toPx() - inset * 2)
        val topLeft = Offset(inset, inset)
        drawArc(
            color = trackColor,
            startAngle = -90f, sweepAngle = 360f, useCenter = false,
            topLeft = topLeft, size = arcSize,
            style = Stroke(width = stroke, cap = StrokeCap.Round)
        )
        if (animated > 0.001f) {
            drawArc(
                brush = Brush.sweepGradient(colors + colors.first()),
                startAngle = -90f, sweepAngle = 360f * animated, useCenter = false,
                topLeft = topLeft, size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }
    }
}

/** Press feedback: spring scale + slight lift shadow feel. */
@Composable
fun Modifier.pressScale(pressed: Boolean, pressedScale: Float = 0.955f): Modifier {
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = CosmicMotion.pressSpring,
        label = "pressScale"
    )
    return this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/** Small animated pixel offset helper for staggered list items. */
@Composable
fun Modifier.staggerOffset(visible: Boolean, index: Int): Modifier {
    val progress by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = spring(
            dampingRatio = 0.8f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "stagger$index"
    )
    return this
        .offset { IntOffset(0, ((1f - progress) * 36f).roundToInt()) }
        .graphicsLayer { alpha = progress }
}
