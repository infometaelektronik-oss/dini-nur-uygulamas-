package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTimeFilled
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.preferences.ThemeMode
import com.example.ui.components.NurSplashOverlay
import com.example.ui.components.NurTopBar
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PrayerTimesScreen
import com.example.ui.screens.QuranScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ToolsHubScreen
import com.example.ui.screens.ToolsSubSection
import com.example.ui.screens.WorshipHubScreen
import com.example.ui.screens.WorshipSubSection
import com.example.ui.theme.NurTheme
import com.example.ui.viewmodel.NurMainViewModel
import com.example.ui.viewmodel.QuranViewModel
import com.example.ui.viewmodel.ToolsViewModel
import com.example.ui.viewmodel.WorshipViewModel
import kotlinx.coroutines.delay
import kotlinx.serialization.Serializable

@Serializable object HomeRoute
@Serializable object PrayersRoute
@Serializable object QuranRoute
@Serializable object WorshipRoute
@Serializable object ToolsRoute
@Serializable object SettingsRoute

private data class TopTabItem(
    val route: Any,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NurAppRoot()
        }
    }
}

@Composable
fun NurAppRoot(
    mainViewModel: NurMainViewModel = viewModel(),
    worshipViewModel: WorshipViewModel = viewModel(),
    quranViewModel: QuranViewModel = viewModel(),
    toolsViewModel: ToolsViewModel = viewModel()
) {
    val mainState by mainViewModel.uiState.collectAsStateWithLifecycle()
    val systemDark = isSystemInDarkTheme()
    val useDark = when (mainState.settings.themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    var showSplash by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(900L)
        showSplash = false
    }

    NurTheme(darkTheme = useDark) {
        val navController = rememberNavController()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val snackbarHostState = remember { SnackbarHostState() }

        var worshipSection by rememberSaveable { mutableStateOf(WorshipSubSection.HUB) }
        var toolsSection by rememberSaveable { mutableStateOf(ToolsSubSection.HUB) }

        LaunchedEffect(mainState.statusMessage) {
            mainState.statusMessage?.let { msg ->
                snackbarHostState.showSnackbar(msg)
                mainViewModel.clearStatusMessage()
            }
        }

        val tabs = remember {
            listOf(
                TopTabItem(HomeRoute, "Ana Sayfa", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
                TopTabItem(PrayersRoute, "Vakitler", Icons.Filled.AccessTimeFilled, Icons.Outlined.AccessTime, "nav_prayers"),
                TopTabItem(QuranRoute, "Kuran", Icons.Filled.MenuBook, Icons.Outlined.MenuBook, "nav_quran"),
                TopTabItem(WorshipRoute, "İbadet", Icons.Filled.VolunteerActivism, Icons.Outlined.VolunteerActivism, "nav_worship"),
                TopTabItem(ToolsRoute, "Araçlar", Icons.Filled.Explore, Icons.Outlined.Explore, "nav_tools")
            )
        }

        val isSettings = backStackEntry?.destination?.hasRoute(SettingsRoute::class) == true
        val isWorship = backStackEntry?.destination?.hasRoute(WorshipRoute::class) == true
        val isTools = backStackEntry?.destination?.hasRoute(ToolsRoute::class) == true

        val topBarTitle = when {
            isSettings -> "Ayarlar"
            isWorship && worshipSection != WorshipSubSection.HUB -> worshipSection.title
            isTools && toolsSection != ToolsSubSection.HUB -> toolsSection.title
            else -> null
        }
        val showTopBack = isSettings ||
            (isWorship && worshipSection != WorshipSubSection.HUB) ||
            (isTools && toolsSection != ToolsSubSection.HUB)

        fun navigateToTab(route: Any) {
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        Box(modifier = Modifier.fillMaxSize()) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useRail = maxWidth >= 600.dp

                Row(modifier = Modifier.fillMaxSize()) {
                    if (useRail && !isSettings) {
                        NavigationRail {
                            tabs.forEach { tab ->
                                val selected = backStackEntry?.destination?.hasRoute(tab.route::class) == true
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = {
                                        if (tab.route is WorshipRoute) worshipSection = WorshipSubSection.HUB
                                        if (tab.route is ToolsRoute) toolsSection = ToolsSubSection.HUB
                                        navigateToTab(tab.route)
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label) },
                                    modifier = Modifier.testTag(tab.tag)
                                )
                            }
                        }
                    }

                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        contentWindowInsets = WindowInsets.safeDrawing,
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        topBar = {
                            NurTopBar(
                                title = topBarTitle,
                                showBack = showTopBack,
                                onBack = {
                                    when {
                                        isSettings -> navController.popBackStack()
                                        isWorship && worshipSection != WorshipSubSection.HUB -> worshipSection = WorshipSubSection.HUB
                                        isTools && toolsSection != ToolsSubSection.HUB -> toolsSection = ToolsSubSection.HUB
                                    }
                                },
                                onOpenSettings = {
                                    if (!isSettings) {
                                        navController.navigate(SettingsRoute) { launchSingleTop = true }
                                    }
                                }
                            )
                        },
                        bottomBar = {
                            if (!useRail && !isSettings) {
                                NavigationBar {
                                    tabs.forEach { tab ->
                                        val selected = backStackEntry?.destination?.hasRoute(tab.route::class) == true
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = {
                                                if (tab.route is WorshipRoute) worshipSection = WorshipSubSection.HUB
                                                if (tab.route is ToolsRoute) toolsSection = ToolsSubSection.HUB
                                                navigateToTab(tab.route)
                                            },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                    contentDescription = tab.label
                                                )
                                            },
                                            label = { Text(tab.label) },
                                            modifier = Modifier.testTag(tab.tag)
                                        )
                                    }
                                }
                            }
                        }
                    ) { innerPadding ->
                        NavHost(
                            navController = navController,
                            startDestination = HomeRoute,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            composable<HomeRoute> {
                                HomeScreen(
                                    state = mainState,
                                    onOpenPrayers = { navigateToTab(PrayersRoute) },
                                    onOpenQuran = { navigateToTab(QuranRoute) },
                                    onOpenJuz = { juz ->
                                        quranViewModel.openAtJuz(juz)
                                        navigateToTab(QuranRoute)
                                    },
                                    onToggleTodayJuzDone = { day ->
                                        worshipViewModel.toggleRamadanJuzDay(day)
                                    },
                                    onOpenRamadanCalendar = {
                                        worshipSection = WorshipSubSection.RAMADAN_JUZ
                                        navigateToTab(WorshipRoute)
                                    },
                                    onOpenQibla = {
                                        toolsSection = ToolsSubSection.QIBLA
                                        navigateToTab(ToolsRoute)
                                    },
                                    onOpenZikir = {
                                        worshipSection = WorshipSubSection.ZIKIR
                                        navigateToTab(WorshipRoute)
                                    },
                                    onOpenPrayerGuide = {
                                        worshipSection = WorshipSubSection.PRAYER_GUIDE
                                        navigateToTab(WorshipRoute)
                                    },
                                    onOpenReligiousDays = {
                                        toolsSection = ToolsSubSection.RELIGIOUS_DAYS
                                        navigateToTab(ToolsRoute)
                                    },
                                    onOpenEsma = {
                                        toolsSection = ToolsSubSection.ESMA
                                        navigateToTab(ToolsRoute)
                                    },
                                    onOpenDuaHadis = {
                                        toolsSection = ToolsSubSection.DUA_HADIS
                                        navigateToTab(ToolsRoute)
                                    }
                                )
                            }
                            composable<PrayersRoute> {
                                PrayerTimesScreen(
                                    state = mainState,
                                    viewModel = mainViewModel
                                )
                            }
                            composable<QuranRoute> {
                                QuranScreen(
                                    quranViewModel = quranViewModel,
                                    mainViewModel = mainViewModel
                                )
                            }
                            composable<WorshipRoute> {
                                WorshipHubScreen(
                                    activeSection = worshipSection,
                                    onSelectSection = { worshipSection = it },
                                    onOpenJuzInQuran = { juz ->
                                        quranViewModel.openAtJuz(juz)
                                        navigateToTab(QuranRoute)
                                    },
                                    mainState = mainState,
                                    mainViewModel = mainViewModel,
                                    worshipViewModel = worshipViewModel
                                )
                            }
                            composable<ToolsRoute> {
                                ToolsHubScreen(
                                    activeSection = toolsSection,
                                    onSelectSection = { toolsSection = it },
                                    mainState = mainState,
                                    mainViewModel = mainViewModel,
                                    toolsViewModel = toolsViewModel
                                )
                            }
                            composable<SettingsRoute> {
                                SettingsScreen(
                                    state = mainState,
                                    viewModel = mainViewModel
                                )
                            }
                        }
                    }
                }
            }

            NurSplashOverlay(visible = showSplash)
        }
    }
}
