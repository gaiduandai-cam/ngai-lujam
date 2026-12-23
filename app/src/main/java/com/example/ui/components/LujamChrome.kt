package com.example.ui.components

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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.automirrored.outlined.LibraryBooks
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FirstPage
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LastPage
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.HymnEntity
import com.example.data.model.HymnCategory
import com.example.data.model.ReaderPaperMode
import com.example.data.model.ReaderSettings
import com.example.ui.navigation.LujamRoutes
import com.example.ui.theme.ChristmasFooterBottom
import com.example.ui.theme.ChristmasFooterNightBottom
import com.example.ui.theme.ChristmasFooterNightTop
import com.example.ui.theme.ChristmasFooterTop
import com.example.ui.theme.ChristmasGold
import com.example.ui.theme.ChristmasGoldSoft
import com.example.ui.theme.ChristmasHeaderBottom
import com.example.ui.theme.ChristmasHeaderNightBottom
import com.example.ui.theme.ChristmasHeaderNightTop
import com.example.ui.theme.ChristmasHeaderTop
import com.example.ui.theme.ChristmasIvory
import com.example.ui.theme.ChristmasIvoryMuted
import com.example.ui.theme.CrimsonPrimary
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
import kotlin.math.roundToInt

data class ReaderPalette(
    val background: Color,
    val surface: Color,
    val ink: Color,
    val mutedInk: Color,
    val accent: Color,
    val divider: Color
)

fun readerPaletteFor(mode: ReaderPaperMode): ReaderPalette = when (mode) {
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

private data class HeaderNavItem(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@Composable
fun LujamTopHeaderBar(
    currentRoute: String?,
    onSelectRoute: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val items = remember {
        listOf(
            HeaderNavItem(
                route = LujamRoutes.ROUTE_HYMNS,
                labelRes = R.string.nav_hymns,
                selectedIcon = Icons.Filled.Home,
                unselectedIcon = Icons.Outlined.Home
            ),
            HeaderNavItem(
                route = LujamRoutes.ROUTE_INDEX,
                labelRes = R.string.nav_categories,
                selectedIcon = Icons.AutoMirrored.Filled.LibraryBooks,
                unselectedIcon = Icons.AutoMirrored.Outlined.LibraryBooks
            ),
            HeaderNavItem(
                route = LujamRoutes.ROUTE_FAVORITES,
                labelRes = R.string.nav_favorites,
                selectedIcon = Icons.Filled.Favorite,
                unselectedIcon = Icons.Outlined.FavoriteBorder
            ),
            HeaderNavItem(
                route = LujamRoutes.ROUTE_SUPPORT,
                labelRes = R.string.nav_support,
                selectedIcon = Icons.Filled.VolunteerActivism,
                unselectedIcon = Icons.Outlined.VolunteerActivism
            ),
            HeaderNavItem(
                route = LujamRoutes.ROUTE_ABOUT,
                labelRes = R.string.nav_about,
                selectedIcon = Icons.Filled.Info,
                unselectedIcon = Icons.Outlined.Info
            )
        )
    }

    val isDarkTheme = MaterialTheme.colorScheme.background.luminance() < 0.4f
    val headerBrush = Brush.verticalGradient(
        colors = if (isDarkTheme) {
            listOf(ChristmasHeaderNightTop, ChristmasHeaderNightBottom)
        } else {
            listOf(ChristmasHeaderTop, ChristmasHeaderBottom)
        }
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(headerBrush)
    ) {
        ChristmasHeaderBackdrop(
            isDark = isDarkTheme,
            modifier = Modifier.matchParentSize()
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
        ) {
            // Centered App Title Top Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 28.dp, vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.app_full_title),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = ChristmasGold,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("top_bar_app_title")
                )
            }

            HorizontalDivider(
                thickness = 1.dp,
                color = ChristmasGoldSoft.copy(alpha = 0.40f)
            )

            // Header Navigation Bar: Home | Index | Save | Support | About
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp)
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items.forEach { item ->
                        val selected = currentRoute == item.route
                        val containerColor = if (selected) {
                            ChristmasGoldSoft.copy(alpha = 0.24f)
                        } else {
                            Color.Transparent
                        }
                        val borderStroke = if (selected) {
                            BorderStroke(1.dp, ChristmasGoldSoft.copy(alpha = 0.60f))
                        } else {
                            null
                        }
                        val iconTint = if (selected) {
                            ChristmasIvory
                        } else {
                            ChristmasIvoryMuted.copy(alpha = 0.88f)
                        }
                        val labelColor = if (selected) {
                            ChristmasGold
                        } else {
                            ChristmasIvoryMuted.copy(alpha = 0.88f)
                        }

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSelectRoute(item.route) }
                                .testTag("nav_tab_${item.route}"),
                            shape = RoundedCornerShape(12.dp),
                            color = containerColor,
                            border = borderStroke
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .padding(horizontal = 2.dp, vertical = 7.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = stringResource(item.labelRes),
                                    tint = iconTint,
                                    modifier = Modifier.size(19.dp)
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = stringResource(item.labelRes),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = labelColor,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(
                thickness = 1.5.dp,
                color = ChristmasGoldSoft.copy(alpha = 0.62f)
            )
        }
    }
}

