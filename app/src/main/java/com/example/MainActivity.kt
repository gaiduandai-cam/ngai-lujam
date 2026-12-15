package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.automirrored.outlined.LibraryBooks
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.QueueMusic
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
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
import com.example.ui.components.NumberJumpDialog
import com.example.ui.navigation.LujamRoutes
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.HymnEditorScreen
import com.example.ui.screens.HymnReaderScreen
import com.example.ui.screens.HymnsScreen
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.runtime.LaunchedEffect
import com.example.ui.screens.IndexScreen
import com.example.ui.screens.LujamLaunchScreen
import com.example.ui.screens.SetlistScreen
import com.example.ui.screens.SupportScreen
import com.example.ui.theme.NgaiLujamTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class TopTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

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
    val currentDestination = navBackStackEntry?.destination
    val coroutineScope = rememberCoroutineScope()

    var showJumpDialog by remember { mutableStateOf(false) }

    val topTabs = remember {
        listOf(
            TopTab(
                route = LujamRoutes.ROUTE_HYMNS,
                labelRes = R.string.nav_hymns,
                selectedIcon = Icons.Filled.MenuBook,
                unselectedIcon = Icons.Outlined.MenuBook
            ),
            TopTab(
                route = LujamRoutes.ROUTE_INDEX,
                labelRes = R.string.nav_categories,
                selectedIcon = Icons.AutoMirrored.Filled.LibraryBooks,
                unselectedIcon = Icons.AutoMirrored.Outlined.LibraryBooks
            ),
            TopTab(
                route = LujamRoutes.ROUTE_FAVORITES,
                labelRes = R.string.nav_favorites,
                selectedIcon = Icons.Filled.Favorite,
                unselectedIcon = Icons.Outlined.FavoriteBorder
            ),
            TopTab(
                route = LujamRoutes.ROUTE_SETLIST,
                labelRes = R.string.nav_setlist,
                selectedIcon = Icons.Filled.QueueMusic,
                unselectedIcon = Icons.Outlined.QueueMusic
            )
        )
    }

    val isTopLevelRoute = topTabs.any { tab ->
        currentDestination?.hierarchy?.any { it.route == tab.route } == true
    }
    val showAddFab = currentDestination?.route == LujamRoutes.ROUTE_HYMNS ||
        currentDestination?.route == LujamRoutes.ROUTE_INDEX

    fun switchTopTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (isTopLevelRoute && !useNavigationRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        topTabs.forEach { tab ->
                            val selected = currentDestination?.hierarchy?.any {
                                it.route == tab.route
                            } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { switchTopTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                modifier = Modifier.testTag("nav_tab_${tab.route}")
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                if (showAddFab) {
                    FloatingActionButton(
                        onClick = { navController.navigate(LujamRoutes.editor()) },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.testTag("add_hymn_fab")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = stringResource(R.string.cd_add_hymn)
                        )
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isTopLevelRoute && useNavigationRail) {
                    NavigationRail(
                        modifier = Modifier.fillMaxHeight(),
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ) {
                        topTabs.forEach { tab ->
                            val selected = currentDestination?.hierarchy?.any {
                                it.route == tab.route
                            } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { switchTopTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                modifier = Modifier.testTag("rail_tab_${tab.route}")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    NavHost(
                        navController = navController,
                        startDestination = LujamRoutes.ROUTE_HYMNS
                    ) {
                        composable(LujamRoutes.ROUTE_HYMNS) {
                            HymnsScreen(
                                uiState = uiState,
                                onSearchQueryChange = viewModel::updateSearchQuery,
                                onSelectCategory = viewModel::selectCategory,
                                onClearLetter = { viewModel.selectLetter(null) },
                                onToggleSortMode = viewModel::toggleSortMode,
                                onOpenHymn = { hymnId ->
                                    navController.navigate(LujamRoutes.reader(hymnId))
                                },
                                onToggleFavorite = viewModel::toggleFavorite,
                                onToggleSetlist = viewModel::toggleSetlist,
                                onOpenJumpDial = { showJumpDialog = true },
                                onAddHymn = { navController.navigate(LujamRoutes.editor()) },
                                onOpenSupport = { navController.navigate(LujamRoutes.ROUTE_SUPPORT) }
                            )
                        }

                        composable(LujamRoutes.ROUTE_INDEX) {
                            IndexScreen(
                                allHymns = uiState.allHymns,
                                onSelectCategoryAndBrowse = { category ->
                                    viewModel.selectLetter(null)
                                    viewModel.selectCategory(category)
                                    switchTopTab(LujamRoutes.ROUTE_HYMNS)
                                },
                                onSelectLetterAndBrowse = { letter ->
                                    viewModel.selectCategory(com.example.data.model.HymnCategory.KHRISTIAN_LUZAAM)
                                    viewModel.selectLetter(letter)
                                    switchTopTab(LujamRoutes.ROUTE_HYMNS)
                                },
                                onOpenHymn = { hymnId ->
                                    navController.navigate(LujamRoutes.reader(hymnId))
                                },
                                onOpenSupport = { navController.navigate(LujamRoutes.ROUTE_SUPPORT) }
                            )
                        }

                        composable(LujamRoutes.ROUTE_FAVORITES) {
                            FavoritesScreen(
                                favorites = uiState.favorites,
                                onOpenHymn = { hymnId ->
                                    navController.navigate(LujamRoutes.reader(hymnId))
                                },
                                onToggleFavorite = viewModel::toggleFavorite,
                                onToggleSetlist = viewModel::toggleSetlist,
                                onBrowseAll = { switchTopTab(LujamRoutes.ROUTE_HYMNS) }
                            )
                        }

                        composable(LujamRoutes.ROUTE_SETLIST) {
                            SetlistScreen(
                                setlist = uiState.setlist,
                                onOpenHymn = { hymnId ->
                                    navController.navigate(LujamRoutes.reader(hymnId))
                                },
                                onRemoveFromSetlist = viewModel::toggleSetlist,
                                onClearSetlist = viewModel::clearSetlist,
                                onBrowseAll = { switchTopTab(LujamRoutes.ROUTE_HYMNS) }
                            )
                        }

                        composable(LujamRoutes.ROUTE_SUPPORT) {
                            SupportScreen(
                                onBack = { navController.popBackStack() }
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
                                onHome = {
                                    viewModel.updateSearchQuery("")
                                    viewModel.selectCategory(null)
                                    viewModel.selectLetter(null)
                                    navController.navigate(LujamRoutes.ROUTE_HYMNS) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            inclusive = false
                                        }
                                        launchSingleTop = true
                                    }
                                },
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
                                    navController.navigate(LujamRoutes.reader(savedId)) {
                                        popUpTo(LujamRoutes.ROUTE_EDITOR) {
                                            inclusive = true
                                        }
                                    }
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
                }
            }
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
                        navController.navigate(LujamRoutes.reader(id))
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
