package com.akroo.play.ui.screens.settings

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.akroo.play.AkrooPlayApplication
import com.akroo.play.media.MediaRepository
import com.akroo.play.media.ThumbnailLoader
import com.akroo.play.permissions.PermissionHelper
import com.akroo.play.ui.theme.AmoledBlack
import com.akroo.play.ui.theme.CardDarkBorder
import com.akroo.play.ui.theme.CardDarkElevated
import com.akroo.play.ui.theme.LavenderHighlight
import com.akroo.play.ui.theme.RoyalPurple
import com.akroo.play.ui.theme.StatusSuccess
import com.akroo.play.ui.theme.StatusWarning
import com.akroo.play.ui.theme.TextPrimary
import com.akroo.play.ui.theme.TextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StorageLibrarySubScreen(
    onBackClick: () -> Unit,
    mediaRepository: MediaRepository? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = AkrooPlayApplication.instance.preferencesManager
    val favorites by prefs.favoritesFlow.collectAsState()

    val repo = mediaRepository ?: remember { MediaRepository(context) }
    val videos by repo.videosFlow.collectAsState()
    val folders = remember(videos) { repo.groupVideosByFolder(videos) }

    val hasStoragePermission = remember { PermissionHelper.hasVideoPermission(context) }

    fun calculateCacheSizeBytes(): Long {
        return try {
            val cache = context.cacheDir
            cache.walkTopDown().filter { it.isFile }.map { it.length() }.sum()
        } catch (_: Exception) {
            0L
        }
    }

    var cacheSizeBytes by remember { mutableStateOf(calculateCacheSizeBytes()) }
    var isRefreshing by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Storage & Library",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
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
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AmoledBlack)
            )
        },
        containerColor = AmoledBlack,
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Permission Status Pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(CardDarkElevated)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(if (hasStoragePermission) StatusSuccess else StatusWarning)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = if (hasStoragePermission) "Device Storage Access: Granted" else "Storage Access: Limited / Denied",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = if (hasStoragePermission) StatusSuccess else StatusWarning,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                )
            }

            // Section 1: Library Statistics
            Text(
                text = "INDEXED MEDIA STATS",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = RoyalPurple,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            )

            SettingsSectionCard {
                SettingsActionRow(
                    icon = Icons.Rounded.Movie,
                    title = "Total Video Files",
                    subtitle = "Accessible media files detected across device storage",
                    valueText = "${videos.size} files",
                    onClick = {}
                )

                HorizontalDivider(color = CardDarkBorder.copy(alpha = 0.3f), thickness = 0.5.dp)

                SettingsActionRow(
                    icon = Icons.Rounded.Folder,
                    title = "Video Folders",
                    subtitle = "Folders containing video media",
                    valueText = "${folders.size} folders",
                    onClick = {}
                )
            }

            // Section 2: Cache Management
            Text(
                text = "CACHE & STORAGE USAGE",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = RoyalPurple,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            )

            SettingsSectionCard {
                val formattedCache = String.format("%.2f MB", cacheSizeBytes / (1024f * 1024f))
                SettingsActionRow(
                    icon = Icons.Rounded.Storage,
                    title = "Thumbnail Disk Cache",
                    subtitle = "Temporary video preview thumbnails generated on disk",
                    valueText = formattedCache,
                    onClick = {}
                )

                HorizontalDivider(color = CardDarkBorder.copy(alpha = 0.3f), thickness = 0.5.dp)

                SettingsActionRow(
                    icon = Icons.Rounded.CleaningServices,
                    title = "Clear Thumbnail Cache",
                    subtitle = "Delete temporary thumbnail files to free device storage space",
                    valueText = "Clean",
                    onClick = {
                        scope.launch(Dispatchers.IO) {
                            try {
                                ThumbnailLoader.clearCache()
                                context.cacheDir.deleteRecursively()
                                context.cacheDir.mkdirs()
                            } catch (_: Exception) {}
                            val updated = calculateCacheSizeBytes()
                            withContext(Dispatchers.Main) {
                                cacheSizeBytes = updated
                            }
                        }
                    }
                )
            }

            // Section 3: Library Maintenance Actions
            Text(
                text = "MAINTENANCE ACTIONS",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = RoyalPurple,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            )

            SettingsSectionCard {
                SettingsActionRow(
                    icon = Icons.Rounded.Refresh,
                    title = if (isRefreshing) "Scanning Media Library…" else "Rescan Media Library",
                    subtitle = "Re-query Android MediaStore to detect newly added or deleted videos",
                    valueText = if (isRefreshing) "Scanning" else "Run",
                    onClick = {
                        if (!isRefreshing) {
                            isRefreshing = true
                            scope.launch {
                                repo.fetchVideos(favorites)
                                isRefreshing = false
                            }
                        }
                    }
                )

                HorizontalDivider(color = CardDarkBorder.copy(alpha = 0.3f), thickness = 0.5.dp)

                SettingsActionRow(
                    icon = Icons.Rounded.Security,
                    title = "Manage App Permissions in Android Settings",
                    subtitle = "View or modify system storage permission grants",
                    valueText = "Open",
                    onClick = {
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.fromParts("package", context.packageName, null)
                        }
                        context.startActivity(intent)
                    }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