@Composable
fun SongSequenceFooterBar(
    firstHymn: HymnEntity?,
    previousHymn: HymnEntity?,
    nextHymn: HymnEntity?,
    lastHymn: HymnEntity?,
    currentHymn: HymnEntity?,
    palette: ReaderPalette,
    onNavigateToHymn: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val canGoFirst = firstHymn != null && currentHymn != null && firstHymn.id != currentHymn.id
    val canGoPrevious = previousHymn != null
    val canGoNext = nextHymn != null
    val canGoLast = lastHymn != null && currentHymn != null && lastHymn.id != currentHymn.id

    val isDarkFooter = palette.surface.luminance() < 0.4f
    val footerBrush = Brush.verticalGradient(
        colors = if (isDarkFooter) {
            listOf(ChristmasFooterNightTop, ChristmasFooterNightBottom)
        } else {
            listOf(ChristmasFooterTop, ChristmasFooterBottom)
        }
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(footerBrush)
    ) {
        ChristmasFooterBackdrop(
            isDark = isDarkFooter,
            modifier = Modifier.matchParentSize()
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            HorizontalDivider(
                thickness = 1.5.dp,
                color = ChristmasGoldSoft.copy(alpha = 0.62f)
            )
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 760.dp)
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FooterNavButton(
                        icon = Icons.Filled.FirstPage,
                        label = stringResource(R.string.first_hymn),
                        numberBadge = firstHymn?.let { "#${it.number}" },
                        enabled = canGoFirst,
                        contentDescription = stringResource(R.string.cd_first_song),
                        onClick = { firstHymn?.let { onNavigateToHymn(it.id) } },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("reader_first_button")
                    )
                    FooterNavButton(
                        icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        label = stringResource(R.string.previous_hymn),
                        numberBadge = previousHymn?.let { "#${it.number}" },
                        enabled = canGoPrevious,
                        contentDescription = stringResource(R.string.previous_hymn),
                        onClick = { previousHymn?.let { onNavigateToHymn(it.id) } },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("reader_prev_button")
                    )
                    FooterNavButton(
                        icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        label = stringResource(R.string.next_hymn),
                        numberBadge = nextHymn?.let { "#${it.number}" },
                        enabled = canGoNext,
                        contentDescription = stringResource(R.string.next_hymn),
                        onClick = { nextHymn?.let { onNavigateToHymn(it.id) } },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("reader_next_button")
                    )
                    FooterNavButton(
                        icon = Icons.Filled.LastPage,
                        label = stringResource(R.string.last_hymn),
                        numberBadge = lastHymn?.let { "#${it.number}" },
                        enabled = canGoLast,
                        contentDescription = stringResource(R.string.cd_last_song),
                        onClick = { lastHymn?.let { onNavigateToHymn(it.id) } },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("reader_last_button")
                    )
                }
            }
        }
    }
}

