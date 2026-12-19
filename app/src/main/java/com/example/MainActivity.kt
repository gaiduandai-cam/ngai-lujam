package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.local.LujamDatabase
import com.example.data.preferences.ReaderPreferences
import com.example.data.repository.HymnRepository
import com.example.ui.HymnalViewModel
import com.example.ui.HymnalViewModelFactory
import com.example.ui.components.DonatePromptBanner
import com.example.ui.components.LujamTopHeaderBar
import com.example.ui.components.NumberJumpDialog
import com.example.ui.components.SongSequenceFooterBar
import com.example.ui.components.readerPaletteFor
import com.example.ui.navigation.LujamRoutes
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.HymnEditorScreen
import com.example.ui.screens.HymnReaderScreen
import com.example.ui.screens.HymnsScreen
import com.example.ui.screens.IndexScreen
import com.example.ui.screens.LujamLaunchScreen
import com.example.ui.screens.SetlistScreen
import com.example.ui.screens.SupportScreen
import com.example.ui.theme.NgaiLujamTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = LujamDatabase.getInstance(applicationContext)
        val preferences = ReaderPreferences(applicationContext)
        val repository = HymnRepository(applicationContext, database.hymnDao(), preferences)
        val viewModelFactory = HymnalViewModelFactory(repository)

        setContent {
            NgaiLujamTheme {
                val viewModel: HymnalViewModel = viewModel(factory = viewModelFactory)
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                var minSplashElapsed by remember { mutableStateOf(false) }

                LaunchedEffect(Unit) {
                    delay(1100L)
                    minSplashElapsed = true
                }

                val showLaunchScreen = !minSplashElapsed || uiState.isLoading
                Crossfade(
                    targetState = showLaunchScreen,
                    animationSpec = tween(durationMillis = 360),
                    label = "startup_crossfade"
                ) { isLaunching ->
                    if (isLaunching) {
                        LujamLaunchScreen()
                    } else {
                        NgaiLujamApp(viewModel = viewModel)
                    }
                }
            }
        }
    }
}

