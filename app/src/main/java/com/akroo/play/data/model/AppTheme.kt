package com.akroo.play.data.model

enum class AppTheme(
    val id: String,
    val title: String,
    val description: String,
    val primaryColorHex: Long,
    val backgroundColorHex: Long,
    val cardColorHex: Long
) {
    AMOLED_BLACK(
        id = "amoled_black",
        title = "AMOLED Black",
        description = "Deepest black (#080808) with Royal Purple accents",
        primaryColorHex = 0xFF8B5CF6,
        backgroundColorHex = 0xFF080808,
        cardColorHex = 0xFF151515
    ),
    DARK_PURPLE(
        id = "dark_purple",
        title = "Dark Purple",
        description = "Midnight purple (#0D0714) with Electric Violet accents",
        primaryColorHex = 0xFFA855F7,
        backgroundColorHex = 0xFF0D0714,
        cardColorHex = 0xFF1A1126
    ),
    BLACK_AND_SILVER(
        id = "black_silver",
        title = "Black & Silver",
        description = "Minimalist cinematic black with Metallic Silver accents",
        primaryColorHex = 0xFFC0C0C0,
        backgroundColorHex = 0xFF080808,
        cardColorHex = 0xFF151515
    )
}
