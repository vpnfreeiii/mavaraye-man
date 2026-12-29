package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.AppNavDestination

@Composable
fun CosmicTopBar(
    isPersian: Boolean,
    isDarkMode: Boolean,
    currentNav: AppNavDestination,
    onOpenDrawer: () -> Unit,
    onGlobalRefresh: () -> Unit,
    onToggleLanguage: () -> Unit,
    onToggleDarkMode: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding(),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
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

                    GlyphBadge(glyph = "☉", size = 40.dp)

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
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f),
                thickness = 1.dp
            )
        }
    }
}

/**
 * Floating glass 4-item primary bottom navigation bar with an animated pill indicator.
 */
@Composable
fun CosmicBottomNavigationBar(
    currentNav: AppNavDestination,
    isPersian: Boolean,
    onNavigate: (AppNavDestination) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
            tonalElevation = 0.dp,
            shadowElevation = 14.dp,
            border = BorderStroke(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
            )
        ) {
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

@Composable
private fun NavTabItem(
    title: String,
    icon: ImageVector,
    isSelected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val animatedPillColor by animateColorAsState(
        targetValue = if (isSelected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
        } else {
            Color.Transparent
        },
        label = "navTabPill"
    )
    val animatedContentColor by animateColorAsState(
        targetValue = if (isSelected) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
        },
        label = "navTabColor"
    )
    val animatedDotColor by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
        label = "navTabDot"
    )
    val iconScale by animateFloatAsState(
        targetValue = if (isSelected) 1.12f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 400f),
        label = "navTabIconScale"
    )

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(animatedPillColor)
            .clickable(onClick = onClick)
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
                .scale(iconScale)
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
                .clip(CircleShape)
                .background(animatedDotColor)
        )
    }
}

/**
 * Galactic navigation drawer with a zodiac-wheel header.
 */
@Composable
fun CosmicNavigationDrawerContent(
    currentNav: AppNavDestination,
    isPersian: Boolean,
    onSelectDestination: (AppNavDestination) -> Unit
) {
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
            // Galactic header: starfield + slowly turning zodiac wheel + app name
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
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
                    ZodiacWheel(
                        modifier = Modifier.size(92.dp),
                        animateRotation = true
                    )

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
                onClick = { onSelectDestination(AppNavDestination.CALCULATOR) }
            )
            DrawerItem(
                title = if (isPersian) "زایچه نجومی و موقعیت کواکب" else "Natal Chart & Wheel",
                icon = Icons.Default.Public,
                isSelected = currentNav == AppNavDestination.BIRTH_CHART,
                onClick = { onSelectDestination(AppNavDestination.BIRTH_CHART) }
            )
            DrawerItem(
                title = if (isPersian) "ساعات کواکب و تقویم تیامنسیس" else "Planetary Hours & Tiamnesis",
                icon = Icons.Default.Schedule,
                isSelected = currentNav == AppNavDestination.PLANETARY_HOURS,
                onClick = { onSelectDestination(AppNavDestination.PLANETARY_HOURS) }
            )
            DrawerItem(
                title = if (isPersian) "انرژی نام‌ها و معکوس‌یاب" else "Name Energy & Reverse Finder",
                icon = Icons.Default.Search,
                isSelected = currentNav == AppNavDestination.NAME_ENERGY_FINDER,
                onClick = { onSelectDestination(AppNavDestination.NAME_ENERGY_FINDER) }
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
                onClick = { onSelectDestination(AppNavDestination.COMPATIBILITY) }
            )
            DrawerItem(
                title = if (isPersian) "تاریخچه محاسبات" else "Calculation History",
                icon = Icons.Default.History,
                isSelected = currentNav == AppNavDestination.HISTORY,
                onClick = { onSelectDestination(AppNavDestination.HISTORY) }
            )
            DrawerItem(
                title = if (isPersian) "تنظیمات و سفارشی‌سازی" else "Settings & Preferences",
                icon = Icons.Default.Settings,
                isSelected = currentNav == AppNavDestination.SETTINGS,
                onClick = { onSelectDestination(AppNavDestination.SETTINGS) }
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
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(horizontal = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
        )
    }
}

@Composable
private fun DrawerItem(
    title: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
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
                tint = if (isSelected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.size(20.dp)
            )
        },
        selected = isSelected,
        onClick = onClick,
        colors = NavigationDrawerItemDefaults.colors(
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
            unselectedContainerColor = Color.Transparent,
            selectedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
            unselectedTextColor = MaterialTheme.colorScheme.onSurface,
            selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.padding(vertical = 2.dp)
    )
}
