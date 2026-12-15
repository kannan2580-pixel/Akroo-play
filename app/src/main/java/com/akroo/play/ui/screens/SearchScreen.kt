package com.akroo.play.ui.screens

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.akroo.play.AkrooPlayApplication
import com.akroo.play.data.model.VideoItem
import com.akroo.play.data.model.ViewMode
import com.akroo.play.media.MediaRepository
import com.akroo.play.media.VideoActionHelper
import com.akroo.play.ui.components.EmptyState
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
fun SearchScreen(
    allVideos: List<VideoItem>,
    mediaRepository: MediaRepository,
    onVideoClick: (VideoItem, List<VideoItem>) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val prefs = AkrooPlayApplication.instance.preferencesManager
    val scope = rememberCoroutineScope()

    val viewMode by prefs.viewModeFlow.collectAsState()
    val favorites by prefs.favoritesFlow.collectAsState()
    val liveVideos by mediaRepository.videosFlow.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }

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

    val effectiveVideos = if (liveVideos.isNotEmpty()) liveVideos else allVideos
    val filteredVideos = remember(searchQuery, effectiveVideos) {
        mediaRepository.searchVideos(effectiveVideos, searchQuery)
    }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    TextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(
                                text = "Search videos, titles, folders…",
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
                            .focusRequester(focusRequester)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPrimary
                        )
                    }
                },
                actions = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Rounded.Clear,
                                contentDescription = "Clear",
                                tint = MetallicSilver
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = NexusAmoledBlack
                )
            )
        },
        containerColor = NexusAmoledBlack,
        modifier = modifier
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (searchQuery.isBlank()) {
                EmptyState(
                    icon = Icons.Rounded.Search,
                    title = "Search Your Videos",
                    description = "Type keywords, titles, or folder names to find videos instantly across your entire library.",
                    modifier = Modifier.align(Alignment.Center)
                )
            } else if (filteredVideos.isEmpty()) {
                EmptyState(
                    icon = Icons.Rounded.Search,
                    title = "No Matches Found",
                    description = "No videos matched \"$searchQuery\". Try checking the spelling or searching by folder.",
                    primaryButtonText = "Clear Search",
                    onPrimaryClick = { searchQuery = "" },
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                if (viewMode == ViewMode.GRID) {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 160.dp),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Text(
                                text = "Found ${filteredVideos.size} ${if (filteredVideos.size == 1) "video" else "videos"}",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = TextSecondary,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp
                                ),
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                        }

                        items(filteredVideos, key = { it.id }) { video ->
                            VideoCard(
                                video = video,
                                onClick = { onVideoClick(video, filteredVideos) },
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
                        item {
                            Text(
                                text = "Found ${filteredVideos.size} ${if (filteredVideos.size == 1) "video" else "videos"}",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = TextSecondary,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp
                                ),
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                        }

                        items(filteredVideos, key = { it.id }) { video ->
                            VideoListItem(
                                video = video,
                                onClick = { onVideoClick(video, filteredVideos) },
                                onToggleFavorite = { prefs.toggleFavorite(video.id) },
                                onOptionsClick = { selectedVideoForOptions = video }
                            )
                        }
                    }
                }
            }
        }
    }

    // Video Options Bottom Sheet
    selectedVideoForOptions?.let { video ->
        VideoOptionsBottomSheet(
            video = video,
            onPlay = { onVideoClick(video, filteredVideos) },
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

    // Fallback Delete Confirmation Dialog (for Android 10 & below)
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
