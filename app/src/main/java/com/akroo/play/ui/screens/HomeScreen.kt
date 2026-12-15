package com.akroo.play.ui.screens

import android.app.Activity
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ClosedCaption
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.akroo.play.AkrooPlayApplication
import com.akroo.play.data.model.AkrooMoment
import com.akroo.play.data.model.FolderItem
import com.akroo.play.data.model.PlaybackHistoryItem
import com.akroo.play.data.model.VideoItem
import com.akroo.play.data.model.ViewMode
import com.akroo.play.media.MediaRepository
import com.akroo.play.media.VideoActionHelper
import com.akroo.play.navigation.LibraryCategory
import com.akroo.play.navigation.MainBottomNavTab
import com.akroo.play.permissions.PermissionHelper
import com.akroo.play.ui.components.ContinueWatchingCard
import com.akroo.play.ui.components.EmptyState
import com.akroo.play.ui.components.FolderCard
import com.akroo.play.ui.components.NexusBottomNavigationBar
import com.akroo.play.ui.components.NexusBrandHeader
import com.akroo.play.ui.components.NexusContinueWatchingCard
import com.akroo.play.ui.components.NexusFeaturedVideoCard
import com.akroo.play.ui.components.NexusLibraryCategoryTabs
import com.akroo.play.ui.components.NexusLibraryHeader
import com.akroo.play.ui.components.NexusLibraryOverview
import com.akroo.play.ui.components.NexusRecentlyAddedCard
import com.akroo.play.ui.components.NexusRecentlyPlayedItem
import com.akroo.play.ui.components.NexusSmartInsightsSection
import com.akroo.play.ui.components.RecentlyAddedCard
import com.akroo.play.ui.components.SortBottomSheet
import com.akroo.play.ui.components.VideoCard
import com.akroo.play.ui.components.VideoDetailsDialog
import com.akroo.play.ui.components.VideoListItem
import com.akroo.play.ui.components.VideoOptionsBottomSheet
import com.akroo.play.ui.theme.AmoledBlack
import com.akroo.play.ui.theme.BackgroundDark
import com.akroo.play.ui.theme.CardDark
import com.akroo.play.ui.theme.CardDarkBorder
import com.akroo.play.ui.theme.CardDarkElevated
import com.akroo.play.ui.theme.DarkCharcoal
import com.akroo.play.ui.theme.LavenderHighlight
import com.akroo.play.ui.theme.MetallicSilver
import com.akroo.play.ui.theme.NexusAmoledBlack
import com.akroo.play.ui.theme.NexusBorder
import com.akroo.play.ui.theme.NexusDeepSurface
import com.akroo.play.ui.theme.NexusElevatedSurface
import com.akroo.play.ui.theme.NexusMetallicSilver
import com.akroo.play.ui.theme.NexusPrimaryText
import com.akroo.play.ui.theme.NexusRoyalPurple
import com.akroo.play.ui.theme.NexusSecondaryText
import com.akroo.play.ui.theme.NexusSoftLavender
import com.akroo.play.ui.theme.RoyalPurple
import com.akroo.play.ui.theme.RoyalPurpleGlow
import com.akroo.play.ui.theme.SoftGrey
import com.akroo.play.ui.theme.StatusError
import com.akroo.play.ui.theme.SurfaceDark
import com.akroo.play.ui.theme.TextMuted
import com.akroo.play.ui.theme.TextPrimary
import com.akroo.play.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    mediaRepository: MediaRepository,
    onVideoClick: (VideoItem, List<VideoItem>) -> Unit,
    onMomentClick: (AkrooMoment) -> Unit = {},
    onExternalUriPicked: (Uri) -> Unit,
    onFolderClick: (FolderItem) -> Unit,
    onSearchClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val prefs = AkrooPlayApplication.instance.preferencesManager
    val scope = rememberCoroutineScope()

    var currentNavTab by remember { mutableStateOf(MainBottomNavTab.HOME) }
    var currentLibraryCategory by remember { mutableStateOf(LibraryCategory.ALL_VIDEOS) }

    // Intercept back button to return to Home tab if on Library, Moments, or Settings
    BackHandler(enabled = currentNavTab != MainBottomNavTab.HOME) {
        currentNavTab = MainBottomNavTab.HOME
    }

    var hasPermission by remember { mutableStateOf(PermissionHelper.hasVideoPermission(context)) }
    var isLoading by remember { mutableStateOf(true) }
    var videos by remember { mutableStateOf<List<VideoItem>>(emptyList()) }
    var folders by remember { mutableStateOf<List<FolderItem>>(emptyList()) }
    var showSortSheet by remember { mutableStateOf(false) }

    val favorites by prefs.favoritesFlow.collectAsState()
    val history by prefs.historyFlow.collectAsState()
    val currentSort by prefs.sortOptionFlow.collectAsState()
    val viewMode by prefs.viewModeFlow.collectAsState()
    val libraryVideos by mediaRepository.videosFlow.collectAsState()

    // SAF Document Picker for directly opening any video file from storage
    val documentPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let { onExternalUriPicked(it) }
    }

    // Runtime Permission Launcher (supports Android 14+ selected media and full media permissions)
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        val granted = PermissionHelper.hasVideoPermission(context)
        hasPermission = granted
        if (granted) {
            isLoading = true
        }
    }

    // Refresh media library
    val refreshLibrary: () -> Unit = {
        isLoading = true
        hasPermission = PermissionHelper.hasVideoPermission(context)
        if (hasPermission) {
            scope.launch {
                mediaRepository.fetchVideos(favorites)
                isLoading = false
            }
        } else {
            isLoading = false
        }
    }

    LaunchedEffect(hasPermission, favorites) {
        if (hasPermission) {
            isLoading = true
            mediaRepository.fetchVideos(favorites)
            isLoading = false
        } else {
            isLoading = false
        }
    }

    LaunchedEffect(libraryVideos, favorites, currentSort) {
        if (hasPermission) {
            val sorted = mediaRepository.sortVideos(libraryVideos, currentSort)
            videos = sorted
            folders = mediaRepository.groupVideosByFolder(sorted)
        }
    }

    Scaffold(
        topBar = {
            when (currentNavTab) {
                MainBottomNavTab.HOME -> {
                    // AKROO NEXUS Brand Header
                    NexusBrandHeader(
                        onSearchClick = onSearchClick,
                        onSettingsClick = { currentNavTab = MainBottomNavTab.SETTINGS }
                    )
                }

                MainBottomNavTab.LIBRARY -> {
                    // AKROO NEXUS Library Brand Header
                    NexusLibraryHeader(
                        totalVideosCount = videos.size,
                        viewMode = viewMode,
                        isCategoryWithViewToggle = (currentLibraryCategory == LibraryCategory.ALL_VIDEOS || currentLibraryCategory == LibraryCategory.FAVORITES),
                        onToggleViewMode = {
                            val next = if (viewMode == ViewMode.GRID) ViewMode.LIST else ViewMode.GRID
                            prefs.setViewMode(next)
                        },
                        onSortClick = { showSortSheet = true },
                        onSearchClick = onSearchClick
                    )
                }

                MainBottomNavTab.MOMENTS -> {
                    // MomentsScreen handles its own header
                }

                MainBottomNavTab.SETTINGS -> {
                    // SettingsScreen handles its own header
                }
            }
        },
        bottomBar = {
            // AKROO NEXUS Custom Bottom Navigation
            NexusBottomNavigationBar(
                currentTab = currentNavTab,
                onTabSelected = { currentNavTab = it }
            )
        },
        containerColor = AmoledBlack,
        modifier = modifier
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (!hasPermission) {
                // Permission Required State
                EmptyState(
                    icon = Icons.Rounded.Lock,
                    title = "Media Access Required",
                    description = "AKROO PLAY needs permission to read video files stored on your device.",
                    primaryButtonText = "Grant Permission",
                    onPrimaryClick = {
                        permissionLauncher.launch(PermissionHelper.getRequiredPermissions())
                    },
                    secondaryButtonText = "Browse Specific Video File",
                    onSecondaryClick = {
                        documentPickerLauncher.launch(arrayOf("video/*"))
                    },
                    modifier = Modifier.align(Alignment.Center)
                )
            } else if (isLoading) {
                // Loading State
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(
                        color = RoyalPurple,
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Loading media library…",
                        style = MaterialTheme.typography.bodyMedium.copy(color = SoftGrey)
                    )
                }
            } else {
                Crossfade(
                    targetState = currentNavTab,
                    label = "main_screen_crossfade"
                ) { tab ->
                    when (tab) {
                        MainBottomNavTab.HOME -> {
                            PremiumHomeTabContent(
                                videos = videos,
                                folders = folders,
                                history = history,
                                favorites = favorites,
                                onVideoClick = { video -> onVideoClick(video, videos) },
                                onFolderClick = onFolderClick,
                                onNavigateToLibraryCategory = { category ->
                                    currentLibraryCategory = category
                                    currentNavTab = MainBottomNavTab.LIBRARY
                                },
                                onNavigateToMoments = {
                                    currentNavTab = MainBottomNavTab.MOMENTS
                                },
                                onRemoveHistory = { videoId -> prefs.removeHistoryItem(videoId) },
                                onBrowseFile = { documentPickerLauncher.launch(arrayOf("video/*")) },
                                onRefresh = refreshLibrary
                            )
                        }

                        MainBottomNavTab.LIBRARY -> {
                            PremiumLibraryTabContent(
                                videos = videos,
                                folders = folders,
                                history = history,
                                favorites = favorites,
                                currentCategory = currentLibraryCategory,
                                onCategorySelect = { currentLibraryCategory = it },
                                viewMode = viewMode,
                                onVideoClick = { video, playlist -> onVideoClick(video, playlist) },
                                onFolderClick = onFolderClick,
                                onToggleFavorite = { video -> prefs.toggleFavorite(video.id) },
                                onRemoveHistory = { videoId -> prefs.removeHistoryItem(videoId) },
                                onClearHistory = { prefs.clearHistory() },
                                onBrowseFile = { documentPickerLauncher.launch(arrayOf("video/*")) },
                                onRefresh = refreshLibrary
                            )
                        }

                        MainBottomNavTab.MOMENTS -> {
                            MomentsScreen(
                                videos = videos,
                                onMomentClick = onMomentClick
                            )
                        }

                        MainBottomNavTab.SETTINGS -> {
                            SettingsScreen(
                                onBackClick = {
                                    currentNavTab = MainBottomNavTab.HOME
                                },
                                mediaRepository = mediaRepository
                            )
                        }
                    }
                }
            }
        }
    }

    if (showSortSheet) {
        SortBottomSheet(
            currentSort = currentSort,
            onSortSelected = { newSort ->
                prefs.setSortOption(newSort)
            },
            onDismiss = { showSortSheet = false }
        )
    }
}

