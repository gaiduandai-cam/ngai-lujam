package com.example.data.model

enum class HymnCategory(
    val id: String,
    val rongmeiTitle: String,
    val englishTitle: String,
    val description: String
) {
    KHRISTIAN_LUZAAM(
        id = "KHRISTIAN_LUZAAM",
        rongmeiTitle = "1. Khristian Luzaam",
        englishTitle = "Khristian Ngai Lujam (A–Z)",
        description = "Complete Rongmei Christian Lujam book sorted alphabetically A–Z"
    ),
    NTAMMEI_LU_LANGV(
        id = "NTAMMEI_LU_LANGV",
        rongmeiTitle = "2. Ntammei Lu Langv",
        englishTitle = "Farewell & Parting Lujam",
        description = "Songs of Christian fellowship, parting, and journeying in grace"
    ),
    LUGUANGC_LANGV(
        id = "LUGUANGC_LANGV",
        rongmeiTitle = "3. Luguangc Langv",
        englishTitle = "Praise & Worship Choruses",
        description = "Congregational praise, worship, and spiritual celebration Lujam"
    ),
    JESU_PUANHMEI_LU(
        id = "JESU_PUANHMEI_LU",
        rongmeiTitle = "4. Jesu Puanhmei Lu",
        englishTitle = "Nativity & Christmas Lujam",
        description = "Lujam celebrating the birth of Lord Jesus Christ"
    );

    companion object {
        fun fromId(id: String): HymnCategory =
            entries.firstOrNull { it.id == id } ?: KHRISTIAN_LUZAAM
    }
}

enum class LujamSortMode(val label: String) {
    ALPHABETICAL("A–Z"),
    NUMBER("Lu #")
}

enum class ReaderPaperMode(val label: String) {
    IVORY("Ivory"),
    SEPIA("Parchment"),
    NIGHT("Night")
}

data class ReaderSettings(
    val fontSizeSp: Float = 18f,
    val paperMode: ReaderPaperMode = ReaderPaperMode.IVORY,
    val keepScreenOn: Boolean = true
)
