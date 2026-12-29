package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CosmicActionGradientColors
import com.example.ui.theme.CosmicBorderGradientColors
import com.example.ui.theme.CosmicGoldOnDark
import com.example.ui.theme.CosmicGoldOnLight
import com.example.ui.theme.CosmicPurple
import com.example.ui.theme.CosmicPurpleDark
import com.example.ui.theme.CosmicPurpleOnDark
import com.example.ui.theme.StarlightCyanOnDark

private val CardShape = RoundedCornerShape(24.dp)

/**
 * Glassmorphism card: translucent surface over the cosmic backdrop,
 * hairline gradient border (gold → violet → cyan at low alpha),
 * 24dp corners, soft shadow. Works on both themes.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val dark = scheme.background.luminance() < 0.5f
    val glassBrush = Brush.linearGradient(
        colors = if (dark) {
            listOf(
                Color.White.copy(alpha = 0.09f),
                Color.White.copy(alpha = 0.04f),
                CosmicPurple.copy(alpha = 0.10f)
            )
        } else {
            listOf(
                Color.White.copy(alpha = 0.72f),
                Color.White.copy(alpha = 0.45f),
                CosmicPurple.copy(alpha = 0.07f)
            )
        }
    )
    val borderBrush = Brush.linearGradient(
        colors = CosmicBorderGradientColors.map {
            it.copy(alpha = if (dark) 0.38f else 0.55f)
        }
    )

    var cardModifier = modifier
        .shadow(
            elevation = if (dark) 10.dp else 6.dp,
            shape = CardShape,
            ambientColor = CosmicPurple.copy(alpha = 0.35f),
            spotColor = CosmicPurple.copy(alpha = 0.35f)
        )
        .clip(CardShape)
        .background(glassBrush)
        .border(width = 1.dp, brush = borderBrush, shape = CardShape)

    if (onClick != null) {
        val interactionSource = remember { MutableInteractionSource() }
        cardModifier = cardModifier.clickable(
            interactionSource = interactionSource,
            indication = ripple(color = CosmicPurpleOnDark),
            onClick = onClick
        )
    }

    Column(modifier = cardModifier.padding(contentPadding), content = content)
}

/**
 * Primary action: violet → magenta → warm-gold gradient pill with a
 * soft press-scale animation and white label. Minimum 52dp height.
 */
@Composable
fun GradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.96f else 1f,
        animationSpec = tween(durationMillis = 140),
        label = "gradientButtonScale"
    )
    val shape = RoundedCornerShape(18.dp)
    val brush = Brush.linearGradient(
        colors = if (enabled) {
            CosmicActionGradientColors
        } else {
            CosmicActionGradientColors.map { it.copy(alpha = 0.35f) }
        }
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = if (enabled) 10.dp else 0.dp,
                shape = shape,
                ambientColor = CosmicPurple.copy(alpha = 0.45f),
                spotColor = CosmicPurple.copy(alpha = 0.45f)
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
            .heightIn(min = 52.dp)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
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
 * Section title with a small gradient icon chip (or gold accent bar when
 * no icon) and an optional muted subtitle. RTL-friendly: everything is
 * start-aligned, so it mirrors correctly in Persian.
 */
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: ImageVector? = null
) {
    val scheme = MaterialTheme.colorScheme
    val dark = scheme.background.luminance() < 0.5f
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(Brush.linearGradient(CosmicActionGradientColors)),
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
                    .clip(RoundedCornerShape(2.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                if (dark) CosmicGoldOnDark else CosmicGoldOnLight,
                                CosmicPurple,
                                StarlightCyanOnDark
                            )
                        )
                    )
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
 * Circular badge with a gradient ring and a centered astrological
 * glyph (♈ ☉ ☽ …). Pass [color] to theme the ring/fill (e.g. element
 * color); defaults to the signature gold→violet→cyan ring.
 */
@Composable
fun GlyphBadge(
    glyph: String,
    modifier: Modifier = Modifier,
    color: Color? = null,
    size: Dp = 48.dp
) {
    val scheme = MaterialTheme.colorScheme
    val dark = scheme.background.luminance() < 0.5f
    val ringBrush = if (color != null) {
        Brush.linearGradient(
            listOf(color, color.copy(alpha = 0.45f), color)
        )
    } else {
        Brush.linearGradient(CosmicBorderGradientColors)
    }
    val fillBrush = Brush.radialGradient(
        colors = if (dark) {
            listOf(
                (color ?: CosmicPurple).copy(alpha = 0.32f),
                Color(0xFF120C26).copy(alpha = 0.85f)
            )
        } else {
            listOf(
                Color.White.copy(alpha = 0.95f),
                (color ?: CosmicPurple).copy(alpha = 0.16f)
            )
        }
    )
    val glyphColor = when {
        color != null && dark -> color
        color != null -> color
        dark -> CosmicGoldOnDark
        else -> CosmicPurpleDark
    }

    Box(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = 6.dp,
                shape = CircleShape,
                ambientColor = (color ?: CosmicPurple).copy(alpha = 0.4f),
                spotColor = (color ?: CosmicPurple).copy(alpha = 0.4f)
            )
            .clip(CircleShape)
            .background(fillBrush)
            .border(width = 1.5.dp, brush = ringBrush, shape = CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = glyph,
            color = glyphColor,
            fontSize = (size.value * 0.44f).sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
    }
}