/**
 * AKROO NEXUS: Redesigned Home Screen Content
 */
@Composable
fun PremiumHomeTabContent(
    videos: List<VideoItem>,
    folders: List<FolderItem>,
    history: List<PlaybackHistoryItem>,
    favorites: Set<Long>,
    onVideoClick: (VideoItem) -> Unit,
    onFolderClick: (FolderItem) -> Unit,
    onNavigateToLibraryCategory: (LibraryCategory) -> Unit,
    onNavigateToMoments: () -> Unit,
    onRemoveHistory: (Long) -> Unit,
    onBrowseFile: () -> Unit,
    onRefresh: () -> Unit
) {
    if (videos.isEmpty()) {
        EmptyState(
            icon = Icons.Rounded.Movie,
            title = "No Videos Found",
            description = "No video files discovered in your device storage.",
            primaryButtonText = "Browse Video File",
            onPrimaryClick = onBrowseFile,
            secondaryButtonText = "Refresh Library",
            onSecondaryClick = onRefresh
        )
        return
    }

    val smartRepo = remember { AkrooPlayApplication.instance.smartPlayRepository }
    val momentsRepo = remember { AkrooPlayApplication.instance.momentsRepository }
    val isSmartPlayEnabled = smartRepo.isSmartPlayEnabled
    val allMoments by momentsRepo.momentsFlow.collectAsState()
    val favoriteMoments = remember(allMoments) { allMoments.filter { it.isFavorite } }
    val frequentlyUsedSpeed = remember(smartRepo) { smartRepo.getFrequentlyUsedSpeed() }
    val audioDnaCount = remember(smartRepo) { smartRepo.getAudioDnaCount() }
    val recentSubtitlePref = remember(smartRepo) { smartRepo.getRecentlyUsedSubtitlePreference() }

    val hasSmartInsights = isSmartPlayEnabled && (
        frequentlyUsedSpeed != null ||
        audioDnaCount > 0 ||
        recentSubtitlePref != null ||
        favoriteMoments.isNotEmpty()
    )

    // Recently Added videos (sorted by dateAddedMs descending)
    val recentlyAddedVideos = remember(videos) {
        videos.sortedByDescending { it.dateAddedMs }.take(10)
    }

    val favoriteVideosCount = remember(videos, favorites) {
        videos.count { it.isFavorite }
    }

    // Determine Featured Video: most recent from history if present in library, or first recent video
    val featuredVideo = remember(videos, history) {
        val fromHistory = history.firstOrNull()?.let { hist ->
            videos.firstOrNull { it.id == hist.videoId || it.uri.toString() == hist.uriString }
        }
        fromHistory ?: recentlyAddedVideos.firstOrNull() ?: videos.firstOrNull()
    }
    val featuredHistoryItem = remember(featuredVideo, history) {
        featuredVideo?.let { v -> history.firstOrNull { it.videoId == v.id || it.uriString == v.uri.toString() } }
    }

    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = androidx.compose.animation.core.tween(320))
    ) {
    LazyColumn(
        contentPadding = PaddingValues(top = 10.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // 1. CINEMATIC FEATURED SECTION
        if (featuredVideo != null) {
            item {
                Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                    NexusFeaturedVideoCard(
                        video = featuredVideo,
                        historyItem = featuredHistoryItem,
                        onClick = { onVideoClick(featuredVideo) }
                    )
                }
            }
        }

        // 2. CONTINUE WATCHING CAROUSEL
        if (history.isNotEmpty()) {
            item {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Continue Watching",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    color = NexusPrimaryText,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                )
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(NexusElevatedSurface)
                                    .border(0.6.dp, NexusBorder, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "${history.size}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = NexusSoftLavender,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(history, key = { it.videoId }) { historyItem ->
                            val matchedVideo = videos.firstOrNull { it.id == historyItem.videoId || it.uri.toString() == historyItem.uriString }
                            NexusContinueWatchingCard(
                                item = historyItem,
                                onClick = {
                                    if (matchedVideo != null) {
                                        onVideoClick(matchedVideo)
                                    } else {
                                        val fallback = VideoItem(
                                            id = historyItem.videoId,
                                            uri = historyItem.uri,
                                            title = historyItem.title,
                                            displayName = historyItem.title,
                                            durationMs = historyItem.durationMs,
                                            sizeBytes = 0L,
                                            path = historyItem.uriString,
                                            dateAddedMs = historyItem.timestamp,
                                            dateModifiedMs = historyItem.timestamp,
                                            folderName = historyItem.folderName,
                                            bucketId = "history",
                                            width = 0,
                                            height = 0,
                                            resolution = ""
                                        )
                                        onVideoClick(fallback)
                                    }
                                },
                                onRemove = { onRemoveHistory(historyItem.videoId) }
                            )
                        }
                    }
                }
            }
        }

        // 3. RECENTLY ADDED GALLERY
        if (recentlyAddedVideos.isNotEmpty()) {
            item {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Recently Added",
                            style = MaterialTheme.typography.titleLarge.copy(
                                color = NexusPrimaryText,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                        )

                        TextButton(
                            onClick = { onNavigateToLibraryCategory(LibraryCategory.ALL_VIDEOS) },
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                        ) {
                            Text(
                                text = "See All",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = NexusRoyalPurple,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = NexusRoyalPurple,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        items(recentlyAddedVideos, key = { it.id }) { video ->
                            NexusRecentlyAddedCard(
                                video = video,
                                onClick = { onVideoClick(video) }
                            )
                        }
                    }
                }
            }
        }

        // 4. SMART VIEWING INSIGHTS
        if (hasSmartInsights) {
            item {
                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    NexusSmartInsightsSection(
                        frequentlyUsedSpeed = frequentlyUsedSpeed,
                        audioDnaCount = audioDnaCount,
                        recentSubtitlePref = recentSubtitlePref,
                        favoriteMomentsCount = favoriteMoments.size,
                        onFavoriteMomentsClick = onNavigateToMoments
                    )
                }
            }
        }

        // 5. LIBRARY OVERVIEW (3-way hub: All Videos, Folders, Favorites)
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                NexusLibraryOverview(
                    videoCount = videos.size,
                    folderCount = folders.size,
                    favoriteCount = favoriteVideosCount,
                    onAllVideosClick = { onNavigateToLibraryCategory(LibraryCategory.ALL_VIDEOS) },
                    onFoldersClick = { onNavigateToLibraryCategory(LibraryCategory.FOLDERS) },
                    onFavoritesClick = { onNavigateToLibraryCategory(LibraryCategory.FAVORITES) }
                )
            }
        }

        // 6. TOP VIDEO FOLDERS PREVIEW
        if (folders.isNotEmpty()) {
            item {
                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Top Folders",
                            style = MaterialTheme.typography.titleLarge.copy(
                                color = NexusPrimaryText,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                        )

                        TextButton(
                            onClick = { onNavigateToLibraryCategory(LibraryCategory.FOLDERS) },
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                        ) {
                            Text(
                                text = "View All",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = NexusRoyalPurple,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = NexusRoyalPurple,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        folders.take(3).forEach { folder ->
                            FolderCard(
                                folder = folder,
                                onClick = { onFolderClick(folder) }
                            )
                        }
                    }
                }
            }
        }
    }
    }
}

