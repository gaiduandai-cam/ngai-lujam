package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.HymnCategory

@Entity(tableName = "hymns")
data class HymnEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val number: Int,
    val title: String,
    val englishSubtitle: String,
    val categoryId: String,
    val categoriesCsv: String = categoryId,
    val versesText: String,
    val chorusText: String,
    val tuneOrKey: String = "Ngai Luzaam",
    val isFavorite: Boolean = false,
    val isInSetlist: Boolean = false,
    val setlistOrder: Int = 0,
    val lastOpenedAt: Long = 0L,
    val isUserCustom: Boolean = false
) {
    fun belongsToCategory(category: HymnCategory): Boolean {
        if (categoryId == category.id) return true
        return categoriesCsv.split(",").any { it.trim() == category.id }
    }

    fun parsedVerses(): List<String> =
        versesText
            .split("\n\n")
            .map { it.trim() }
            .filter { it.isNotEmpty() }

    fun formattedShareText(): String = buildString {
        append("Khristian Ngai Luzaam — Lu No. $number\n")
        append(title)
        if (englishSubtitle.isNotBlank()) {
            append(" ($englishSubtitle)")
        }
        append("\n\n")
        append(versesText.trim())
        if (chorusText.isNotBlank()) {
            append("\n\nChorus:\n")
            append(chorusText.trim())
        }
    }
}
