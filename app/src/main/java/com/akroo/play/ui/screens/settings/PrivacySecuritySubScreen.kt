package com.akroo.play.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.akroo.play.AkrooPlayApplication
import com.akroo.play.ui.theme.AmoledBlack
import com.akroo.play.ui.theme.CardDark
import com.akroo.play.ui.theme.CardDarkBorder
import com.akroo.play.ui.theme.LavenderHighlight
import com.akroo.play.ui.theme.RoyalPurple
import com.akroo.play.ui.theme.StatusError
import com.akroo.play.ui.theme.TextPrimary
import com.akroo.play.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacySecuritySubScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val prefs = AkrooPlayApplication.instance.preferencesManager
    val momentsRepo = AkrooPlayApplication.instance.momentsRepository
    val smartRepo = AkrooPlayApplication.instance.smartPlayRepository
    val scope = rememberCoroutineScope()

    val history by prefs.historyFlow.collectAsState()
    val favorites by prefs.favoritesFlow.collectAsState()
    val moments by momentsRepo.momentsFlow.collectAsState()
    val isHistoryEnabled by remember { mutableStateOf(prefs.isHistoryEnabled) }

    var historyEnabledState by remember { mutableStateOf(isHistoryEnabled) }

    var showClearHistoryDialog by remember { mutableStateOf(false) }
    var showClearPositionsDialog by remember { mutableStateOf(false) }
    var showClearFavoritesDialog by remember { mutableStateOf(false) }
    var showClearMomentsDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Privacy & Security",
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
            // Offline Security Guarantee
            Text(
                text = "SECURITY ARCHITECTURE",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = RoyalPurple,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            )

            SettingsSectionCard {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "100% Offline & Private",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "AKROO PLAY operates completely locally on your device. Zero analytics, zero telemetric logging, no remote tracking, and no internet transmission. All saved positions, bookmarks, and moments remain stored exclusively on your device storage.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextSecondary,
                            lineHeight = 18.sp
                        )
                    )
                }
            }

            // Section 1: Playback History Controls
            Text(
                text = "PLAYBACK HISTORY & POSITIONS",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = RoyalPurple,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            )

            SettingsSectionCard {
                SettingsSwitchItem(
                    icon = Icons.Rounded.History,
                    title = "Record Playback History",
                    subtitle = "Track recently watched media for 'Continue Watching'",
                    checked = historyEnabledState,
                    onCheckedChange = {
                        historyEnabledState = it
                        prefs.isHistoryEnabled = it
                    }
                )

                HorizontalDivider(color = CardDarkBorder.copy(alpha = 0.3f), thickness = 0.5.dp)

                SettingsActionRow(
                    icon = Icons.Rounded.DeleteSweep,
                    iconTint = StatusError,
                    title = "Clear Playback History",
                    subtitle = "Remove all continue watching history items",
                    valueText = "${history.size} items",
                    onClick = { showClearHistoryDialog = true }
                )

                HorizontalDivider(color = CardDarkBorder.copy(alpha = 0.3f), thickness = 0.5.dp)

                SettingsActionRow(
                    icon = Icons.Rounded.DeleteSweep,
                    iconTint = StatusError,
                    title = "Clear Saved Playback Positions",
                    subtitle = "Reset all automatic resume timestamps across all videos",
                    valueText = "Reset",
                    onClick = { showClearPositionsDialog = true }
                )
            }

            // Section 2: Bookmarks & Moments Management
            Text(
                text = "SAVED BOOKMARKS & MOMENTS",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = RoyalPurple,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            )

            SettingsSectionCard {
                SettingsActionRow(
                    icon = Icons.Rounded.Favorite,
                    iconTint = StatusError,
                    title = "Clear Bookmarked Favorites",
                    subtitle = "Remove all videos bookmarked with a heart",
                    valueText = "${favorites.size} saved",
                    onClick = { showClearFavoritesDialog = true }
                )

                HorizontalDivider(color = CardDarkBorder.copy(alpha = 0.3f), thickness = 0.5.dp)

                SettingsActionRow(
                    icon = Icons.Rounded.AutoAwesome,
                    iconTint = StatusError,
                    title = "Clear All Video Moments",
                    subtitle = "Permanently delete saved scenes and cached moment thumbnails",
                    valueText = "${moments.size} moments",
                    onClick = { showClearMomentsDialog = true }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showClearHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showClearHistoryDialog = false },
            containerColor = CardDark,
            title = { Text("Clear Playback History", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to clear your playback history? This will remove all items from Continue Watching.", color = TextSecondary) },
            confirmButton = {
                Button(
                    onClick = {
                        prefs.clearHistory()
                        showClearHistoryDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusError),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Clear All", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearHistoryDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    if (showClearPositionsDialog) {
        AlertDialog(
            onDismissRequest = { showClearPositionsDialog = false },
            containerColor = CardDark,
            title = { Text("Clear Saved Positions", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to reset all saved video positions? Videos will restart from the beginning next time they are played.", color = TextSecondary) },
            confirmButton = {
                Button(
                    onClick = {
                        prefs.clearAllSavedPositions()
                        showClearPositionsDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusError),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Reset All", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearPositionsDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    if (showClearFavoritesDialog) {
        AlertDialog(
            onDismissRequest = { showClearFavoritesDialog = false },
            containerColor = CardDark,
            title = { Text("Clear Favorites", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to remove all videos from your favorites list?", color = TextSecondary) },
            confirmButton = {
                Button(
                    onClick = {
                        prefs.clearFavorites()
                        showClearFavoritesDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusError),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Clear", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearFavoritesDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    if (showClearMomentsDialog) {
        AlertDialog(
            onDismissRequest = { showClearMomentsDialog = false },
            containerColor = CardDark,
            title = { Text("Clear All Moments", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to permanently delete all saved video moments and their cached preview thumbnails?", color = TextSecondary) },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch {
                            momentsRepo.clearAllMoments()
                        }
                        showClearMomentsDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusError),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Delete All", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearMomentsDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}