@Composable
private fun FooterNavButton(
    icon: ImageVector,
    label: String,
    numberBadge: String?,
    enabled: Boolean,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tint = if (enabled) ChristmasIvory else ChristmasIvory.copy(alpha = 0.34f)
    val badgeColor = if (enabled) ChristmasGold else ChristmasIvory.copy(alpha = 0.34f)

    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = enabled, onClick = onClick),
        color = Color.Transparent,
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .padding(horizontal = 4.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = if (numberBadge != null) "$label $numberBadge" else label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (enabled) FontWeight.SemiBold else FontWeight.Normal
                ),
                color = badgeColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun LujamSongLyricsPane(
    hymn: HymnEntity,
    readerSettings: ReaderSettings,
    palette: ReaderPalette,
    onToggleFavorite: (HymnEntity) -> Unit,
    onOpenDisplaySettings: () -> Unit,
    onEditHymn: (Int) -> Unit,
    onCopiedMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val listState = rememberLazyListState()

    LaunchedEffect(hymn.id) {
        listState.scrollToItem(0)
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

    val category = remember(hymn.categoryId) { HymnCategory.fromId(hymn.categoryId) }
    val verses = remember(hymn.versesText) { hymn.parsedVerses() }
    val lyricSize = readerSettings.fontSizeSp.sp
    val lyricLineHeight = (readerSettings.fontSizeSp * 1.56f).sp

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .testTag("song_lyrics_list"),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item(key = "song_header_${hymn.id}") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                color = palette.accent,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = "Lu No. ${hymn.number}",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = if (readerSettings.paperMode == ReaderPaperMode.NIGHT) {
                                        Color(0xFF2B080A)
                                    } else {
                                        Color(0xFFFAF6F0)
                                    },
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                        .testTag("current_song_number_badge")
                                )
                            }
                            if (hymn.tuneOrKey.isNotBlank()) {
                                Text(
                                    text = hymn.tuneOrKey,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.mutedInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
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
                                    tint = if (hymn.isFavorite) palette.accent else palette.mutedInk,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                            IconButton(
                                onClick = onOpenDisplaySettings,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("reader_display_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.TextFields,
                                    contentDescription = stringResource(R.string.cd_display_settings),
                                    tint = palette.mutedInk,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = hymn.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = palette.ink,
                        modifier = Modifier.testTag("current_song_title")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = palette.surface,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = category.rongmeiTitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.accent,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            IconButton(
                                onClick = {
                                    clipboardManager.setText(AnnotatedString(hymn.formattedShareText()))
                                    onCopiedMessage("Lyrics copied to clipboard")
                                },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ContentCopy,
                                    contentDescription = stringResource(R.string.copy),
                                    tint = palette.mutedInk,
                                    modifier = Modifier.size(18.dp)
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
                                        Intent.createChooser(shareIntent, "Share Luzaam")
                                    )
                                },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Share,
                                    contentDescription = stringResource(R.string.cd_share),
                                    tint = palette.mutedInk,
                                    modifier = Modifier.size(18.dp)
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
                                    tint = palette.mutedInk,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = palette.divider)
                }
            }

            if (verses.isNotEmpty()) {
                item(key = "verse_1_${hymn.id}") {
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
                item(key = "chorus_${hymn.id}") {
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

            item(key = "song_bottom_spacer") {
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LujamDisplaySettingsSheet(
    readerSettings: ReaderSettings,
    onDismiss: () -> Unit,
    onUpdateFontSize: (Float) -> Unit,
    onUpdatePaperMode: (ReaderPaperMode) -> Unit,
    onUpdateKeepScreenOn: (Boolean) -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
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

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
