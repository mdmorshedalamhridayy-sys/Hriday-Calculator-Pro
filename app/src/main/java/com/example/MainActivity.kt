package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.compose.ui.unit.dp
import com.example.ads.AdManager
import com.example.navigation.AppRoutes
import com.example.screens.AboutScreen
import com.example.screens.AppLockScreen
import com.example.screens.CalculatorScreen
import com.example.screens.HistoryScreen
import com.example.screens.HomeScreen
import com.example.screens.SettingsScreen
import com.example.screens.ToolDetailScreen
import com.example.screens.ToolsScreen
import com.example.tools.ToolCatalog
import com.example.ui.MainViewModel
import com.example.ui.theme.HridayCalculatorTheme
import com.example.utils.AppStrings
import com.example.widget.QuickCalcWidgetProvider
import kotlinx.coroutines.launch

private data class TopNavItem(
    val route: String,
    val label: String,
    val iconSelected: ImageVector,
    val iconUnselected: ImageVector
)

class MainActivity : ComponentActivity() {

    private lateinit var adManager: AdManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        adManager = AdManager(applicationContext)

        val widgetTarget = intent?.getStringExtra(QuickCalcWidgetProvider.EXTRA_WIDGET_TARGET)

        setContent {
            val vm: MainViewModel = viewModel()
            val settings by vm.settings.collectAsStateWithLifecycle()
            val isUnlocked by vm.isUnlocked.collectAsStateWithLifecycle()

            LaunchedEffect(Unit) {
                kotlinx.coroutines.delay(800L)
                adManager.gatherConsentAndInitialize(this@MainActivity)
            }

            HridayCalculatorTheme(
                themeMode = settings.themeMode,
                accentTheme = settings.accentTheme,
                language = settings.language
            ) {
                if (settings.appLockEnabled && !isUnlocked) {
                    AppLockScreen(
                        language = settings.language,
                        onUnlockAttempt = { vm.unlockWithPin(it) }
                    )
                } else {
                    HridayAppShell(
                        activity = this,
                        vm = vm,
                        adManager = adManager,
                        widgetTarget = widgetTarget
                    )
                }
            }
        }
    }
}

