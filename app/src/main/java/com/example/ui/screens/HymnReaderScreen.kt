package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.HymnEntity
import com.example.data.model.ReaderPaperMode
import com.example.data.model.ReaderSettings
import com.example.ui.components.ChristmasHeaderBackdrop
import com.example.ui.components.LujamDisplaySettingsSheet
import com.example.ui.components.LujamSongLyricsPane
import com.example.ui.components.SongSequenceFooterBar
import com.example.ui.components.readerPaletteFor
import com.example.ui.theme.ChristmasGold
import com.example.ui.theme.ChristmasGoldSoft
import com.example.ui.theme.ChristmasHeaderBottom
import com.example.ui.theme.ChristmasHeaderNightBottom
import com.example.ui.theme.ChristmasHeaderNightTop
import com.example.ui.theme.ChristmasHeaderTop
import com.example.ui.theme.ChristmasIvory
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HymnReaderScreen(
    hymn: HymnEntity?,
    allHymns: List<HymnEntity>,
    readerSettings: ReaderSettings,
    onBack: () -> Unit,
    onHome: () -> Unit,
    onNavigateToHymn: (Int) -> Unit,
    onEditHymn: (Int) -> Unit,
    onToggleFavorite: (HymnEntity) -> Unit,
    onToggleSetlist: (HymnEntity) -> Unit,
    onUpdateFontSize: (Float) -> Unit,
    onUpdatePaperMode: (ReaderPaperMode) -> Unit,
    onUpdateKeepScreenOn: (Boolean) -> Unit,
    onMarkOpened: (Int) -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    var showDisplaySheet by remember { mutableStateOf(false) }

    LaunchedEffect(hymn?.id) {
        hymn?.id?.let(onMarkOpened)
    }

    val palette = readerPaletteFor(readerSettings.paperMode)

    val hymnsByNumber = remember(allHymns) {
        allHymns.sortedWith(compareBy<HymnEntity> { it.number }.thenBy { it.title.lowercase() })
    }
    val currentIndex = remember(hymn?.id, hymnsByNumber) {
        if (hymn == null) -1 else hymnsByNumber.indexOfFirst { it.id == hymn.id }
    }
    val firstHymn = hymnsByNumber.firstOrNull()
    val lastHymn = hymnsByNumber.lastOrNull()
    val previousHymn = if (currentIndex > 0) hymnsByNumber[currentIndex - 1] else null
    val nextHymn = if (currentIndex in 0 until hymnsByNumber.lastIndex) hymnsByNumber[currentIndex + 1] else null

    Scaffold(
        containerColor = palette.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            val isNight = readerSettings.paperMode == ReaderPaperMode.NIGHT
            val headerBrush = Brush.verticalGradient(
                colors = if (isNight) {
                    listOf(ChristmasHeaderNightTop, ChristmasHeaderNightBottom)
                } else {
                    listOf(ChristmasHeaderTop, ChristmasHeaderBottom)
                }
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(headerBrush)
            ) {
                ChristmasHeaderBackdrop(
                    isDark = isNight,
                    modifier = Modifier.matchParentSize()
                )
                Column(modifier = Modifier.fillMaxWidth()) {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent,
                            titleContentColor = ChristmasGold,
                            navigationIconContentColor = ChristmasIvory,
                            actionIconContentColor = ChristmasIvory
                        ),
                        navigationIcon = {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("reader_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = stringResource(R.string.cd_back)
                                )
                            }
                        },
                        title = {
                            if (hymn != null) {
                                Surface(
                                    color = ChristmasGoldSoft.copy(alpha = 0.22f),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, ChristmasGoldSoft.copy(alpha = 0.60f))
                                ) {
                                    Text(
                                        text = "Lu No. ${hymn.number}",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = ChristmasGold,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = onHome,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("reader_home_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Home,
                                    contentDescription = stringResource(R.string.cd_home),
                                    tint = ChristmasIvory
                                )
                            }
                        }
                    )
                    HorizontalDivider(
                        thickness = 1.5.dp,
                        color = ChristmasGoldSoft.copy(alpha = 0.62f)
                    )
                }
            }
        },
        bottomBar = {
            if (hymn != null) {
                SongSequenceFooterBar(
                    firstHymn = firstHymn,
                    previousHymn = previousHymn,
                    nextHymn = nextHymn,
                    lastHymn = lastHymn,
                    currentHymn = hymn,
                    palette = palette,
                    onNavigateToHymn = onNavigateToHymn
                )
            }
        }
    ) { innerPadding ->
        if (hymn == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Luzaam not found",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.mutedInk
                )
            }
        } else {
            LujamSongLyricsPane(
                hymn = hymn,
                readerSettings = readerSettings,
                palette = palette,
                onToggleFavorite = onToggleFavorite,
                onOpenDisplaySettings = { showDisplaySheet = true },
                onEditHymn = onEditHymn,
                onCopiedMessage = { message ->
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar(message)
                    }
                },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )
        }
    }

    if (showDisplaySheet) {
        LujamDisplaySettingsSheet(
            readerSettings = readerSettings,
            onDismiss = { showDisplaySheet = false },
            onUpdateFontSize = onUpdateFontSize,
            onUpdatePaperMode = onUpdatePaperMode,
            onUpdateKeepScreenOn = onUpdateKeepScreenOn
        )
    }
}
