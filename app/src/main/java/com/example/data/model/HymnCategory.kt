package com.example.data.model

enum class HymnCategory(
    val id: String,
    val rongmeiTitle: String,
    val englishTitle: String,
    val description: String
) {
    HYMDAIH(
        id = "HYMDAIH",
        rongmeiTitle = "Hymdaih Lu",
        englishTitle = "Praise & Worship",
        description = "Adoration of Pou Raguang and corporate congregation praise"
    ),
    KALVARI(
        id = "KALVARI",
        rongmeiTitle = "Kalvari & Kanloumei",
        englishTitle = "Cross & Salvation",
        description = "Lujam of Calvary, redeeming grace, and Jisu's sacrifice"
    ),
    BUANTHANH(
        id = "BUANTHANH",
        rongmeiTitle = "Buanthanh Lu",
        englishTitle = "Communion & Devotion",
        description = "Quiet reflection, Holy Communion, and prayerful surrender"
    ),
    CHARUNG(
        id = "CHARUNG",
        rongmeiTitle = "Charung Lu",
        englishTitle = "Fellowship & Unity",
        description = "Christian brotherhood, choir harmony, and church gatherings"
    ),
    KAPAHPUI(
        id = "KAPAHPUI",
        rongmeiTitle = "Kapahpui Lu",
        englishTitle = "Comfort & Assurance",
        description = "Strength in trials, peace, and trust in God's faithfulness"
    ),
    KRISMAS(
        id = "KRISMAS",
        rongmeiTitle = "Krismas & Kumthan",
        englishTitle = "Christmas & New Year",
        description = "Advent joy, Nativity carols, and seasonal thanksgiving"
    ),
    NJIANPUI(
        id = "NJIANPUI",
        rongmeiTitle = "Njianpui Ram",
        englishTitle = "Heavenly Home",
        description = "Eternal hope, Zion, and the promise of the heavenly kingdom"
    );

    companion object {
        fun fromId(id: String): HymnCategory =
            entries.firstOrNull { it.id == id } ?: HYMDAIH
    }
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
