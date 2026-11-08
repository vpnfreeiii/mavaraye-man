package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = CosmicGold,
    onPrimary = Color(0xFF261900),
    primaryContainer = Color(0xFF4A3400),
    onPrimaryContainer = CosmicGoldLight,
    secondary = CosmicPurpleLight,
    onSecondary = Color(0xFF2E115E),
    secondaryContainer = CosmicDarkSurfaceVariant,
    onSecondaryContainer = CosmicPurpleLight,
    tertiary = StarlightCyan,
    background = CosmicDeepBackground,
    onBackground = Color(0xFFEDE8F5),
    surface = CosmicDarkSurface,
    onSurface = Color(0xFFEDE8F5),
    surfaceVariant = CosmicDarkSurfaceVariant,
    onSurfaceVariant = Color(0xFFC7BED8),
    outline = CosmicDarkBorder
)

private val LightColorScheme = lightColorScheme(
    primary = CosmicPurpleDark,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEDE4FF),
    onPrimaryContainer = Color(0xFF2B0A60),
    secondary = CosmicGoldDark,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFF1CC),
    onSecondaryContainer = Color(0xFF472D00),
    tertiary = ElementAir,
    background = CosmicLightBackground,
    onBackground = Color(0xFF1D1B22),
    surface = CosmicLightSurface,
    onSurface = Color(0xFF1D1B22),
    surfaceVariant = CosmicLightSurfaceVariant,
    onSurfaceVariant = Color(0xFF49454F),
    outline = CosmicLightBorder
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
        content = content
    )
}
