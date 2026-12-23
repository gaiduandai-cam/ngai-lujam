package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.HymnEntity
import com.example.data.model.HymnCategory
import com.example.ui.components.ChristmasHeaderBackdrop
import com.example.ui.theme.ChristmasGold
import com.example.ui.theme.ChristmasGoldSoft
import com.example.ui.theme.ChristmasHeaderBottom
import com.example.ui.theme.ChristmasHeaderNightBottom
import com.example.ui.theme.ChristmasHeaderNightTop
import com.example.ui.theme.ChristmasHeaderTop
import com.example.ui.theme.ChristmasIvory
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HymnEditorScreen(
    existingHymnId: Int,
    prefillNumber: Int,
    loadHymn: suspend (Int) -> HymnEntity?,
    onSaveHymn: suspend (
        existingId: Int?,
        number: Int,
        title: String,
        englishSubtitle: String,
        category: HymnCategory,
        tuneOrKey: String,
        versesText: String,
        chorusText: String
    ) -> Int,
    onDeleteHymn: (Int) -> Unit,
    onSavedNavigate: (Int) -> Unit,
    onDeletedNavigate: () -> Unit,
    onBack: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()
    val isEditing = existingHymnId > 0

    var numberText by remember {
        mutableStateOf(if (prefillNumber > 0) prefillNumber.toString() else "")
    }
    var title by remember { mutableStateOf("") }
    var englishSubtitle by remember { mutableStateOf("") }
    var tuneOrKey by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(HymnCategory.KHRISTIAN_LUZAAM) }
    var versesText by remember { mutableStateOf("") }
    var chorusText by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(existingHymnId) {
        if (existingHymnId > 0) {
            loadHymn(existingHymnId)?.let { hymn ->
                numberText = hymn.number.toString()
                title = hymn.title
                englishSubtitle = hymn.englishSubtitle
                tuneOrKey = hymn.tuneOrKey
                selectedCategory = HymnCategory.fromId(hymn.categoryId)
                versesText = hymn.versesText
                chorusText = hymn.chorusText
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            val isDark = MaterialTheme.colorScheme.background.luminance() < 0.4f
            val headerBrush = Brush.verticalGradient(
                colors = if (isDark) {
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
                    isDark = isDark,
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
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = stringResource(R.string.cd_back)
                                )
                            }
                        },
                        title = {
                            Text(
                                text = if (isEditing) {
                                    stringResource(R.string.edit_hymn)
                                } else {
                                    stringResource(R.string.add_hymn)
                                },
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        },
                        actions = {
                            if (isEditing) {
                                IconButton(
                                    onClick = { showDeleteConfirm = true },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("delete_hymn_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Delete,
                                        contentDescription = stringResource(R.string.delete),
                                        tint = ChristmasGoldSoft
                                    )
                                }
                            }
                        }
                    )
                    HorizontalDivider(
                        thickness = 1.5.dp,
                        color = ChristmasGoldSoft.copy(alpha = 0.62f)
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                OutlinedTextField(
                    value = numberText,
                    onValueChange = { input ->
                        if (input.all { it.isDigit() } && input.length <= 4) {
                            numberText = input
                            errorMessage = null
                        }
                    },
                    label = { Text("Lu Number *") },
                    placeholder = { Text("e.g., 1, 61, 204") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("editor_number_input")
                )

                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        errorMessage = null
                    },
                    label = { Text("Rongmei Luzaam Title *") },
                    placeholder = { Text("e.g., Chunsi jangsi nung phangjaona") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("editor_title_input")
                )

                OutlinedTextField(
                    value = englishSubtitle,
                    onValueChange = { englishSubtitle = it },
                    label = { Text("English Subtitle / Theme (Optional)") },
                    placeholder = { Text("e.g., Behold the Lamb at Calvary") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = tuneOrKey,
                    onValueChange = { tuneOrKey = it },
                    label = { Text("Key / Tune (Optional)") },
                    placeholder = { Text("e.g., Key of G • 4/4") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Category",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HymnCategory.entries.forEach { category ->
                            FilterChip(
                                selected = selectedCategory == category,
                                onClick = { selectedCategory = category },
                                label = { Text(category.rongmeiTitle) }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = versesText,
                    onValueChange = {
                        versesText = it
                        errorMessage = null
                    },
                    label = { Text("Verses (separate stanzas with a blank line) *") },
                    placeholder = { Text("1. First stanza...\n\n2. Second stanza...") },
                    minLines = 6,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("editor_verses_input")
                )

                OutlinedTextField(
                    value = chorusText,
                    onValueChange = { chorusText = it },
                    label = { Text("Chorus / Refrain (Optional)") },
                    placeholder = { Text("Kanloumei puta...") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Button(
                    onClick = {
                        val number = numberText.toIntOrNull()
                        when {
                            number == null || number <= 0 -> {
                                errorMessage = "Please enter a valid Lu number."
                            }
                            title.isBlank() -> {
                                errorMessage = "Please enter the Luzaam title."
                            }
                            versesText.isBlank() -> {
                                errorMessage = "Please enter at least one verse."
                            }
                            else -> {
                                coroutineScope.launch {
                                    val savedId = onSaveHymn(
                                        if (isEditing) existingHymnId else null,
                                        number,
                                        title,
                                        englishSubtitle,
                                        selectedCategory,
                                        tuneOrKey,
                                        versesText,
                                        chorusText
                                    )
                                    onSavedNavigate(savedId)
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("editor_save_button")
                ) {
                    Text(stringResource(R.string.save))
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Luzaam?") },
            text = { Text("This Luzaam will be removed from your local book.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteHymn(existingHymnId)
                        onDeletedNavigate()
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text(stringResource(R.string.delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}
