package com.example.ui.components

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.material3.Divider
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CosmicDarkSurfaceVariant
import com.example.ui.theme.CosmicGold
import com.example.ui.theme.CosmicPurple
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
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f),
        tonalElevation = 6.dp
    ) {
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
                        tint = CosmicGold,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(CosmicGold, CosmicPurple)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "✧",
                        color = Color.Black,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column {
                    Text(
                        text = if (isPersian) "ابجد و طالع کیهانی" else "Cosmic Abjad",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = if (isPersian) "علوم غریبه و ستاره‌شناسی" else "Esoteric Astrology",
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
                            tint = CosmicGold,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Language Switch Pill
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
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
    }
}

/**
 * Clean 4-Item Primary Bottom Navigation Bar (No Truncation)
 */
@Composable
fun CosmicBottomNavigationBar(
    currentNav: AppNavDestination,
    isPersian: Boolean,
    onNavigate: (AppNavDestination) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding(),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavTabItem(
                title = if (isPersian) "محاسبه‌گر" else "Calculator",
                icon = Icons.Default.AutoAwesome,
                isSelected = currentNav == AppNavDestination.CALCULATOR,
                testTag = "nav_calculator",
                onClick = { onNavigate(AppNavDestination.CALCULATOR) }
            )
            NavTabItem(
                title = if (isPersian) "زایچه نجومی" else "Natal Chart",
                icon = Icons.Default.Public,
                isSelected = currentNav == AppNavDestination.BIRTH_CHART,
                testTag = "nav_birth_chart",
                onClick = { onNavigate(AppNavDestination.BIRTH_CHART) }
            )
            NavTabItem(
                title = if (isPersian) "ساعات کواکب" else "Planetary",
                icon = Icons.Default.Schedule,
                isSelected = currentNav == AppNavDestination.PLANETARY_HOURS,
                testTag = "nav_planetary",
                onClick = { onNavigate(AppNavDestination.PLANETARY_HOURS) }
            )
            NavTabItem(
                title = if (isPersian) "نام و انرژی" else "Energy",
                icon = Icons.Default.Search,
                isSelected = currentNav == AppNavDestination.NAME_ENERGY_FINDER,
                testTag = "nav_energy",
                onClick = { onNavigate(AppNavDestination.NAME_ENERGY_FINDER) }
            )
        }
    }
}

@Composable
private fun NavTabItem(
    title: String,
    icon: ImageVector,
    isSelected: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val animatedBg by animateColorAsState(
        if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else Color.Transparent,
        label = "navTabBg"
    )
    val animatedContentColor by animateColorAsState(
        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
        label = "navTabColor"
    )

    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(animatedBg)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = animatedContentColor,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = animatedContentColor,
            maxLines = 1
        )
    }
}

/**
 * Mystical Esoteric Navigation Drawer
 */
@Composable
fun CosmicNavigationDrawerContent(
    currentNav: AppNavDestination,
    isPersian: Boolean,
    onSelectDestination: (AppNavDestination) -> Unit
) {
    ModalDrawerSheet(
        modifier = Modifier.width(300.dp),
        drawerContainerColor = MaterialTheme.colorScheme.surface,
        drawerContentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Header Banner (Adaptive for Light and Dark themes)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                MaterialTheme.colorScheme.surfaceVariant,
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                            )
                        )
                    )
                    .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(CosmicGold, CosmicPurple)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "✧",
                            color = Color.Black,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (isPersian) "ابجد و طالع کیهانی" else "Cosmic Abjad",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = CosmicGold
                        )
                        Text(
                            text = if (isPersian) "پرتال علوم غریبه و کواکب" else "Esoteric Astrology Portal",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Primary Navigation Section
            Text(
                text = if (isPersian) "بخش‌های اصلی" else "Primary Sections",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier.padding(horizontal = 8.dp)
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
            Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
            Spacer(modifier = Modifier.height(16.dp))

            // Secondary Navigation Section
            Text(
                text = if (isPersian) "بخش‌های تکمیلی و ابزارها" else "Secondary Features",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier.padding(horizontal = 8.dp)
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

            // Esoteric Footer
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isPersian) "✦ نسخه ۱.۰ • طراحی کائنات ✦" else "✦ Version 1.0 • Cosmic Order ✦",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    fontSize = 11.sp
                )
            }
        }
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
                tint = if (isSelected) CosmicGold else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        },
        selected = isSelected,
        onClick = onClick,
        colors = NavigationDrawerItemDefaults.colors(
            selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
            unselectedContainerColor = Color.Transparent,
            selectedTextColor = MaterialTheme.colorScheme.primary,
            unselectedTextColor = MaterialTheme.colorScheme.onSurface,
            selectedIconColor = MaterialTheme.colorScheme.primary,
            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.padding(vertical = 2.dp)
    )
}
