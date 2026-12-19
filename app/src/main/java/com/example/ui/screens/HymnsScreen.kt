package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.HymnEntity
import com.example.data.model.ReaderPaperMode
import com.example.ui.HymnalUiState
import com.example.ui.components.HymnRowCard
import com.example.ui.components.LujamDisplaySettingsSheet
import com.example.ui.components.LujamEmptyState
import com.example.ui.components.LujamSongLyricsPane
import com.example.ui.components.readerPaletteFor
import kotlinx.coroutines.launch

@Composable
fun HymnsScreen(
    uiState: HymnalUiState,
    onSearchQueryChange: (String) -> Unit,
    onSelectHymn: (Int) -> Unit,
    onToggleFavorite: (HymnEntity) -> Unit,
    onToggleSetlist: (HymnEntity) -> Unit,
    onOpenJumpDial: () -> Unit,
    onAddHymn: () -> Unit,
    onEditHymn: (Int) -> Unit,
    onUpdateFontSize: (Float) -> Unit,
    onUpdatePaperMode: (ReaderPaperMode) -> Unit,
    onUpdateKeepScreenOn: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = readerPaletteFor(uiState.readerSettings.paperMode)
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    var showDisplaySheet by remember { mutableStateOf(false) }

    val handleSearchAction: () -> Unit = {
        val trimmed = uiState.searchQuery.trim()
        val exactNumber = trimmed.toIntOrNull()
        if (exactNumber != null) {
            val match = uiState.hymnsByNumber.firstOrNull { it.number == exactNumber }
            if (match != null) {
                keyboardController?.hide()
                onSelectHymn(match.id)
                onSearchQueryChange("")
            } else {
                keyboardController?.hide()
            }
        } else if (trimmed.isEmpty()) {
            focusRequester.requestFocus()
            keyboardController?.show()
        } else {
            keyboardController?.hide()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Search Bar Row directly under Home | Index | Save | Donate header
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 760.dp)
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = uiState.searchQuery,
                                onValueChange = onSearchQueryChange,
                                modifier = Modifier
                                    .weight(1f)
                                    .focusRequester(focusRequester)
                                    .testTag("hymn_search_input"),
                                placeholder = {
                                    Text(
                                        text = stringResource(R.string.search_placeholder),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.Search,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                },
                                trailingIcon = {
                                    if (uiState.searchQuery.isNotEmpty()) {
                                        IconButton(
                                            onClick = { onSearchQueryChange("") },
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .testTag("clear_search_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Close,
                                                contentDescription = stringResource(R.string.cd_clear_search)
                                            )
                                        }
                                    }
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(onSearch = { handleSearchAction() }),
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                                )
                            )

                            Button(
                                onClick = handleSearchAction,
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier
                                    .height(52.dp)
                                    .testTag("search_action_button")
                            ) {
                                Text(
                                    text = stringResource(R.string.search_action),
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }

                            Surface(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable(onClick = onOpenJumpDial)
                                    .testTag("open_number_dial_button"),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.Dialpad,
                                        contentDescription = stringResource(R.string.jump_to_number),
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }
                    HorizontalDivider(
                        thickness = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant
                    )
                }
            }

            // Content directly underneath the Search Bar:
            // Either matching search results (when query is non-blank) OR the current song (defaults to Song #1)
            if (uiState.searchQuery.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background),
                    contentAlignment = Alignment.TopCenter
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 760.dp)
                            .testTag("search_results_list"),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item(key = "search_results_header") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${uiState.filteredHymns.size} matching Lujam",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                TextButton(
                                    onClick = {
                                        keyboardController?.hide()
                                        onSearchQueryChange("")
                                    },
                                    modifier = Modifier.testTag("close_search_results_button")
                                ) {
                                    Text("Show Song")
                                }
                            }
                        }

                        if (uiState.filteredHymns.isEmpty()) {
                            item(key = "empty_search") {
                                LujamEmptyState(
                                    icon = Icons.AutoMirrored.Filled.MenuBook,
                                    title = stringResource(R.string.search_empty_title),
                                    body = stringResource(R.string.search_empty_body),
                                    actionLabel = stringResource(R.string.add_hymn),
                                    onAction = onAddHymn
                                )
                            }
                        } else {
                            items(
                                items = uiState.filteredHymns,
                                key = { it.id }
                            ) { hymn ->
                                HymnRowCard(
                                    hymn = hymn,
                                    onClick = {
                                        keyboardController?.hide()
                                        onSelectHymn(hymn.id)
                                        onSearchQueryChange("")
                                    },
                                    onToggleFavorite = { onToggleFavorite(hymn) },
                                    onToggleSetlist = { onToggleSetlist(hymn) }
                                )
                            }
                        }

                        item(key = "search_bottom_spacer") {
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }
                }
            } else {
                val activeHymn = uiState.currentHymn
                if (activeHymn != null) {
                    LujamSongLyricsPane(
                        hymn = activeHymn,
                        readerSettings = uiState.readerSettings,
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
                            .weight(1f)
                            .fillMaxWidth()
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.loading_lujam),
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.mutedInk
                        )
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp)
        )
    }

    if (showDisplaySheet) {
        LujamDisplaySettingsSheet(
            readerSettings = uiState.readerSettings,
            onDismiss = { showDisplaySheet = false },
            onUpdateFontSize = onUpdateFontSize,
            onUpdatePaperMode = onUpdatePaperMode,
            onUpdateKeepScreenOn = onUpdateKeepScreenOn
        )
    }
}
