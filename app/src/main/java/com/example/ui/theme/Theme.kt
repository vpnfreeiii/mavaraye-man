package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Dark: deep-space indigo, warm gold primary, nebula violet secondary,
 * starlight cyan tertiary. Text colors are the bright *OnDark variants.
 */
private val DarkColorScheme = darkColorScheme(
    primary = CosmicGoldOnDark,
    onPrimary = Color(0xFF2A1D00),
    primaryContainer = Color(0xFF4A3603),
    onPrimaryContainer = Color(0xFFFFE3A3),
    secondary = CosmicPurpleOnDark,
    onSecondary = Color(0xFF2A0A5E),
    secondaryContainer = Color(0xFF3B1D7A),
    onSecondaryContainer = Color(0xFFE4D7FF),
    tertiary = StarlightCyanOnDark,
    onTertiary = Color(0xFF00323E),
    tertiaryContainer = Color(0xFF0B3D4A),
    onTertiaryContainer = Color(0xFFB8F1FF),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = CosmicDeepBackground,
    onBackground = Color(0xFFF1EBFF),
    surface = CosmicDarkSurface,
    onSurface = Color(0xFFF1EBFF),
    surfaceVariant = CosmicDarkSurfaceVariant,
    onSurfaceVariant = Color(0xFFCFC3E6),
    surfaceTint = CosmicPurpleOnDark,
    inverseSurface = Color(0xFFF1EBFF),
    inverseOnSurface = Color(0xFF241A40),
    inversePrimary = CosmicGoldDark,
    outline = Color(0xFF8A7BB5),
    outlineVariant = CosmicDarkBorder,
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFF2A2147),
    surfaceDim = Color(0xFF0A0618),
    surfaceContainerLowest = Color(0xFF050310),
    surfaceContainerLow = Color(0xFF0E0920),
    surfaceContainer = CosmicDarkSurface,
    surfaceContainerHigh = Color(0xFF1A1233),
    surfaceContainerHighest = Color(0xFF241A42)
)

/**
 * Light: luminous pearl/lavender. Primary is deep nebula violet,
 * secondary antique gold (never pale gold text on white), tertiary
 * deep cyan — all comfortably readable on pearl surfaces.
 */
private val LightColorScheme = lightColorScheme(
    primary = CosmicPurpleDark,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE7DBFF),
    onPrimaryContainer = Color(0xFF2B0A60),
    secondary = CosmicGoldOnLight,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE9B8),
    onSecondaryContainer = Color(0xFF3D2A00),
    tertiary = Color(0xFF0E6E8C),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFCDEFFA),
    onTertiaryContainer = Color(0xFF00323E),
    error = Color(0xFFBA1A1A),
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = CosmicLightBackground,
    onBackground = Color(0xFF211733),
    surface = CosmicLightSurface,
    onSurface = Color(0xFF211733),
    surfaceVariant = CosmicLightSurfaceVariant,
    onSurfaceVariant = Color(0xFF4E4266),
    surfaceTint = CosmicPurpleDark,
    inverseSurface = Color(0xFF2C2145),
    inverseOnSurface = Color(0xFFF6F1FF),
    inversePrimary = CosmicPurpleLight,
    outline = Color(0xFF7D6CA3),
    outlineVariant = CosmicLightBorder,
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFFFFFBFF),
    surfaceDim = Color(0xFFDCD0F0),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFBF7FF),
    surfaceContainer = Color(0xFFF3ECFE),
    surfaceContainerHigh = Color(0xFFECE2FB),
    surfaceContainerHighest = Color(0xFFE4D8F8)
)

/** Soft, premium rounding across the whole app (16–28dp). */
private val CosmicShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun CosmicAbjadTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = CosmicShapes,
        content = content
    )
}