/**
 * Full Video Library Tab Content with Category Filters
 */
@Composable
fun PremiumLibraryTabContent(
    videos: List<VideoItem>,
    folders: List<FolderItem>,
    history: List<PlaybackHistoryItem>,
    favorites: Set<Long>,
    currentCategory: LibraryCategory,
    onCategorySelect: (LibraryCategory) -> Unit,
    viewMode: ViewMode,
    onVideoClick: (VideoItem, List<VideoItem>) -> Unit,
    onFolderClick: (FolderItem) -> Unit,
    onToggleFavorite: (VideoItem) -> Unit,
    onRemoveHistory: (Long) -> Unit,
    onClearHistory: () -> Unit,
    onBrowseFile: () -> Unit,
    onRefresh: () -> Unit
) {
    val context = LocalContext.current
    val favoriteVideos = remember(videos, favorites) { videos.filter { it.isFavorite } }

    var selectedVideoForOptions by remember { mutableStateOf<VideoItem?>(null) }
    var selectedVideoForDetails by remember { mutableStateOf<VideoItem?>(null) }
    var videoToDeleteFallback by remember { mutableStateOf<VideoItem?>(null) }
    var selectedQualityFilter by remember { mutableStateOf("ALL") }

    val filteredAllVideos = remember(videos, selectedQualityFilter) {
        when (selectedQualityFilter) {
            "HD_4K" -> videos.filter { it.height >= 720 || it.width >= 1280 }
            "SHORT" -> videos.filter { it.durationMs in 1L..300_000L }
            "LONG" -> videos.filter { it.durationMs > 300_000L }
            else -> videos
        }
    }

    val deleteLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            onRefresh()
        }
    }

    val categoryCounts = remember(videos.size, folders.size, favoriteVideos.size, history.size) {
        mapOf(
            LibraryCategory.ALL_VIDEOS to videos.size,
            LibraryCategory.FOLDERS to folders.size,
            LibraryCategory.FAVORITES to favoriteVideos.size,
            LibraryCategory.RECENTLY_PLAYED to history.size
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // AKROO NEXUS Category Filter Tabs
        NexusLibraryCategoryTabs(
            categories = LibraryCategory.values(),
            currentCategory = currentCategory,
            counts = categoryCounts,
            onCategorySelect = onCategorySelect
        )

        HorizontalDivider(color = NexusBorder, thickness = 0.5.dp)

        Box(modifier = Modifier.fillMaxSize()) {
            when (currentCategory) {
                LibraryCategory.ALL_VIDEOS -> {
                    if (videos.isEmpty()) {
                        EmptyState(
                            icon = Icons.Rounded.Movie,
                            title = "No Videos Found",
                            description = "No video files discovered in your device storage.",
                            primaryButtonText = "Browse Video File",
                            onPrimaryClick = onBrowseFile,
                            secondaryButtonText = "Refresh Library",
                            onSecondaryClick = onRefresh
                        )
                    } else {
                        Column(modifier = Modifier.fillMaxSize()) {
                            // Lightweight Real-Metadata Filter Bar
                            val filterOptions = remember {
                                listOf(
                                    "ALL" to "All",
                                    "HD_4K" to "HD / 4K",
                                    "SHORT" to "Short (<5m)",
                                    "LONG" to "Long (5m+)"
                                )
                            }
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(filterOptions, key = { it.first }) { (key, label) ->
                                    val isSelected = selectedQualityFilter == key
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (isSelected) NexusElevatedSurface else Color.Transparent)
                                            .border(
                                                width = 0.8.dp,
                                                color = if (isSelected) NexusRoyalPurple else NexusBorder,
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                            .clickable { selectedQualityFilter = key }
                                            .padding(horizontal = 10.dp, vertical = 5.dp)
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = if (isSelected) NexusSoftLavender else NexusSecondaryText,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                fontSize = 11.5.sp
                                            )
                                        )
                                    }
                                }
                            }

                            if (filteredAllVideos.isEmpty()) {
                                EmptyState(
                                    icon = Icons.Rounded.Movie,
                                    title = "No Matching Videos",
                                    description = "No videos match the selected filter criteria.",
                                    primaryButtonText = "Show All Videos",
                                    onPrimaryClick = { selectedQualityFilter = "ALL" }
                                )
                            } else if (viewMode == ViewMode.GRID) {
                                LazyVerticalGrid(
                                    columns = GridCells.Adaptive(minSize = 160.dp),
                                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    items(filteredAllVideos, key = { it.id }) { video ->
                                        VideoCard(
                                            video = video,
                                            onClick = { onVideoClick(video, filteredAllVideos) },
                                            onToggleFavorite = { onToggleFavorite(video) },
                                            onOptionsClick = { selectedVideoForOptions = video }
                                        )
                                    }
                                }
                            } else {
                                LazyColumn(
                                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    items(filteredAllVideos, key = { it.id }) { video ->
                                        VideoListItem(
                                            video = video,
                                            onClick = { onVideoClick(video, filteredAllVideos) },
                                            onToggleFavorite = { onToggleFavorite(video) },
                                            onOptionsClick = { selectedVideoForOptions = video }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                LibraryCategory.FOLDERS -> {
                    FoldersTabContent(
                        folders = folders,
                        onFolderClick = onFolderClick,
                        onBrowseFile = onBrowseFile,
                        onRefresh = onRefresh
                    )
                }

                LibraryCategory.FAVORITES -> {
                    FavoritesTabContent(
                        videos = favoriteVideos,
                        viewMode = viewMode,
                        onVideoClick = { video -> onVideoClick(video, favoriteVideos) },
                        onToggleFavorite = onToggleFavorite,
                        onOptionsClick = { selectedVideoForOptions = it }
                    )
                }

                LibraryCategory.RECENTLY_PLAYED -> {
                    HistoryTabContent(
                        history = history,
                        videos = videos,
                        onHistoryItemClick = { historyItem ->
                            val matched = videos.firstOrNull { it.id == historyItem.videoId || it.uri.toString() == historyItem.uriString }
                            if (matched != null) {
                                onVideoClick(matched, videos)
                            } else {
                                val fallback = VideoItem(
                                    id = historyItem.videoId,
                                    uri = historyItem.uri,
                                    title = historyItem.title,
                                    displayName = historyItem.title,
                                    durationMs = historyItem.durationMs,
                                    sizeBytes = 0L,
                                    path = historyItem.uriString,
                                    dateAddedMs = historyItem.timestamp,
                                    dateModifiedMs = historyItem.timestamp,
                                    folderName = historyItem.folderName,
                                    bucketId = "history",
                                    width = 0,
                                    height = 0,
                                    resolution = ""
                                )
                                onVideoClick(fallback, listOf(fallback))
                            }
                        },
                        onRemoveHistory = onRemoveHistory,
                        onClearHistory = onClearHistory,
                        onOptionsClick = { selectedVideoForOptions = it }
                    )
                }
            }
        }
    }

    // Video Options Bottom Sheet
    selectedVideoForOptions?.let { video ->
        VideoOptionsBottomSheet(
            video = video,
            onPlay = { onVideoClick(video, videos) },
            onToggleFavorite = { onToggleFavorite(video) },
            onViewDetails = { selectedVideoForDetails = video },
            onShare = { VideoActionHelper.shareVideo(context, video) },
            onDelete = {
                VideoActionHelper.requestDeleteVideo(
                    context = context,
                    video = video,
                    systemDeleteLauncher = deleteLauncher,
                    onFallbackConfirmRequired = { targetVideo ->
                        videoToDeleteFallback = targetVideo
                    }
                )
            },
            onDismiss = { selectedVideoForOptions = null }
        )
    }

    // Video Details Dialog
    selectedVideoForDetails?.let { video ->
        VideoDetailsDialog(
            video = video,
            onDismiss = { selectedVideoForDetails = null }
        )
    }

    // Fallback Delete Confirmation Dialog
    videoToDeleteFallback?.let { video ->
        AlertDialog(
            onDismissRequest = { videoToDeleteFallback = null },
            containerColor = NexusDeepSurface,
            shape = RoundedCornerShape(20.dp),
            title = {
                Text(
                    text = "Delete Video",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = NexusPrimaryText,
                        fontWeight = FontWeight.Bold
                    )
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to permanently delete \"${video.title}\" from your device storage?",
                    style = MaterialTheme.typography.bodyMedium.copy(color = NexusSecondaryText)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val deleted = VideoActionHelper.executeDirectDelete(context, video)
                        videoToDeleteFallback = null
                        if (deleted) {
                            onRefresh()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusError),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Delete", color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { videoToDeleteFallback = null }) {
                    Text("Cancel", color = NexusSecondaryText)
                }
            }
        )
    }
}



@Composable
fun FoldersTabContent(
    folders: List<FolderItem>,
    onFolderClick: (FolderItem) -> Unit,
    onBrowseFile: () -> Unit,
    onRefresh: () -> Unit
) {
    if (folders.isEmpty()) {
        EmptyState(
            icon = Icons.Rounded.Folder,
            title = "No Folders Found",
            description = "No folders containing videos were detected on this device.",
            primaryButtonText = "Browse Video File",
            onPrimaryClick = onBrowseFile,
            secondaryButtonText = "Refresh",
            onSecondaryClick = onRefresh
        )
        return
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(folders, key = { it.bucketId }) { folder ->
            FolderCard(
                folder = folder,
                onClick = { onFolderClick(folder) }
            )
        }
    }
}

@Composable
fun FavoritesTabContent(
    videos: List<VideoItem>,
    viewMode: ViewMode,
    onVideoClick: (VideoItem) -> Unit,
    onToggleFavorite: (VideoItem) -> Unit,
    onOptionsClick: ((VideoItem) -> Unit)? = null
) {
    if (videos.isEmpty()) {
        EmptyState(
            icon = Icons.Rounded.Favorite,
            title = "No Favorites Yet",
            description = "Tap the heart icon on any video to bookmark it here for quick access."
        )
        return
    }

    if (viewMode == ViewMode.GRID) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 160.dp),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(videos, key = { it.id }) { video ->
                VideoCard(
                    video = video,
                    onClick = { onVideoClick(video) },
                    onToggleFavorite = { onToggleFavorite(video) },
                    onOptionsClick = if (onOptionsClick != null) { { onOptionsClick(video) } } else null
                )
            }
        }
    } else {
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(videos, key = { it.id }) { video ->
                VideoListItem(
                    video = video,
                    onClick = { onVideoClick(video) },
                    onToggleFavorite = { onToggleFavorite(video) },
                    onOptionsClick = if (onOptionsClick != null) { { onOptionsClick(video) } } else null
                )
            }
        }
    }
}

