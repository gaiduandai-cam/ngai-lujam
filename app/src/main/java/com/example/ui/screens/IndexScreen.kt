package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.SortByAlpha
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.HymnEntity
import com.example.data.model.HymnCategory
import com.example.data.model.LujamSortMode
import com.example.ui.components.HymnRowCard

@Composable
fun IndexScreen(
    allHymns: List<HymnEntity>,
    sortMode: LujamSortMode,
    onToggleSortMode: () -> Unit,
    onOpenHymn: (Int) -> Unit,
    onToggleFavorite: (HymnEntity) -> Unit,
    onToggleSetlist: (HymnEntity) -> Unit,
    onAddHymn: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategoryId by rememberSaveable { mutableStateOf(HymnCategory.KHRISTIAN_LUZAAM.id) }
    var selectedLetter by rememberSaveable { mutableStateOf<String?>(null) }

    val selectedCategory = remember(selectedCategoryId) { HymnCategory.fromId(selectedCategoryId) }

    val groupedCounts = remember(allHymns) {
        HymnCategory.entries.associate { category ->
            category.id to allHymns.count { it.belongsToCategory(category) }
        }
    }

    val categoryHymns = remember(allHymns, selectedCategory) {
        allHymns.filter { it.belongsToCategory(selectedCategory) }
    }

    val letterCounts = remember(categoryHymns) {
        categoryHymns
            .mapNotNull { hymn ->
                hymn.title.trimStart().firstOrNull()?.uppercaseChar()?.let { ch ->
                    if (ch.isLetter()) ch.toString() else null
                }
            }
            .groupingBy { it }
            .eachCount()
            .toSortedMap()
    }

    val displayedHymns = remember(categoryHymns, selectedLetter, sortMode) {
        val letterFiltered = if (selectedLetter == null) {
            categoryHymns
        } else {
            val target = selectedLetter!!.uppercase()
            categoryHymns.filter { it.title.trimStart().uppercase().startsWith(target) }
        }
        when (sortMode) {
            LujamSortMode.ALPHABETICAL -> letterFiltered.sortedWith(
                compareBy<HymnEntity> { it.title.lowercase() }.thenBy { it.number }
            )
            LujamSortMode.NUMBER -> letterFiltered.sortedWith(
                compareBy<HymnEntity> { it.number }.thenBy { it.title.lowercase() }
            )
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .testTag("index_lazy_list"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item(key = "index_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Lujam Index",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Browse 4 categories & A–Z songs",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    TextButton(
                        onClick = onAddHymn,
                        modifier = Modifier.testTag("index_add_hymn_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = stringResource(R.string.cd_add_hymn),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(stringResource(R.string.add_hymn))
                    }
                }
            }

            item(key = "index_categories_row") {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(HymnCategory.entries, key = { it.id }) { category ->
                        val selected = category.id == selectedCategoryId
                        val count = groupedCounts[category.id] ?: 0
                        FilterChip(
                            selected = selected,
                            onClick = {
                                selectedCategoryId = category.id
                                selectedLetter = null
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = categoryIcon(category),
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = "${category.rongmeiTitle} ($count)",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier.testTag("index_category_${category.id}")
                        )
                    }
                }
            }

            if (letterCounts.isNotEmpty()) {
                item(key = "index_az_row") {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("index_az_card")
                    ) {
                        item(key = "letter_all") {
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { selectedLetter = null }
                                    .testTag("index_letter_ALL"),
                                color = if (selectedLetter == null) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerLow
                                },
                                shape = RoundedCornerShape(10.dp),
                                border = if (selectedLetter == null) null else BorderStroke(
                                    1.dp,
                                    MaterialTheme.colorScheme.outlineVariant
                                )
                            ) {
                                Text(
                                    text = "All",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = if (selectedLetter == null) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                )
                            }
                        }

                        items(letterCounts.entries.toList(), key = { "letter_${it.key}" }) { (letter, count) ->
                            val isSelected = selectedLetter == letter
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        selectedLetter = if (isSelected) null else letter
                                    }
                                    .testTag("index_letter_$letter"),
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerLow
                                },
                                shape = RoundedCornerShape(10.dp),
                                border = if (isSelected) null else BorderStroke(
                                    1.dp,
                                    MaterialTheme.colorScheme.outlineVariant
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = letter,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.onPrimary
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        }
                                    )
                                    Text(
                                        text = "($count)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item(key = "index_list_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                        Text(
                            text = if (selectedLetter != null) {
                                "${selectedCategory.rongmeiTitle} • $selectedLetter"
                            } else {
                                selectedCategory.rongmeiTitle
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${displayedHymns.size} Lujam",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onToggleSortMode)
                            .testTag("sort_mode_toggle"),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SortByAlpha,
                                contentDescription = "Toggle sort order",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Sort: ${sortMode.label}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            items(displayedHymns, key = { it.id }) { hymn ->
                HymnRowCard(
                    hymn = hymn,
                    onClick = { onOpenHymn(hymn.id) },
                    onToggleFavorite = { onToggleFavorite(hymn) },
                    onToggleSetlist = { onToggleSetlist(hymn) }
                )
            }

            item(key = "index_bottom_spacer") {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

private fun categoryIcon(category: HymnCategory): ImageVector = when (category) {
    HymnCategory.KHRISTIAN_LUZAAM -> Icons.AutoMirrored.Filled.MenuBook
    HymnCategory.NTAMMEI_LU_LANGV -> Icons.Filled.Groups
    HymnCategory.LUGUANGC_LANGV -> Icons.Filled.AutoAwesome
    HymnCategory.JESU_PUANHMEI_LU -> Icons.Filled.Celebration
}
