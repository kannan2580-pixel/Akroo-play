package com.akroo.play.data.model

enum class SortOption(val displayName: String) {
    DATE_DESC("Recently Added"),
    DATE_ASC("Oldest First"),
    NAME_ASC("Name: A to Z"),
    NAME_DESC("Name: Z to A"),
    DURATION_ASC("Duration: Shortest First"),
    DURATION_DESC("Duration: Longest First"),
    SIZE_ASC("File Size: Smallest First"),
    SIZE_DESC("File Size: Largest First")
}

enum class ViewMode {
    GRID,
    LIST
}