@Composable
fun HistoryTabContent(
    history: List<PlaybackHistoryItem>,
    videos: List<VideoItem>,
    onHistoryItemClick: (PlaybackHistoryItem) -> Unit,
    onRemoveHistory: (Long) -> Unit,
    onClearHistory: () -> Unit,
    onOptionsClick: ((VideoItem) -> Unit)? = null
) {
    if (history.isEmpty()) {
        EmptyState(
            icon = Icons.Rounded.History,
            title = "No Playback History",
            description = "Videos you watch will appear here so you can easily resume them."
        )
        return
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Recently Watched (${history.size})",
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = NexusPrimaryText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                )

                Button(
                    onClick = onClearHistory,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NexusElevatedSurface
                    ),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Clear All",
                        style = MaterialTheme.typography.labelMedium.copy(color = NexusSecondaryText)
                    )
                }
            }
        }

        items(history, key = { it.videoId }) { item ->
            val matchedVideo = videos.firstOrNull { it.id == item.videoId }
            val displayVideo = matchedVideo ?: VideoItem(
                id = item.videoId,
                uri = item.uri,
                title = item.title,
                displayName = item.title,
                durationMs = item.durationMs,
                sizeBytes = 0L,
                path = item.uriString,
                dateAddedMs = item.timestamp,
                dateModifiedMs = item.timestamp,
                folderName = item.folderName,
                bucketId = "history",
                width = 0,
                height = 0,
                resolution = ""
            )

            NexusRecentlyPlayedItem(
                historyItem = item,
                displayVideo = displayVideo,
                onClick = { onHistoryItemClick(item) },
                onToggleFavorite = {
                    AkrooPlayApplication.instance.preferencesManager.toggleFavorite(item.videoId)
                },
                onOptionsClick = if (onOptionsClick != null) { { onOptionsClick(displayVideo) } } else null
            )
        }
    }
}


