package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.CosmicBackground
import com.example.ui.components.CosmicMotion
import com.example.ui.components.CosmicBottomNavigationBar
import com.example.ui.components.CosmicNavigationDrawerContent
import com.example.ui.components.CosmicTopBar
import com.example.ui.screens.AbjadCalculatorScreen
import com.example.ui.screens.AstroCalendarScreen
import com.example.ui.screens.CompatibilityScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.NameEnergyScreen
import com.example.ui.screens.PlanetaryHoursScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.CosmicAbjadTheme
import com.example.ui.theme.CosmicThemeId
import com.example.ui.theme.LocalCosmicPalette
import com.example.viewmodel.AppNavDestination
import com.example.viewmodel.CosmicViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val viewModel: CosmicViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settings by viewModel.settings.collectAsState()
            val currentNav by viewModel.currentNav.collectAsState()

            val layoutDirection = if (settings.isPersian) {
                LayoutDirection.Rtl
            } else {
                LayoutDirection.Ltr
            }

            CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
                CosmicAbjadTheme(
                    darkTheme = settings.isDarkMode,
                    themeId = CosmicThemeId.fromName(settings.themeId),
                    fontSizePercent = settings.fontSizePercent,
                    fontWeightPercent = settings.fontWeightPercent
                ) {
                    CosmicApp(
                        viewModel = viewModel,
                        currentNav = currentNav,
                        isPersian = settings.isPersian,
                        isDarkMode = settings.isDarkMode
                    )
                }
            }
        }
    }
}