@Composable
private fun HridayAppShell(
    activity: ComponentActivity,
    vm: MainViewModel,
    adManager: AdManager,
    widgetTarget: String?
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val settings by vm.settings.collectAsStateWithLifecycle()
    val calcState by vm.calcState.collectAsStateWithLifecycle()
    val historyQuery by vm.historyQuery.collectAsStateWithLifecycle()
    val historyItems by vm.historyItems.collectAsStateWithLifecycle()
    val recentHistory by vm.recentHistory.collectAsStateWithLifecycle()
    val favoriteIds by vm.favoriteIds.collectAsStateWithLifecycle()
    val todayCalcs by vm.todayCalculations.collectAsStateWithLifecycle()
    val totalCalcs by vm.totalCalculations.collectAsStateWithLifecycle()
    val toolsUsed by vm.totalToolsUsed.collectAsStateWithLifecycle()
    val toolsQuery by vm.toolsQuery.collectAsStateWithLifecycle()
    val selectedCategory by vm.selectedCategory.collectAsStateWithLifecycle()
    val bdOnly by vm.bdOnlyFilter.collectAsStateWithLifecycle()
    val favOnly by vm.favoritesOnlyFilter.collectAsStateWithLifecycle()
    val filteredTools by vm.filteredTools.collectAsStateWithLifecycle()
    val adStatus by adManager.status.collectAsStateWithLifecycle()

    val lang = settings.language
    val navBackStack by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStack?.destination?.route

    fun showMessage(msg: String) {
        scope.launch { snackbarHostState.showSnackbar(msg) }
    }

    fun navigateTop(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun openTool(toolId: String) {
        navController.navigate(AppRoutes.toolDetail(toolId))
        scope.launch {
            if (vm.onToolOpenedAndShouldShowInterstitial()) {
                adManager.maybeShowInterstitial(
                    activity = activity,
                    isAdFree = settings.isAdFreeActive,
                    toolOpensCount = settings.toolOpensSinceInterstitial + 1,
                    lastShownMillis = settings.lastInterstitialMillis,
                    onShown = { vm.markInterstitialShown() }
                )
            }
        }
    }

    LaunchedEffect(widgetTarget) {
        when (widgetTarget) {
            "calculator" -> navigateTop(AppRoutes.CALCULATOR)
            "scientific" -> {
                vm.toggleScientific(true)
                navigateTop(AppRoutes.CALCULATOR)
            }
            "tools" -> navigateTop(AppRoutes.TOOLS)
            "bd_hub" -> {
                vm.setBdOnlyFilter(true)
                navigateTop(AppRoutes.TOOLS)
            }
        }
    }

    val topNavItems = remember(lang) {
        listOf(
            TopNavItem(AppRoutes.HOME, AppStrings.navHome.get(lang), Icons.Rounded.Home, Icons.Outlined.Home),
            TopNavItem(AppRoutes.CALCULATOR, AppStrings.navCalc.get(lang), Icons.Rounded.Calculate, Icons.Outlined.Calculate),
            TopNavItem(AppRoutes.TOOLS, AppStrings.navTools.get(lang), Icons.Rounded.GridView, Icons.Outlined.GridView),
            TopNavItem(AppRoutes.HISTORY, AppStrings.navHistory.get(lang), Icons.Rounded.History, Icons.Outlined.History),
            TopNavItem(AppRoutes.SETTINGS, AppStrings.navSettings.get(lang), Icons.Rounded.Settings, Icons.Outlined.Settings)
        )
    }

    val showChrome = currentRoute in topNavItems.map { it.route }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (showChrome && !useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        topNavItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTop(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.iconSelected else item.iconUnselected,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label, maxLines = 1) },
                                modifier = Modifier.testTag("nav_${item.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showChrome && useRail) {
                    NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                        topNavItems.forEach { item ->
                            val selected = currentRoute == item.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTop(item.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.iconSelected else item.iconUnselected,
                                        contentDescription = item.label
                                    )
                                },
                                label = { Text(item.label, maxLines = 1) }
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = AppRoutes.HOME,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(AppRoutes.HOME) {
                        HomeScreen(
                            settings = settings,
                            todayCalcs = todayCalcs,
                            totalCalcs = totalCalcs,
                            toolsUsed = toolsUsed,
                            favoriteIds = favoriteIds,
                            recentHistory = recentHistory,
                            canRequestAds = adStatus.canRequestAds,
                            onOpenBasicCalc = {
                                vm.toggleScientific(false)
                                navigateTop(AppRoutes.CALCULATOR)
                            },
                            onOpenScientific = {
                                vm.toggleScientific(true)
                                navigateTop(AppRoutes.CALCULATOR)
                            },
                            onOpenAllTools = {
                                vm.setSelectedCategory(null)
                                navigateTop(AppRoutes.TOOLS)
                            },
                            onOpenBdHub = {
                                vm.setBdOnlyFilter(true)
                                navigateTop(AppRoutes.TOOLS)
                            },
                            onOpenFavorites = {
                                vm.setFavoritesOnlyFilter(true)
                                navigateTop(AppRoutes.TOOLS)
                            },
                            onOpenHistory = { navigateTop(AppRoutes.HISTORY) },
                            onSearchSubmit = { q ->
                                vm.setToolsQuery(q)
                                navigateTop(AppRoutes.TOOLS)
                            },
                            onOpenTool = { openTool(it) },
                            onToggleFavorite = { vm.toggleFavorite(it) }
                        )
                    }

                    composable(AppRoutes.CALCULATOR) {
                        CalculatorScreen(
                            state = calcState,
                            settings = settings,
                            onToken = vm::appendToken,
                            onBackspace = vm::backspace,
                            onClear = vm::clearAll,
                            onEvaluate = vm::evaluateExpression,
                            onToggleParen = vm::toggleParenthesis,
                            onToggleSci = { vm.toggleScientific() },
                            onToggleAngleUnit = vm::toggleAngleUnit,
                            onToggleSciNotation = vm::toggleScientificNotation,
                            onMemoryAdd = vm::memoryAdd,
                            onMemorySub = vm::memorySub,
                            onMemoryRecall = vm::memoryRecall,
                            onMemoryClear = vm::memoryClear,
                            onPaste = vm::insertPaste,
                            onMessage = ::showMessage
                        )
                    }

                    composable(AppRoutes.TOOLS) {
                        ToolsScreen(
                            settings = settings,
                            query = toolsQuery,
                            selectedCategory = selectedCategory,
                            bdOnly = bdOnly,
                            favoritesOnly = favOnly,
                            tools = filteredTools,
                            favoriteIds = favoriteIds,
                            canRequestAds = adStatus.canRequestAds,
                            onQueryChange = vm::setToolsQuery,
                            onSelectCategory = vm::setSelectedCategory,
                            onToggleBdOnly = vm::setBdOnlyFilter,
                            onToggleFavOnly = vm::setFavoritesOnlyFilter,
                            onOpenTool = { openTool(it) },
                            onToggleFavorite = { vm.toggleFavorite(it) }
                        )
                    }

                    composable(AppRoutes.TOOL_DETAIL) { entry ->
                        val toolId = entry.arguments?.getString("toolId") ?: ""
                        val tool = remember(toolId) { ToolCatalog.findById(toolId) }
                        if (tool != null) {
                            ToolDetailScreen(
                                tool = tool,
                                isFavorite = tool.id in favoriteIds,
                                settings = settings,
                                onBack = { navController.popBackStack() },
                                onToggleFavorite = { vm.toggleFavorite(tool.id) },
                                onSaveResult = { expr, res -> vm.saveToolResult(tool, expr, res) },
                                onMessage = ::showMessage
                            )
                        }
                    }

                    composable(AppRoutes.HISTORY) {
                        HistoryScreen(
                            settings = settings,
                            query = historyQuery,
                            items = historyItems,
                            canRequestAds = adStatus.canRequestAds,
                            onQueryChange = vm::setHistoryQuery,
                            onTogglePin = vm::togglePin,
                            onDeleteItem = vm::deleteHistoryItem,
                            onClearUnpinned = vm::clearUnpinnedHistory,
                            onClearAll = vm::clearAllHistory,
                            onReuseCalculation = { expr, res ->
                                vm.loadExpressionFromHistory(expr, res)
                                navigateTop(AppRoutes.CALCULATOR)
                            },
                            onMessage = ::showMessage
                        )
                    }

                    composable(AppRoutes.SETTINGS) {
                        SettingsScreen(
                            settings = settings,
                            repository = vm.repository,
                            adManager = adManager,
                            onSetThemeMode = vm::setThemeMode,
                            onSetAccentTheme = vm::setAccentTheme,
                            onSetLanguage = vm::setLanguage,
                            onSetBengaliDigits = vm::setUseBengaliDigits,
                            onSetHaptic = vm::setHapticEnabled,
                            onSetSound = vm::setSoundEnabled,
                            onSetPrecision = vm::setDecimalPrecision,
                            onSetCompactKeypad = vm::setCompactKeypad,
                            onSetScientificDefault = vm::setScientificDefault,
                            onEnablePin = vm::enableAppLock,
                            onDisablePin = vm::disableAppLock,
                            onGrantAdFree = vm::grantAdFreePass,
                            onOpenAbout = { navController.navigate(AppRoutes.ABOUT) },
                            onMessage = ::showMessage
                        )
                    }

                    composable(AppRoutes.ABOUT) {
                        AboutScreen(
                            language = settings.language,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
