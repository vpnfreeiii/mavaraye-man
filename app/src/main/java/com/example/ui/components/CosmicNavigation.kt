package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalCosmicPalette
import com.example.viewmodel.AppNavDestination
import kotlinx.coroutines.delay

@Composable
fun CosmicTopBar(
    isPersian: Boolean,
    isDarkMode: Boolean,
    currentNav: AppNavDestination,
    onOpenDrawer: () -> Unit,
    onGlobalRefresh: () -> Unit,
    onResetBirthChart: () -> Unit = {},
    onToggleLanguage: () -> Unit,
    onToggleDarkMode: () -> Unit
) {
    val palette = LocalCosmicPalette.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding(),
        color = palette.surface.copy(alpha = 0.72f),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Hamburger Menu Button & Title
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onOpenDrawer,
                        modifier = Modifier
                            .size(42.dp)
                            .testTag("drawer_hamburger_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = if (isPersian) "منو" else "Menu",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    // Static channel seal badge (never rotates).
                    ChannelLogo(size = 36.dp, glow = false)

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Text(
                            text = if (isPersian) "ماورای من" else "Mavaraye Man",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = if (isPersian) "ابجد، طالع و کواکب" else "Abjad, Zodiac & Planets",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp
                        )
                    }
                }

                // Quick Actions: Global Refresh, Language Switch, Theme Switch
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Reset chip: only on Birth Chart, same spot as refresh.
                    if (currentNav == AppNavDestination.BIRTH_CHART ||
                        currentNav == AppNavDestination.CALCULATOR ||
                        currentNav == AppNavDestination.COMPATIBILITY
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(palette.primary.copy(alpha = 0.16f))
                                .border(
                                    width = 1.dp,
                                    color = palette.primary.copy(alpha = 0.55f),
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable(onClick = onResetBirthChart)
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("birth_chart_reset_button"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = null,
                                tint = palette.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isPersian) "ریست" else "Reset",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    // Single Global Refresh Button: ONLY visible on Tiamnesis Calendar / Planetary Hours tab
                    if (currentNav == AppNavDestination.PLANETARY_HOURS) {
                        IconButton(
                            onClick = onGlobalRefresh,
                            modifier = Modifier
                                .size(38.dp)
                                .testTag("global_refresh_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = if (isPersian) "بروزرسانی زنده کائنات" else "Sync Real-Time",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // Language Switch Pill
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f))
                            .border(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable(onClick = onToggleLanguage)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("lang_toggle_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Language,
                                contentDescription = "Language",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isPersian) "EN" else "فا",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Dark/Light Theme Button
                    IconButton(
                        onClick = onToggleDarkMode,
                        modifier = Modifier
                            .size(38.dp)
                            .testTag("theme_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = "Toggle Theme",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            HorizontalDivider(
                color = palette.outline.copy(alpha = 0.25f),
                thickness = 1.dp
            )
        }
    }
}

/**
 * Floating glass 4-item primary bottom navigation bar. A single pill
 * indicator spring-morphs (slides + stretches slightly) between tabs;
 * it fades out when a non-tab destination is open. RTL-aware.
 */
@Composable
fun CosmicBottomNavigationBar(
    currentNav: AppNavDestination,
    isPersian: Boolean,
    onNavigate: (AppNavDestination) -> Unit
) {
    val palette = LocalCosmicPalette.current
    val destinations = listOf(
        AppNavDestination.CALCULATOR,
        AppNavDestination.BIRTH_CHART,
        AppNavDestination.PLANETARY_HOURS,
        AppNavDestination.NAME_ENERGY_FINDER
    )
    val selectedIndex = destinations.indexOf(currentNav)
    // Keep the last tab position so the pill can fade in place.
    var lastIndex by remember { mutableStateOf(0) }
    LaunchedEffect(selectedIndex) {
        if (selectedIndex >= 0) lastIndex = selectedIndex
    }
    val indicatorPosition by animateFloatAsState(
        targetValue = lastIndex.toFloat(),
        animationSpec = CosmicMotion.indicatorSpring,
        label = "bottomNavIndicator"
    )
    val indicatorAlpha by animateFloatAsState(
        targetValue = if (selectedIndex >= 0) 1f else 0f,
        animationSpec = CosmicMotion.indicatorSpring,
        label = "bottomNavIndicatorAlpha"
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            color = palette.surface.copy(alpha = 0.78f),
            tonalElevation = 0.dp,
            shadowElevation = 14.dp,
            border = BorderStroke(
                width = 1.dp,
                color = palette.outline.copy(alpha = 0.35f)
            )
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val itemWidth = (maxWidth - 16.dp) / 4
                // Start-relative position; Modifier.offset is RTL-aware,
                // so the pill tracks the tabs in both directions.
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .graphicsLayer { alpha = indicatorAlpha.coerceIn(0f, 1f) }
                ) {
                    Box(
                        modifier = Modifier
                            .offset(x = 8.dp + itemWidth * indicatorPosition)
                            .width(itemWidth)
                            .fillMaxHeight()
                            .padding(horizontal = 2.dp, vertical = 8.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        palette.primary.copy(alpha = 0.26f),
                                        palette.secondary.copy(alpha = 0.20f)
                                    )
                                )
                            )
                            .border(
                                width = 1.dp,
                                brush = Brush.linearGradient(
                                    palette.borderGradient.map {
                                        it.copy(alpha = 0.45f)
                                    }
                                ),
                                shape = RoundedCornerShape(18.dp)
                            )
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NavTabItem(
                        title = if (isPersian) "محاسبه‌گر" else "Calculator",
                        icon = Icons.Default.AutoAwesome,
                        isSelected = currentNav == AppNavDestination.CALCULATOR,
                        testTag = "nav_calculator",
                        onClick = { onNavigate(AppNavDestination.CALCULATOR) },
                        modifier = Modifier.weight(1f)
                    )
                    NavTabItem(
                        title = if (isPersian) "زایچه نجومی" else "Natal Chart",
                        icon = Icons.Default.Public,
                        isSelected = currentNav == AppNavDestination.BIRTH_CHART,
                        testTag = "nav_birth_chart",
                        onClick = { onNavigate(AppNavDestination.BIRTH_CHART) },
                        modifier = Modifier.weight(1f)
                    )
                    NavTabItem(
                        title = if (isPersian) "ساعات کواکب" else "Planetary",
                        icon = Icons.Default.Schedule,
                        isSelected = currentNav == AppNavDestination.PLANETARY_HOURS,
                        testTag = "nav_planetary",
                        onClick = { onNavigate(AppNavDestination.PLANETARY_HOURS) },
                        modifier = Modifier.weight(1f)
                    )
                    NavTabItem(
                        title = if (isPersian) "نام و انرژی" else "Energy",
                        icon = Icons.Default.Search,
                        isSelected = currentNav == AppNavDestination.NAME_ENERGY_FINDER,
                        testTag = "nav_energy",
                        onClick = { onNavigate(AppNavDestination.NAME_ENERGY_FINDER) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun NavTabItem(
    title: String,
    icon: ImageVector,
    isSelected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalCosmicPalette.current
    val animatedContentColor by animateColorAsState(
        targetValue = if (isSelected) {
            palette.onBackground
        } else {
            palette.onSurfaceVariant.copy(alpha = 0.75f)
        },
        label = "navTabColor"
    )
    val animatedDotColor by animateColorAsState(
        targetValue = if (isSelected) palette.primary else Color.Transparent,
        label = "navTabDot"
    )
    val iconScale by animateFloatAsState(
        targetValue = if (isSelected) 1.14f else 1f,
        animationSpec = CosmicMotion.pressSpring,
        label = "navTabIconScale"
    )
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    Column(
        modifier = modifier
            .pressScale(pressed = pressed, pressedScale = 0.92f)
            .clip(RoundedCornerShape(18.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 4.dp, vertical = 7.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = animatedContentColor,
            modifier = Modifier
                .size(22.dp)
                .graphicsLayer {
                    scaleX = iconScale
                    scaleY = iconScale
                }
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = animatedContentColor,
            maxLines = 1,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(3.dp))
        Box(
            modifier = Modifier
                .size(5.dp)
                .graphicsLayer {
                    val dotScale = if (isSelected) iconScale else 0.6f
                    scaleX = dotScale
                    scaleY = dotScale
                }
                .clip(CircleShape)
                .background(animatedDotColor)
        )
    }
}

/**
 * Galactic navigation drawer. Header shows the static channel seal
 * (ChannelLogo) over the living sky — it never rotates. Items stagger
 * in and the selected pill springs.
 */
@Composable
fun CosmicNavigationDrawerContent(
    currentNav: AppNavDestination,
    isPersian: Boolean,
    onSelectDestination: (AppNavDestination) -> Unit
) {
    val palette = LocalCosmicPalette.current
    ModalDrawerSheet(
        modifier = Modifier.width(304.dp),
        drawerContainerColor = MaterialTheme.colorScheme.surface,
        drawerContentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Header: living sky + STATIC channel seal in a gold ring motif.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .border(
                        width = 1.dp,
                        brush = Brush.linearGradient(
                            palette.borderGradient.map { it.copy(alpha = 0.45f) }
                        ),
                        shape = RoundedCornerShape(22.dp)
                    )
            ) {
                CosmicBackground(modifier = Modifier.matchParentSize())

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Double gold ring around the fixed emblem. No rotation.
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .border(
                                width = 1.dp,
                                brush = Brush.linearGradient(
                                    listOf(
                                        Color(0xFFF3D27A).copy(alpha = 0.65f),
                                        Color(0xFFC9A227).copy(alpha = 0.25f),
                                        Color(0xFFF3D27A).copy(alpha = 0.65f)
                                    )
                                ),
                                shape = CircleShape
                            )
                            .padding(7.dp)
                            .border(
                                width = 1.dp,
                                color = Color(0xFFC9A227).copy(alpha = 0.35f),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        ChannelLogo(size = 104.dp, glow = true)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = if (isPersian) "ماورای من" else "Mavaraye Man",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = if (isPersian) {
                            "پرتال علوم غریبه، ابجد و کواکب"
                        } else {
                            "Esoteric Portal of Abjad & Planets"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Primary Navigation Section
            DrawerSectionLabel(
                text = if (isPersian) "بخش‌های اصلی" else "Primary Sections"
            )
            Spacer(modifier = Modifier.height(8.dp))

            DrawerItem(
                title = if (isPersian) "محاسبه‌گر ابجد و طالع" else "Abjad & Zodiac Calculator",
                icon = Icons.Default.AutoAwesome,
                isSelected = currentNav == AppNavDestination.CALCULATOR,
                onClick = { onSelectDestination(AppNavDestination.CALCULATOR) },
                index = 0
            )
            DrawerItem(
                title = if (isPersian) "زایچه نجومی و موقعیت کواکب" else "Natal Chart & Wheel",
                icon = Icons.Default.Public,
                isSelected = currentNav == AppNavDestination.BIRTH_CHART,
                onClick = { onSelectDestination(AppNavDestination.BIRTH_CHART) },
                index = 1
            )
            DrawerItem(
                title = if (isPersian) "ساعات کواکب و تقویم تیامنسیس" else "Planetary Hours & Tiamnesis",
                icon = Icons.Default.Schedule,
                isSelected = currentNav == AppNavDestination.PLANETARY_HOURS,
                onClick = { onSelectDestination(AppNavDestination.PLANETARY_HOURS) },
                index = 2
            )
            DrawerItem(
                title = if (isPersian) "انرژی نام‌ها و معکوس‌یاب" else "Name Energy & Reverse Finder",
                icon = Icons.Default.Search,
                isSelected = currentNav == AppNavDestination.NAME_ENERGY_FINDER,
                onClick = { onSelectDestination(AppNavDestination.NAME_ENERGY_FINDER) },
                index = 3
            )

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
            Spacer(modifier = Modifier.height(16.dp))

            // Secondary Navigation Section
            DrawerSectionLabel(
                text = if (isPersian) "بخش‌های تکمیلی و ابزارها" else "Secondary Features"
            )
            Spacer(modifier = Modifier.height(8.dp))

            DrawerItem(
                title = if (isPersian) "سازگاری و پیوند کیهانی" else "Compatibility Analysis",
                icon = Icons.Default.Favorite,
                isSelected = currentNav == AppNavDestination.COMPATIBILITY,
                onClick = { onSelectDestination(AppNavDestination.COMPATIBILITY) },
                index = 4
            )
            DrawerItem(
                title = if (isPersian) "تاریخچه محاسبات" else "Calculation History",
                icon = Icons.Default.History,
                isSelected = currentNav == AppNavDestination.HISTORY,
                onClick = { onSelectDestination(AppNavDestination.HISTORY) },
                index = 5
            )
            DrawerItem(
                title = if (isPersian) "تنظیمات و سفارشی‌سازی" else "Settings & Preferences",
                icon = Icons.Default.Settings,
                isSelected = currentNav == AppNavDestination.SETTINGS,
                onClick = { onSelectDestination(AppNavDestination.SETTINGS) },
                index = 6
            )

            Spacer(modifier = Modifier.weight(1f))

            // Footer
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isPersian) "نسخه ۱.۰ • ماورای من" else "Version 1.0 • Mavaraye Man",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
private fun DrawerSectionLabel(text: String) {
    val palette = LocalCosmicPalette.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(horizontal = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(palette.primary)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = palette.onSurfaceVariant.copy(alpha = 0.8f)
        )
    }
}

@Composable
private fun DrawerItem(
    title: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    index: Int = 0
) {
    val palette = LocalCosmicPalette.current
    // Staggered entrance, delayed by position in the drawer.
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(60L + index * 55L)
        visible = true
    }
    val selectedScale by animateFloatAsState(
        targetValue = if (isSelected) 1.015f else 1f,
        animationSpec = CosmicMotion.indicatorSpring,
        label = "drawerItemScale"
    )
    val iconScale by animateFloatAsState(
        targetValue = if (isSelected) 1.16f else 1f,
        animationSpec = CosmicMotion.pressSpring,
        label = "drawerItemIconScale"
    )
    val containerColor by animateColorAsState(
        targetValue = if (isSelected) {
            palette.primary.copy(alpha = if (palette.dark) 0.22f else 0.16f)
        } else {
            Color.Transparent
        },
        animationSpec = spring(
            dampingRatio = 0.8f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "drawerItemPill"
    )

    NavigationDrawerItem(
        label = {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
            )
        },
        icon = {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (isSelected) palette.primary else palette.onSurfaceVariant,
                modifier = Modifier
                    .size(20.dp)
                    .graphicsLayer {
                        scaleX = iconScale
                        scaleY = iconScale
                    }
            )
        },
        selected = isSelected,
        onClick = onClick,
        colors = NavigationDrawerItemDefaults.colors(
            selectedContainerColor = containerColor,
            unselectedContainerColor = Color.Transparent,
            selectedTextColor = palette.onBackground,
            unselectedTextColor = palette.onBackground,
            selectedIconColor = palette.primary,
            unselectedIconColor = palette.onSurfaceVariant
        ),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .staggerOffset(visible = visible, index = index)
            .graphicsLayer {
                scaleX = selectedScale
                scaleY = selectedScale
            }
            .padding(vertical = 2.dp)
    )
}