@Composable
fun CosmicApp(
    viewModel: CosmicViewModel,
    currentNav: AppNavDestination,
    isPersian: Boolean,
    isDarkMode: Boolean
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()

    // زبانه انتخاب‌شده در بخش آسمان: 0 = ساعات کواکب، 1 = تقویم نجومی
    var skyTab by rememberSaveable { mutableStateOf(0) }
    // Spring-morphing position for the sky-tab indicator pill.
    val skyIndicator by animateFloatAsState(
        targetValue = skyTab.toFloat(),
        animationSpec = CosmicMotion.indicatorSpring,
        label = "skyTabIndicator"
    )
    // دکمه برگشت: اول منو بسته می‌شود، بعد به صفحه محاسبه‌گر برمی‌گردد
    BackHandler(enabled = drawerState.isOpen || currentNav != AppNavDestination.CALCULATOR) {
        if (drawerState.isOpen) {
            coroutineScope.launch { drawerState.close() }
        } else {
            viewModel.navigateTo(AppNavDestination.CALCULATOR)
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            CosmicNavigationDrawerContent(
                currentNav = currentNav,
                isPersian = isPersian,
                onSelectDestination = { destination ->
                    viewModel.navigateTo(destination)
                    coroutineScope.launch { drawerState.close() }
                }
            )
        }
    ) {
        // پس‌زمینه کهکشانی متحرک پشت همه صفحه‌ها
        Box(modifier = Modifier.fillMaxSize()) {
            CosmicBackground(modifier = Modifier.fillMaxSize())

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = Color.Transparent,
                contentColor = MaterialTheme.colorScheme.onBackground,
                topBar = {
                    CosmicTopBar(
                        isPersian = isPersian,
                        isDarkMode = isDarkMode,
                        currentNav = currentNav,
                        onOpenDrawer = {
                            coroutineScope.launch {
                                if (drawerState.isClosed) drawerState.open() else drawerState.close()
                            }
                        },
                        onGlobalRefresh = { viewModel.triggerGlobalRefresh() },
                        onResetBirthChart = {
                            if (currentNav == AppNavDestination.CALCULATOR) {
                                viewModel.resetCalculator()
                            } else if (
                                currentNav == AppNavDestination.COMPATIBILITY
                            ) {
                                viewModel.resetCompatibility()
                            } else {
                                viewModel.resetBirthChart()
                            }
                        },
                        onToggleLanguage = { viewModel.toggleLanguage() },
                        onToggleDarkMode = { viewModel.toggleDarkMode() }
                    )
                },
                bottomBar = {
                    CosmicBottomNavigationBar(
                        currentNav = currentNav,
                        isPersian = isPersian,
                        onNavigate = { destination ->
                            viewModel.navigateTo(destination)
                        }
                    )
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    // گذار نرم بین صفحه‌ها: محو + لغزش + بزرگ‌نمایی جزئی
                    AnimatedContent(
                        targetState = currentNav,
                        transitionSpec = {
                            // Shared-axis feel: direction follows destination order,
                            // everything on the same physical spring.
                            val direction =
                                if (targetState.ordinal >= initialState.ordinal) 1 else -1
                            val slideSpring = spring<IntOffset>(
                                dampingRatio = 0.86f,
                                stiffness = Spring.StiffnessMediumLow
                            )
                            (fadeIn(animationSpec = CosmicMotion.screenSpring) +
                                slideInHorizontally(animationSpec = slideSpring) {
                                    direction * it / 6
                                } +
                                scaleIn(
                                    animationSpec = CosmicMotion.screenSpring,
                                    initialScale = 0.965f
                                ))
                                .togetherWith(
                                    fadeOut(animationSpec = CosmicMotion.screenSpring) +
                                        slideOutHorizontally(animationSpec = slideSpring) {
                                            -direction * it / 6
                                        }
                                )
                        },
                        label = "screenTransition",
                        modifier = Modifier.fillMaxSize()
                    ) { destination ->
                        Box(modifier = Modifier.fillMaxSize()) {
                            when (destination) {
                                AppNavDestination.CALCULATOR -> {
                                    AbjadCalculatorScreen(viewModel = viewModel)
                                }

                                AppNavDestination.BIRTH_CHART -> {
                                    com.example.ui.screens.BirthChartScreen(viewModel = viewModel)
                                }

                                AppNavDestination.NAME_ENERGY_FINDER -> {
                                    NameEnergyScreen(viewModel = viewModel)
                                }

                                AppNavDestination.COMPATIBILITY -> {
                                    CompatibilityScreen(viewModel = viewModel)
                                }

                                AppNavDestination.PLANETARY_HOURS -> {
                                    val palette = LocalCosmicPalette.current
                                    Column(modifier = Modifier.fillMaxSize()) {
                                        TabRow(
                                            selectedTabIndex = skyTab,
                                            containerColor = palette.surface.copy(alpha = 0.55f),
                                            contentColor = palette.primary,
                                            indicator = { tabPositions ->
                                                if (tabPositions.isNotEmpty()) {
                                                    // Extrapolate past the ends so the
                                                    // spring overshoot stays visible.
                                                    val from = skyIndicator.toInt().coerceIn(
                                                        0,
                                                        maxOf(0, tabPositions.lastIndex - 1)
                                                    )
                                                    val to = (from + 1)
                                                        .coerceAtMost(tabPositions.lastIndex)
                                                    val fraction = skyIndicator - from
                                                    val left = tabPositions[from].left +
                                                        (tabPositions[to].left -
                                                            tabPositions[from].left) * fraction
                                                    val pillWidth = tabPositions[from].width +
                                                        (tabPositions[to].width -
                                                            tabPositions[from].width) * fraction
                                                    // The indicator slot fills the
                                                    // whole tab row, so pin the
                                                    // 3dp line to the bottom;
                                                    // otherwise it stretches into
                                                    // a solid gold block covering
                                                    // the selected tab label.
                                                    Box(modifier = Modifier.fillMaxSize()) {
                                                        Box(
                                                            modifier = Modifier
                                                                .align(Alignment.BottomStart)
                                                                .offset(x = left)
                                                                .width(pillWidth)
                                                                .height(3.dp)
                                                                .clip(RoundedCornerShape(2.dp))
                                                                .background(palette.primary)
                                                        )
                                                    }
                                                }
                                            },
                                            divider = {},
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 8.dp)
                                                .clip(RoundedCornerShape(16.dp))
                                                .border(
                                                    width = 1.dp,
                                                    color = palette.outline.copy(alpha = 0.35f),
                                                    shape = RoundedCornerShape(16.dp)
                                                )
                                                .testTag("sky_tab_row")
                                        ) {
                                            Tab(
                                                selected = skyTab == 0,
                                                onClick = { skyTab = 0 },
                                                modifier = Modifier.testTag("tab_planetary_hours"),
                                                text = {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Icon(
                                                            imageVector = Icons.Default.Schedule,
                                                            contentDescription = null,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Text(
                                                            text = if (isPersian) "ساعات کواکب" else "Planetary Hours",
                                                            fontWeight = if (skyTab == 0) FontWeight.Bold else FontWeight.Normal,
                                                            fontSize = 12.sp
                                                        )
                                                    }
                                                }
                                            )

                                            Tab(
                                                selected = skyTab == 1,
                                                onClick = { skyTab = 1 },
                                                modifier = Modifier.testTag("tab_astro_calendar"),
                                                text = {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Icon(
                                                            imageVector = Icons.Default.CalendarMonth,
                                                            contentDescription = null,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Text(
                                                            text = if (isPersian) "تقویم نجومی" else "Astro Calendar",
                                                            fontWeight = if (skyTab == 1) FontWeight.Bold else FontWeight.Normal,
                                                            fontSize = 12.sp
                                                        )
                                                    }
                                                }
                                            )
                                        }

                                        AnimatedContent(
                                            targetState = skyTab,
                                            transitionSpec = {
                                                val direction =
                                                    if (targetState >= initialState) 1 else -1
                                                val slideSpring = spring<IntOffset>(
                                                    dampingRatio = 0.86f,
                                                    stiffness = Spring.StiffnessMediumLow
                                                )
                                                (fadeIn(
                                                    animationSpec = CosmicMotion.screenSpring
                                                ) +
                                                    slideInHorizontally(
                                                        animationSpec = slideSpring
                                                    ) { direction * it / 7 })
                                                    .togetherWith(
                                                        fadeOut(
                                                            animationSpec =
                                                                CosmicMotion.screenSpring
                                                        ) +
                                                            slideOutHorizontally(
                                                                animationSpec = slideSpring
                                                            ) { -direction * it / 7 }
                                                    )
                                            },
                                            label = "skyTabTransition",
                                            modifier = Modifier.weight(1f)
                                        ) { tab ->
                                            if (tab == 0) {
                                                PlanetaryHoursScreen(
                                                    viewModel = viewModel,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            } else {
                                                AstroCalendarScreen(
                                                    viewModel = viewModel,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            }
                                        }
                                    }
                                }

                                AppNavDestination.HISTORY -> {
                                    HistoryScreen(viewModel = viewModel)
                                }

                                AppNavDestination.SETTINGS -> {
                                    SettingsScreen(viewModel = viewModel)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
