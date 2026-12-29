package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalCosmicPalette

private val CardShape = RoundedCornerShape(24.dp)

/** Seal gold used for the inner ring motif (theme-independent). */
private val SealGold = Color(0xFFC9A227)

/**
 * Glassmorphism card: translucent surface over the cosmic backdrop,
 * hairline palette gradient border, inner top highlight, 24dp corners,
 * soft palette-tinted shadow. Clickable cards spring-scale on press.
 * Colors follow [LocalCosmicPalette] in both dark and light mode.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = LocalCosmicPalette.current
    val dark = palette.dark
    val glassBrush = Brush.linearGradient(
        colors = if (dark) {
            listOf(
                Color.White.copy(alpha = 0.14f),
                Color.White.copy(alpha = 0.08f),
                palette.secondary.copy(alpha = 0.12f)
            )
        } else {
            listOf(
                Color.White.copy(alpha = 0.72f),
                Color.White.copy(alpha = 0.45f),
                palette.secondary.copy(alpha = 0.07f)
            )
        }
    )
    val borderBrush = Brush.linearGradient(
        colors = palette.borderGradient.map {
            it.copy(alpha = if (dark) 0.38f else 0.55f)
        }
    )

    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    var cardModifier = modifier
        .then(
            if (onClick != null) {
                Modifier.pressScale(pressed = pressed, pressedScale = 0.975f)
            } else {
                Modifier
            }
        )
        .shadow(
            elevation = if (dark) 4.dp else 3.dp,
            shape = CardShape,
            ambientColor = palette.secondary.copy(alpha = 0.20f),
            spotColor = palette.secondary.copy(alpha = 0.20f)
        )
        .clip(CardShape)
        .background(glassBrush)
        .border(width = 1.dp, brush = borderBrush, shape = CardShape)

    if (onClick != null) {
        cardModifier = cardModifier.clickable(
            interactionSource = interactionSource,
            indication = ripple(color = palette.secondary),
            onClick = onClick
        )
    }

    Box(modifier = cardModifier) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(contentPadding),
            content = content
        )
        // Inner top highlight: a hairline of light along the top edge.
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = if (dark) 0.35f else 0.65f),
                            Color.Transparent
                        )
                    )
                )
        )
    }
}

/**
 * Primary action: palette action-gradient pill with a spring press
 * scale, a slow shimmer sweep, icon/label micro-scale and white label.
 * Minimum 52dp height.
 */
