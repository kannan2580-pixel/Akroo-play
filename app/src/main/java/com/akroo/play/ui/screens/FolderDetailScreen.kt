package com.akroo.play.ui.screens

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.akroo.play.AkrooPlayApplication
import com.akroo.play.data.model.VideoItem
import com.akroo.play.data.model.ViewMode
import com.akroo.play.media.MediaRepository
import com.akroo.play.media.VideoActionHelper
import com.akroo.play.ui.components.EmptyState
import com.akroo.play.ui.components.SortBottomSheet
import com.akroo.play.ui.components.VideoCard
import com.akroo.play.ui.components.VideoDetailsDialog
import com.akroo.play.ui.components.VideoListItem
import com.akroo.play.ui.components.VideoOptionsBottomSheet
import com.akroo.play.ui.theme.AmoledBlack
import com.akroo.play.ui.theme.CardDark
import com.akroo.play.ui.theme.MetallicSilver
import com.akroo.play.ui.theme.NexusAmoledBlack
import com.akroo.play.ui.theme.NexusBorder
import com.akroo.play.ui.theme.NexusElevatedSurface
import com.akroo.play.ui.theme.NexusPrimaryText
import com.akroo.play.ui.theme.NexusRoyalPurple
import com.akroo.play.ui.theme.NexusSecondaryText
import com.akroo.play.ui.theme.NexusSoftLavender
import com.akroo.play.ui.theme.RoyalPurple
import com.akroo.play.ui.theme.StatusError
import com.akroo.play.ui.theme.TextMuted
import com.akroo.play.ui.theme.TextPrimary
import com.akroo.play.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FolderDetailScreen(
    bucketId: String,
    folderName: String,
    allVideos: List<VideoItem>,
    mediaRepository: MediaRepository,
    onVideoClick: (VideoItem, List<VideoItem>) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val prefs = AkrooPlayApplication.instance.preferencesManager
    val scope = rememberCoroutineScope()

    val currentSort by prefs.sortOptionFlow.collectAsState()
    val viewMode by prefs.viewModeFlow.collectAsState()
    val favorites by prefs.favoritesFlow.collectAsState()
    val liveVideos by mediaRepository.videosFlow.collectAsState()

    var showSortSheet by remember { mutableStateOf(false) }
    var isSearchActive by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    val searchFocusRequester = remember { FocusRequester() }

    // Video Options & Details Dialog State
    var selectedVideoForOptions by remember { mutableStateOf<VideoItem?>(null) }
    var selectedVideoForDetails by remember { mutableStateOf<VideoItem?>(null) }
    var videoToDeleteFallback by remember { mutableStateOf<VideoItem?>(null) }

    // System delete launcher for Android 11+
    val deleteLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            scope.launch {
                mediaRepository.fetchVideos(favorites)
            }
        }
    }

    // Real-time calculation of videos in this folder (strictly by bucketId to match FolderCard counts)
    val effectiveAllVideos = if (liveVideos.isNotEmpty()) liveVideos else allVideos
    val folderVideos = remember(effectiveAllVideos, bucketId, folderName, currentSort, searchQuery) {
        val baseList = if (bucketId.isNotBlank()) {
            effectiveAllVideos.filter { it.bucketId == bucketId }
        } else if (folderName.isNotBlank()) {
            effectiveAllVideos.filter { it.folderName.equals(folderName, ignoreCase = true) }
        } else {
            emptyList()
        }

        val filtered = if (searchQuery.isNotBlank()) {
            mediaRepository.searchVideos(baseList, searchQuery)
        } else {
            baseList
        }

        mediaRepository.sortVideos(filtered, currentSort)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    if (isSearchActive) {
                        TextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = {
                                Text(
                                    text = "Search in $folderName…",
                                    style = MaterialTheme.typography.bodyLarge.copy(color = TextMuted)
                                )
                            },
                            singleLine = true,
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                disabledContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                cursorColor = RoyalPurple
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(searchFocusRequester)
                        )
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = folderName,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    color = NexusPrimaryText,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Box(
                                modifier = Modifier
                                    .padding(start = 8.dp)
                                    .background(NexusElevatedSurface, RoundedCornerShape(8.dp))
                                    .border(0.8.dp, NexusBorder, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "${folderVideos.size}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = NexusSoftLavender,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                )
                            }
                        }
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (isSearchActive) {
                                isSearchActive = false
                                searchQuery = ""
                            } else {
                                onBackClick()
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPrimary
                        )
                    }
                },
                actions = {
                    if (isSearchActive) {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Rounded.Clear,
                                    contentDescription = "Clear",
                                    tint = MetallicSilver
                                )
                            }
                        }
                    } else {
                        // Search Button
                        IconButton(
                            onClick = {
                                isSearchActive = true
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "Search in folder",
                                tint = MetallicSilver
                            )
                        }

                        // Toggle View Button
                        IconButton(
                            onClick = {
                                val next = if (viewMode == ViewMode.GRID) ViewMode.LIST else ViewMode.GRID
                                prefs.setViewMode(next)
                            }
                        ) {
                            Icon(
                                imageVector = if (viewMode == ViewMode.GRID) Icons.AutoMirrored.Filled.List else Icons.Rounded.GridView,
                                contentDescription = "Toggle View",
                                tint = MetallicSilver
                            )
                        }

                        // Sort Button
                        IconButton(onClick = { showSortSheet = true }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Sort,
                                contentDescription = "Sort",
                                tint = MetallicSilver
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = AmoledBlack
                )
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
            if (folderVideos.isEmpty()) {
                if (searchQuery.isNotBlank()) {
                    EmptyState(
                        icon = Icons.Rounded.Search,
                        title = "No Matches Found",
                        description = "No videos matching \"$searchQuery\" inside $folderName.",
                        primaryButtonText = "Clear Search",
                        onPrimaryClick = { searchQuery = "" },
                        modifier = Modifier.align(Alignment.Center)
                    )
                } else {
                    EmptyState(
                        icon = Icons.Rounded.Folder,
                        title = "Empty Folder",
                        description = "No playable video files found in $folderName.",
                        primaryButtonText = "Go Back",
                        onPrimaryClick = onBackClick,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            } else if (viewMode == ViewMode.GRID) {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 160.dp),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(folderVideos, key = { it.id }) { video ->
                        VideoCard(
                            video = video,
                            onClick = { onVideoClick(video, folderVideos) },
                            onToggleFavorite = { prefs.toggleFavorite(video.id) },
                            onOptionsClick = { selectedVideoForOptions = video }
                        )
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(folderVideos, key = { it.id }) { video ->
                        VideoListItem(
                            video = video,
                            onClick = { onVideoClick(video, folderVideos) },
                            onToggleFavorite = { prefs.toggleFavorite(video.id) },
                            onOptionsClick = { selectedVideoForOptions = video }
                        )
                    }
                }
            }
        }
    }

    // Sort Bottom Sheet
    if (showSortSheet) {
        SortBottomSheet(
            currentSort = currentSort,
            onSortSelected = { newSort ->
                prefs.setSortOption(newSort)
            },
            onDismiss = { showSortSheet = false }
        )
    }

    // Video Options Bottom Sheet
    selectedVideoForOptions?.let { video ->
        VideoOptionsBottomSheet(
            video = video,
            onPlay = { onVideoClick(video, folderVideos) },
            onToggleFavorite = { prefs.toggleFavorite(video.id) },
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

    // Fallback Delete Confirmation Dialog (for Android 10 & below or non-scoped storage)
    videoToDeleteFallback?.let { video ->
        AlertDialog(
            onDismissRequest = { videoToDeleteFallback = null },
            containerColor = com.akroo.play.ui.theme.NexusDeepSurface,
            shape = RoundedCornerShape(20.dp),
            title = {
                Text(
                    text = "Delete Video",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = com.akroo.play.ui.theme.NexusPrimaryText,
                        fontWeight = FontWeight.Bold
                    )
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to permanently delete \"${video.title}\" from your device storage?",
                    style = MaterialTheme.typography.bodyMedium.copy(color = com.akroo.play.ui.theme.NexusSecondaryText)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val deleted = VideoActionHelper.executeDirectDelete(context, video)
                        videoToDeleteFallback = null
                        if (deleted) {
                            scope.launch {
                                mediaRepository.fetchVideos(favorites)
                            }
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
                    Text("Cancel", color = com.akroo.play.ui.theme.NexusSecondaryText)
                }
            }
        )
    }
}
