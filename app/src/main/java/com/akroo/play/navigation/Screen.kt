package com.akroo.play.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Search : Screen("search")
    object Settings : Screen("settings")
    object Player : Screen("player")
    object FolderDetail : Screen("folder/{bucketId}/{folderName}") {
        fun createRoute(bucketId: String, folderName: String): String {
            return "folder/$bucketId/${java.net.URLEncoder.encode(folderName, "UTF-8")}"
        }
    }
}

enum class MainBottomNavTab(val title: String) {
    HOME("Home"),
    LIBRARY("Library"),
    MOMENTS("Moments"),
    SETTINGS("Settings")
}

enum class LibraryCategory(val title: String) {
    ALL_VIDEOS("All Videos"),
    FOLDERS("Folders"),
    FAVORITES("Favorites"),
    RECENTLY_PLAYED("Recently Played")
}

enum class HomeTab(val title: String) {
    VIDEOS("Videos"),
    FOLDERS("Folders"),
    MOMENTS("Moments"),
    FAVORITES("Favorites"),
    HISTORY("History")
}
