package com.example.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.view.WindowManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material.icons.filled.PlaylistAddCheck
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.HymnEntity
import com.example.data.model.HymnCategory
import com.example.data.model.ReaderPaperMode
import com.example.data.model.ReaderSettings
import com.example.ui.theme.DarkCrimsonPrimary
import com.example.ui.theme.DarkGold
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkLight
import com.example.ui.theme.InkLightMuted
import com.example.ui.theme.InkMuted
import com.example.ui.theme.LoraFontFamily
import com.example.ui.theme.NightBg
import com.example.ui.theme.NightSurfaceContainer
import com.example.ui.theme.ParchmentBg
import com.example.ui.theme.ParchmentSurfaceContainer
import com.example.ui.theme.SepiaReaderAccent
import com.example.ui.theme.SepiaReaderBg
import com.example.ui.theme.SepiaReaderInk
import com.example.ui.theme.SepiaReaderSurface
import com.example.ui.theme.CrimsonPrimary
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private data class ReaderPalette(
    val background: Color,
    val surface: Color,
    val ink: Color,
    val mutedInk: Color,
    val accent: Color,
    val divider: Color
)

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
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    var showDisplaySheet by remember { mutableStateOf(false) }

    LaunchedEffect(hymn?.id) {
        hymn?.id?.let(onMarkOpened)
    }

    DisposableEffect(readerSettings.keepScreenOn, context) {
        val activity = context.findActivity()
        if (readerSettings.keepScreenOn) {
            activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    val palette = when (readerSettings.paperMode) {
        ReaderPaperMode.IVORY -> ReaderPalette(
            background = ParchmentBg,
            surface = ParchmentSurfaceContainer,
            ink = InkDark,
            mutedInk = InkMuted,
            accent = CrimsonPrimary,
            divider = Color(0xFFE0D5C8)
        )
        ReaderPaperMode.SEPIA -> ReaderPalette(
            background = SepiaReaderBg,
            surface = SepiaReaderSurface,
            ink = SepiaReaderInk,
            mutedInk = Color(0xFF6B5340),
            accent = SepiaReaderAccent,
            divider = Color(0xFFD9C5A4)
        )
        ReaderPaperMode.NIGHT -> ReaderPalette(
            background = NightBg,
            surface = NightSurfaceContainer,
            ink = InkLight,
            mutedInk = InkLightMuted,
            accent = DarkCrimsonPrimary,
            divider = Color(0xFF3A302A)
        )
    }

    val hymnsByNumber = remember(allHymns) {
        allHymns.sortedWith(compareBy<HymnEntity> { it.number }.thenBy { it.title.lowercase() })
    }
    val currentIndex = remember(hymn?.id, hymnsByNumber) {
        if (hymn == null) -1 else hymnsByNumber.indexOfFirst { it.id == hymn.id }
    }
    val previousHymn = if (currentIndex > 0) hymnsByNumber[currentIndex - 1] else null
    val nextHymn = if (currentIndex in 0 until hymnsByNumber.lastIndex) hymnsByNumber[currentIndex + 1] else null

    Scaffold(
        containerColor = palette.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = palette.background,
                    titleContentColor = palette.ink,
                    navigationIconContentColor = palette.ink,
                    actionIconContentColor = palette.ink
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
                            color = palette.surface,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = "Lu No. ${hymn.number}",
                                style = MaterialTheme.typography.labelLarge,
                                color = palette.accent,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                },
                actions = {
                    if (hymn != null) {
                        IconButton(
                            onClick = { onToggleFavorite(hymn) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("reader_favorite_button")
                        ) {
                            Icon(
                                imageVector = if (hymn.isFavorite) {
                                    Icons.Filled.Favorite
                                } else {
                                    Icons.Filled.FavoriteBorder
                                },
                                contentDescription = stringResource(R.string.cd_favorite),
                                tint = if (hymn.isFavorite) palette.accent else palette.mutedInk
                            )
                        }
                        IconButton(
                            onClick = { onToggleSetlist(hymn) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("reader_setlist_button")
                        ) {
                            Icon(
                                imageVector = if (hymn.isInSetlist) {
                                    Icons.Filled.PlaylistAddCheck
                                } else {
                                    Icons.Filled.PlaylistAdd
                                },
                                contentDescription = stringResource(R.string.add_to_service),
                                tint = if (hymn.isInSetlist) palette.accent else palette.mutedInk
                            )
                        }
                        IconButton(
                            onClick = { showDisplaySheet = true },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("reader_display_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.TextFields,
                                contentDescription = stringResource(R.string.cd_display_settings)
                            )
                        }
                    }
                    IconButton(
                        onClick = onHome,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("reader_home_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Home,
                            contentDescription = stringResource(R.string.cd_home),
                            tint = palette.ink
                        )
                    }
                }
            )
        },
        bottomBar = {
            if (hymn != null) {
                BottomAppBar(
                    containerColor = palette.surface,
                    contentColor = palette.ink,
                    modifier = Modifier.navigationBarsPadding()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = { previousHymn?.let { onNavigateToHymn(it.id) } },
                            enabled = previousHymn != null,
                            modifier = Modifier.testTag("reader_prev_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = previousHymn?.let { "#${it.number}" }
                                    ?: stringResource(R.string.previous_hymn),
                                color = if (previousHymn != null) palette.ink else palette.mutedInk.copy(alpha = 0.4f)
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            IconButton(
                                onClick = {
                                    clipboardManager.setText(AnnotatedString(hymn.formattedShareText()))
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar("Lyrics copied to clipboard")
                                    }
                                },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ContentCopy,
                                    contentDescription = stringResource(R.string.copy),
                                    tint = palette.mutedInk
                                )
                            }
                            IconButton(
                                onClick = {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_SUBJECT, "Lu No. ${hymn.number} - ${hymn.title}")
                                        putExtra(Intent.EXTRA_TEXT, hymn.formattedShareText())
                                    }
                                    context.startActivity(
                                        Intent.createChooser(shareIntent, "Share Lujam")
                                    )
                                },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Share,
                                    contentDescription = stringResource(R.string.cd_share),
                                    tint = palette.mutedInk
                                )
                            }
                            IconButton(
                                onClick = { onEditHymn(hymn.id) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("reader_edit_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Edit,
                                    contentDescription = stringResource(R.string.edit_hymn),
                                    tint = palette.mutedInk
                                )
                            }
                        }

                        TextButton(
                            onClick = { nextHymn?.let { onNavigateToHymn(it.id) } },
                            enabled = nextHymn != null,
                            modifier = Modifier.testTag("reader_next_button")
                        ) {
                            Text(
                                text = nextHymn?.let { "#${it.number}" }
                                    ?: stringResource(R.string.next_hymn),
                                color = if (nextHymn != null) palette.ink else palette.mutedInk.copy(alpha = 0.4f)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null
                            )
                        }
                    }
                }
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
                    text = "Lujam not found",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.mutedInk
                )
            }
        } else {
            val category = remember(hymn.categoryId) { HymnCategory.fromId(hymn.categoryId) }
            val verses = remember(hymn.versesText) { hymn.parsedVerses() }
            val lyricSize = readerSettings.fontSizeSp.sp
            val lyricLineHeight = (readerSettings.fontSizeSp * 1.56f).sp

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 680.dp),
                    contentPadding = PaddingValues(horizontal = 22.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    item(key = "reader_header") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = palette.surface,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = category.rongmeiTitle,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = palette.accent,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Text(
                                    text = hymn.tuneOrKey,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.mutedInk
                                )
                            }

                            Text(
                                text = hymn.title,
                                style = MaterialTheme.typography.headlineLarge,
                                color = palette.ink
                            )

                            if (hymn.englishSubtitle.isNotBlank()) {
                                Text(
                                    text = hymn.englishSubtitle,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontStyle = FontStyle.Italic
                                    ),
                                    color = palette.mutedInk
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))
                            HorizontalDivider(color = palette.divider)
                        }
                    }

                    if (verses.isNotEmpty()) {
                        item(key = "verse_1") {
                            Text(
                                text = verses.first(),
                                fontFamily = LoraFontFamily,
                                fontSize = lyricSize,
                                lineHeight = lyricLineHeight,
                                color = palette.ink
                            )
                        }
                    }

                    if (hymn.chorusText.isNotBlank()) {
                        item(key = "chorus_block") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Min)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(palette.surface)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(5.dp)
                                        .fillMaxHeight()
                                        .background(
                                            if (readerSettings.paperMode == ReaderPaperMode.NIGHT) {
                                                DarkGold
                                            } else {
                                                palette.accent
                                            }
                                        )
                                )
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.chorus_label).uppercase(),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = palette.accent
                                    )
                                    Text(
                                        text = hymn.chorusText.trim(),
                                        fontFamily = LoraFontFamily,
                                        fontStyle = FontStyle.Italic,
                                        fontSize = lyricSize,
                                        lineHeight = lyricLineHeight,
                                        color = palette.ink
                                    )
                                }
                            }
                        }
                    }

                    if (verses.size > 1) {
                        items(verses.drop(1)) { verse ->
                            Text(
                                text = verse,
                                fontFamily = LoraFontFamily,
                                fontSize = lyricSize,
                                lineHeight = lyricLineHeight,
                                color = palette.ink
                            )
                        }
                    }

                    item(key = "bottom_spacer") {
                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }
    }

    if (showDisplaySheet) {
        ModalBottomSheet(
            onDismissRequest = { showDisplaySheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Text(
                    text = stringResource(R.string.reading_controls),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.font_size_label),
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = "${readerSettings.fontSizeSp.roundToInt()} sp",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Slider(
                        value = readerSettings.fontSizeSp,
                        onValueChange = onUpdateFontSize,
                        valueRange = 14f..28f,
                        steps = 13,
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.paper_theme_label),
                        style = MaterialTheme.typography.titleSmall
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ReaderPaperMode.entries.forEach { mode ->
                            val selected = readerSettings.paperMode == mode
                            val previewBg = when (mode) {
                                ReaderPaperMode.IVORY -> ParchmentBg
                                ReaderPaperMode.SEPIA -> SepiaReaderBg
                                ReaderPaperMode.NIGHT -> NightBg
                            }
                            val previewInk = when (mode) {
                                ReaderPaperMode.IVORY -> InkDark
                                ReaderPaperMode.SEPIA -> SepiaReaderInk
                                ReaderPaperMode.NIGHT -> InkLight
                            }
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onUpdatePaperMode(mode) }
                                    .testTag("paper_mode_${mode.name}"),
                                color = previewBg,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.outline
                                    }
                                )
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = mode.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = previewInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.keep_screen_on_label),
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = stringResource(R.string.keep_screen_on_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Switch(
                        checked = readerSettings.keepScreenOn,
                        onCheckedChange = onUpdateKeepScreenOn
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
