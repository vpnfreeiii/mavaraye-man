package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.example.ui.components.CosmicBottomNavigationBar
import com.example.ui.components.CosmicNavigationDrawerContent
import com.example.ui.components.CosmicTopBar
import com.example.ui.screens.AbjadCalculatorScreen
import com.example.ui.screens.CompatibilityScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.NameEnergyScreen
import com.example.ui.screens.PlanetaryHoursScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.CosmicAbjadTheme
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

            val layoutDirection = if (settings.isPersian) LayoutDirection.Rtl else LayoutDirection.Ltr

            CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
                CosmicAbjadTheme(darkTheme = settings.isDarkMode) {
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

    // Back navigation: if drawer is open, close drawer first. If on secondary screen, go back to calculator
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
        Scaffold(
            modifier = Modifier.fillMaxSize(),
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
                when (currentNav) {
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
                        PlanetaryHoursScreen(viewModel = viewModel)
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