@Composable
fun GradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null
) {
    val palette = LocalCosmicPalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val contentScale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.965f else 1f,
        animationSpec = CosmicMotion.pressSpring,
        label = "gradientButtonContentScale"
    )
    val shape = RoundedCornerShape(18.dp)
    val brush = Brush.linearGradient(
        colors = if (enabled) {
            palette.actionGradient
        } else {
            palette.actionGradient.map { it.copy(alpha = 0.35f) }
        }
    )

    Box(
        modifier = modifier
            .pressScale(pressed = pressed && enabled)
            .shadow(
                elevation = if (enabled) 10.dp else 0.dp,
                shape = shape,
                ambientColor = palette.secondary.copy(alpha = 0.45f),
                spotColor = palette.secondary.copy(alpha = 0.45f)
            )
            .clip(shape)
            .background(brush)
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = 0.45f),
                        Color.White.copy(alpha = 0.08f)
                    )
                ),
                shape = shape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = Color.White),
                enabled = enabled,
                onClick = onClick
            )
            .heightIn(min = 52.dp),
        contentAlignment = Alignment.Center
    ) {
        if (enabled) {
            ShimmerSweep(modifier = Modifier.matchParentSize(), alpha = 0.18f)
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .graphicsLayer {
                    scaleX = contentScale
                    scaleY = contentScale
                }
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White.copy(alpha = if (enabled) 1f else 0.75f),
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Section title with a small palette-gradient icon chip (or gradient
 * accent bar when no icon) and an optional muted subtitle. The chip
 * pops in with a spring on first composition. RTL-friendly: everything
 * is start-aligned, so it mirrors correctly in Persian.
 */
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: ImageVector? = null
) {
    val palette = LocalCosmicPalette.current
    val scheme = MaterialTheme.colorScheme
    var appeared by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { appeared = true }
    val chipScale by animateFloatAsState(
        targetValue = if (appeared) 1f else 0.55f,
        animationSpec = CosmicMotion.pressSpring,
        label = "sectionChipPop"
    )
    val chipAlpha by animateFloatAsState(
        targetValue = if (appeared) 1f else 0f,
        animationSpec = CosmicMotion.entranceSpring,
        label = "sectionChipAlpha"
    )

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .graphicsLayer {
                        scaleX = chipScale
                        scaleY = chipScale
                        alpha = chipAlpha.coerceIn(0f, 1f)
                    }
                    .shadow(
                        elevation = 6.dp,
                        shape = RoundedCornerShape(13.dp),
                        ambientColor = palette.secondary.copy(alpha = 0.4f),
                        spotColor = palette.secondary.copy(alpha = 0.4f)
                    )
                    .clip(RoundedCornerShape(13.dp))
                    .background(Brush.linearGradient(palette.actionGradient))
                    .border(
                        width = 1.dp,
                        brush = Brush.linearGradient(
                            listOf(
                                Color.White.copy(alpha = 0.4f),
                                Color.White.copy(alpha = 0.05f)
                            )
                        ),
                        shape = RoundedCornerShape(13.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(21.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
        } else {
            Box(
                modifier = Modifier
                    .size(width = 4.dp, height = 30.dp)
                    .graphicsLayer {
                        scaleY = chipScale
                        alpha = chipAlpha.coerceIn(0f, 1f)
                    }
                    .clip(RoundedCornerShape(2.dp))
                    .background(Brush.verticalGradient(palette.borderGradient))
            )
            Spacer(modifier = Modifier.width(10.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = scheme.onBackground
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * Circular badge with a gold double-ring seal motif and a centered
 * astrological glyph (♈ ☉ ☽ …). Pass [color] to theme the ring/fill
 * (e.g. element color); defaults to the palette border gradient.
 * Static by design — no rotation, no floating.
 */
@Composable
fun GlyphBadge(
    glyph: String,
    modifier: Modifier = Modifier,
    color: Color? = null,
    size: Dp = 48.dp
) {
    val palette = LocalCosmicPalette.current
    val dark = palette.dark
    val ringBrush = if (color != null) {
        Brush.linearGradient(
            listOf(color, color.copy(alpha = 0.45f), color)
        )
    } else {
        Brush.linearGradient(palette.borderGradient)
    }
    val fillBrush = Brush.radialGradient(
        colors = if (dark) {
            listOf(
                (color ?: palette.secondary).copy(alpha = 0.32f),
                palette.surface.copy(alpha = 0.88f)
            )
        } else {
            listOf(
                Color.White.copy(alpha = 0.95f),
                (color ?: palette.secondary).copy(alpha = 0.16f)
            )
        }
    )
    val glyphColor = color ?: if (dark) palette.primary else palette.secondary

    Box(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = 6.dp,
                shape = CircleShape,
                ambientColor = (color ?: palette.secondary).copy(alpha = 0.4f),
                spotColor = (color ?: palette.secondary).copy(alpha = 0.4f)
            )
            .clip(CircleShape)
            .background(fillBrush)
            .border(width = 1.5.dp, brush = ringBrush, shape = CircleShape),
        contentAlignment = Alignment.Center
    ) {
        // Inner seal ring, echoing the channel logo's double gold ring.
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(3.5.dp)
                .border(
                    width = 1.dp,
                    color = (color ?: SealGold).copy(alpha = if (dark) 0.55f else 0.45f),
                    shape = CircleShape
                )
        )
        Text(
            text = glyph,
            color = glyphColor,
            fontSize = (size.value * 0.44f).sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
    }
}