@Composable
fun NgaiLujamApp(viewModel: HymnalViewModel) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val coroutineScope = rememberCoroutineScope()

    var showJumpDialog by remember { mutableStateOf(false) }
    var hasShownDonatePrompt by rememberSaveable { mutableStateOf(false) }
    var showDonatePrompt by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(hasShownDonatePrompt) {
        if (!hasShownDonatePrompt) {
            delay(12_000L)
            if (!hasShownDonatePrompt) {
                hasShownDonatePrompt = true
                showDonatePrompt = true
            }
        }
    }

    LaunchedEffect(currentRoute) {
        if (currentRoute == LujamRoutes.ROUTE_SUPPORT) {
            hasShownDonatePrompt = true
            showDonatePrompt = false
        }
    }

    val topLevelRoutes = remember {
        setOf(
            LujamRoutes.ROUTE_HYMNS,
            LujamRoutes.ROUTE_INDEX,
            LujamRoutes.ROUTE_FAVORITES,
            LujamRoutes.ROUTE_SUPPORT,
            LujamRoutes.ROUTE_ABOUT
        )
    }
    val isTopLevelRoute = currentRoute in topLevelRoutes
    val isHomeRoute = currentRoute == LujamRoutes.ROUTE_HYMNS

    val currentHymn = uiState.currentHymn
    val hymnsByNumber = uiState.hymnsByNumber
    val currentIndex = remember(currentHymn?.id, hymnsByNumber) {
        if (currentHymn == null) -1 else hymnsByNumber.indexOfFirst { it.id == currentHymn.id }
    }
    val firstHymn = hymnsByNumber.firstOrNull()
    val lastHymn = hymnsByNumber.lastOrNull()
    val previousHymn = if (currentIndex > 0) hymnsByNumber[currentIndex - 1] else null
    val nextHymn = if (currentIndex in 0 until hymnsByNumber.lastIndex) hymnsByNumber[currentIndex + 1] else null

    val readerPalette = readerPaletteFor(uiState.readerSettings.paperMode)

    fun switchTopTab(route: String) {
        if (route == LujamRoutes.ROUTE_HYMNS) {
            viewModel.updateSearchQuery("")
        }
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun openSongOnHome(hymnId: Int) {
        viewModel.selectCurrentHymn(hymnId)
        viewModel.updateSearchQuery("")
        navController.navigate(LujamRoutes.ROUTE_HYMNS) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = false
            }
            launchSingleTop = true
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            if (isTopLevelRoute) {
                LujamTopHeaderBar(
                    currentRoute = currentRoute,
                    onSelectRoute = ::switchTopTab
                )
            }
        },
        bottomBar = {
            if (isHomeRoute && currentHymn != null) {
                SongSequenceFooterBar(
                    firstHymn = firstHymn,
                    previousHymn = previousHymn,
                    nextHymn = nextHymn,
                    lastHymn = lastHymn,
                    currentHymn = currentHymn,
                    palette = readerPalette,
                    onNavigateToHymn = { targetId ->
                        viewModel.selectCurrentHymn(targetId)
                        viewModel.updateSearchQuery("")
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            NavHost(
                navController = navController,
                startDestination = LujamRoutes.ROUTE_HYMNS
            ) {
                composable(LujamRoutes.ROUTE_HYMNS) {
                    HymnsScreen(
                        uiState = uiState,
                        onSearchQueryChange = viewModel::updateSearchQuery,
                        onSelectHymn = { hymnId ->
                            viewModel.selectCurrentHymn(hymnId)
                        },
                        onToggleFavorite = viewModel::toggleFavorite,
                        onToggleSetlist = viewModel::toggleSetlist,
                        onOpenJumpDial = { showJumpDialog = true },
                        onAddHymn = { navController.navigate(LujamRoutes.editor()) },
                        onEditHymn = { id -> navController.navigate(LujamRoutes.editor(hymnId = id)) },
                        onUpdateFontSize = viewModel::updateFontSize,
                        onUpdatePaperMode = viewModel::updatePaperMode,
                        onUpdateKeepScreenOn = viewModel::updateKeepScreenOn
                    )
                }

                composable(LujamRoutes.ROUTE_INDEX) {
                    IndexScreen(
                        allHymns = uiState.allHymns,
                        sortMode = uiState.sortMode,
                        onToggleSortMode = viewModel::toggleSortMode,
                        onOpenHymn = ::openSongOnHome,
                        onToggleFavorite = viewModel::toggleFavorite,
                        onToggleSetlist = viewModel::toggleSetlist,
                        onAddHymn = { navController.navigate(LujamRoutes.editor()) }
                    )
                }

                composable(LujamRoutes.ROUTE_FAVORITES) {
                    FavoritesScreen(
                        favorites = uiState.favorites,
                        onOpenHymn = ::openSongOnHome,
                        onToggleFavorite = viewModel::toggleFavorite,
                        onToggleSetlist = viewModel::toggleSetlist,
                        onBrowseAll = { switchTopTab(LujamRoutes.ROUTE_INDEX) }
                    )
                }

                composable(LujamRoutes.ROUTE_SETLIST) {
                    SetlistScreen(
                        setlist = uiState.setlist,
                        onOpenHymn = ::openSongOnHome,
                        onRemoveFromSetlist = viewModel::toggleSetlist,
                        onClearSetlist = viewModel::clearSetlist,
                        onBrowseAll = { switchTopTab(LujamRoutes.ROUTE_INDEX) }
                    )
                }

                composable(LujamRoutes.ROUTE_SUPPORT) {
                    SupportScreen(
                        onBack = { switchTopTab(LujamRoutes.ROUTE_HYMNS) },
                        showTopBar = false
                    )
                }

                composable(LujamRoutes.ROUTE_ABOUT) {
                    AboutScreen(
                        totalSongCount = uiState.allHymns.size
                    )
                }

                composable(
                    route = LujamRoutes.ROUTE_READER,
                    arguments = listOf(navArgument("hymnId") { type = NavType.IntType })
                ) { backStackEntry ->
                    val hymnId = backStackEntry.arguments?.getInt("hymnId") ?: -1
                    val hymn by viewModel.observeHymn(hymnId)
                        .collectAsStateWithLifecycle(initialValue = null)

                    HymnReaderScreen(
                        hymn = hymn,
                        allHymns = uiState.allHymns,
                        readerSettings = uiState.readerSettings,
                        onBack = { navController.popBackStack() },
                        onHome = { switchTopTab(LujamRoutes.ROUTE_HYMNS) },
                        onNavigateToHymn = { targetId ->
                            navController.navigate(LujamRoutes.reader(targetId)) {
                                popUpTo(LujamRoutes.ROUTE_READER) {
                                    inclusive = true
                                }
                            }
                        },
                        onEditHymn = { id ->
                            navController.navigate(LujamRoutes.editor(hymnId = id))
                        },
                        onToggleFavorite = viewModel::toggleFavorite,
                        onToggleSetlist = viewModel::toggleSetlist,
                        onUpdateFontSize = viewModel::updateFontSize,
                        onUpdatePaperMode = viewModel::updatePaperMode,
                        onUpdateKeepScreenOn = viewModel::updateKeepScreenOn,
                        onMarkOpened = viewModel::markOpened
                    )
                }

                composable(
                    route = LujamRoutes.ROUTE_EDITOR,
                    arguments = listOf(
                        navArgument("hymnId") {
                            type = NavType.IntType
                            defaultValue = -1
                        },
                        navArgument("prefillNumber") {
                            type = NavType.IntType
                            defaultValue = -1
                        }
                    )
                ) { backStackEntry ->
                    val existingId = backStackEntry.arguments?.getInt("hymnId") ?: -1
                    val prefillNumber = backStackEntry.arguments?.getInt("prefillNumber") ?: -1

                    HymnEditorScreen(
                        existingHymnId = existingId,
                        prefillNumber = prefillNumber,
                        loadHymn = viewModel::getHymnById,
                        onSaveHymn = viewModel::saveHymn,
                        onDeleteHymn = viewModel::deleteHymn,
                        onSavedNavigate = { savedId ->
                            openSongOnHome(savedId)
                        },
                        onDeletedNavigate = {
                            navController.popBackStack(
                                route = LujamRoutes.ROUTE_HYMNS,
                                inclusive = false
                            )
                        },
                        onBack = { navController.popBackStack() }
                    )
                }
            }

            DonatePromptBanner(
                visible = showDonatePrompt &&
                    currentRoute != LujamRoutes.ROUTE_SUPPORT &&
                    !currentRoute.orEmpty().startsWith("editor"),
                onDonateClick = {
                    showDonatePrompt = false
                    hasShownDonatePrompt = true
                    switchTopTab(LujamRoutes.ROUTE_SUPPORT)
                },
                onDismiss = {
                    showDonatePrompt = false
                    hasShownDonatePrompt = true
                },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }

    if (showJumpDialog) {
        val availableNumbers = remember(uiState.allHymns) {
            uiState.allHymns.map { it.number }.toSet()
        }
        NumberJumpDialog(
            availableNumbers = availableNumbers,
            onDismiss = { showJumpDialog = false },
            onJumpToNumber = { number ->
                showJumpDialog = false
                coroutineScope.launch {
                    viewModel.findHymnIdByNumber(number)?.let { id ->
                        openSongOnHome(id)
                    }
                }
            },
            onCreateNumber = { number ->
                showJumpDialog = false
                navController.navigate(LujamRoutes.editor(prefillNumber = number))
            }
        )
    }
}
