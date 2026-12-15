package com.akroo.play.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Visibility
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.akroo.play.AkrooPlayApplication
import com.akroo.play.ui.components.AspectRatioSelectionDialog
import com.akroo.play.ui.components.SpeedSelectionDialog
import com.akroo.play.ui.theme.AmoledBlack
import com.akroo.play.ui.theme.CardDarkBorder
import com.akroo.play.ui.theme.RoyalPurple
import com.akroo.play.ui.theme.TextPrimary
import com.akroo.play.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaybackSettingsSubScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val prefs = AkrooPlayApplication.instance.preferencesManager
    val smartRepo = AkrooPlayApplication.instance.smartPlayRepository

    val defaultSpeed by remember { mutableStateOf(prefs.defaultSpeed) }
    var speedState by remember { mutableStateOf(prefs.defaultSpeed) }

    val autoNext by remember { mutableStateOf(prefs.isAutoPlayNextEnabled) }
    var autoNextState by remember { mutableStateOf(autoNext) }

    val autoResume by prefs.isAutoResumeEnabledFlow.collectAsState()
    val defaultAspect by prefs.defaultAspectRatioFlow.collectAsState()
    val autoRotate by prefs.autoRotateOnFullscreenFlow.collectAsState()
    val autoHideSec by prefs.controlAutoHideSecondsFlow.collectAsState()
    val isPipEnabled by prefs.pipEnabledFlow.collectAsState()
    val useTextureView by prefs.useTextureViewFlow.collectAsState()

    var showSpeedDialog by remember { mutableStateOf(false) }
    var showAspectRatioDialog by remember { mutableStateOf(false) }
    var showAutoHideDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Playback Settings",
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
            // Section 1: Playback Behavior
            Text(
                text = "PLAYBACK ENGINE",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = RoyalPurple,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            )

            SettingsSectionCard {
                SettingsActionRow(
                    icon = Icons.Rounded.Speed,
                    title = "Default Playback Speed",
                    subtitle = "Initial playback rate for videos",
                    valueText = "${speedState}x",
                    onClick = { showSpeedDialog = true }
                )

                HorizontalDivider(color = CardDarkBorder.copy(alpha = 0.3f), thickness = 0.5.dp)

                SettingsSwitchItem(
                    icon = Icons.Rounded.History,
                    title = "Automatic Playback Resume",
                    subtitle = "Silently restore playback position when reopening videos without confirmation popups",
                    checked = autoResume,
                    onCheckedChange = {
                        prefs.setAutoResumeEnabled(it)
                        smartRepo.isSmartResumeEnabled = it
                    }
                )

                HorizontalDivider(color = CardDarkBorder.copy(alpha = 0.3f), thickness = 0.5.dp)

                SettingsSwitchItem(
                    icon = Icons.Rounded.SkipNext,
                    title = "Auto-play Next Video",
                    subtitle = "Automatically queue next video in current folder or playlist",
                    checked = autoNextState,
                    onCheckedChange = {
                        autoNextState = it
                        prefs.isAutoPlayNextEnabled = it
                    }
                )
            }

            // Section 2: Display & Aspect Ratio
            Text(
                text = "DISPLAY & CONTROLS",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = RoyalPurple,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            )

            SettingsSectionCard {
                SettingsActionRow(
                    icon = Icons.Rounded.AspectRatio,
                    title = "Default Aspect Ratio",
                    subtitle = "Fit, Fill, Zoom, 16:9, or 4:3",
                    valueText = when (defaultAspect) {
                        "FILL" -> "Fill Screen"
                        "ZOOM" -> "Zoom (100%)"
                        "SIXTEEN_NINE" -> "16:9"
                        "FOUR_THREE" -> "4:3"
                        else -> "Fit to Screen"
                    },
                    onClick = { showAspectRatioDialog = true }
                )

                HorizontalDivider(color = CardDarkBorder.copy(alpha = 0.3f), thickness = 0.5.dp)

                SettingsActionRow(
                    icon = Icons.Rounded.Visibility,
                    title = "Controls Auto-Hide Timer",
                    subtitle = "Time before onscreen player controls fade out",
                    valueText = if (autoHideSec == 0) "Never" else "${autoHideSec}s",
                    onClick = { showAutoHideDialog = true }
                )

                HorizontalDivider(color = CardDarkBorder.copy(alpha = 0.3f), thickness = 0.5.dp)

                SettingsSwitchItem(
                    icon = Icons.Rounded.ScreenRotation,
                    title = "Sensor-Based Fullscreen Rotation",
                    subtitle = "Follow physical device rotation (Landscape Left & Right)",
                    checked = autoRotate,
                    onCheckedChange = { prefs.setAutoRotateOnFullscreen(it) }
                )

                HorizontalDivider(color = CardDarkBorder.copy(alpha = 0.3f), thickness = 0.5.dp)

                SettingsSwitchItem(
                    icon = Icons.Rounded.PictureInPictureAlt,
                    title = "Picture-in-Picture (PiP)",
                    subtitle = "Automatically pop out video when pressing Home or switching apps",
                    checked = isPipEnabled,
                    onCheckedChange = { prefs.isPipEnabled = it }
                )
            }

            // Section 3: Hardware Compatibility
            Text(
                text = "HARDWARE & RENDERING",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = RoyalPurple,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            )

            SettingsSectionCard {
                SettingsSwitchItem(
                    icon = Icons.Rounded.Layers,
                    title = "TextureView Compatibility Mode",
                    subtitle = "Alternative rendering pipeline for devices experiencing black screens with SurfaceView",
                    checked = useTextureView,
                    onCheckedChange = { prefs.useTextureView = it }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showSpeedDialog) {
        SpeedSelectionDialog(
            currentSpeed = speedState,
            onSpeedSelected = { speed ->
                speedState = speed
                prefs.defaultSpeed = speed
            },
            onDismiss = { showSpeedDialog = false }
        )
    }

    if (showAspectRatioDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showAspectRatioDialog = false },
            containerColor = com.akroo.play.ui.theme.CardDark,
            title = {
                Text(
                    text = "Default Aspect Ratio",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val ratios = listOf(
                        "FIT" to "Fit to Screen",
                        "FILL" to "Fill Screen",
                        "ZOOM" to "Zoom (100%)",
                        "SIXTEEN_NINE" to "16:9 Standard",
                        "FOUR_THREE" to "4:3 Classic"
                    )
                    ratios.forEach { (key, label) ->
                        val isSelected = defaultAspect == key
                        SettingsActionRow(
                            title = label,
                            valueText = if (isSelected) "Selected" else null,
                            onClick = {
                                prefs.setDefaultAspectRatio(key)
                                showAspectRatioDialog = false
                            }
                        )
                    }
                }
            },
            confirmButton = {}
        )
    }

    if (showAutoHideDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showAutoHideDialog = false },
            containerColor = com.akroo.play.ui.theme.CardDark,
            title = {
                Text(
                    text = "Controls Auto-Hide Duration",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val intervals = listOf(
                        2 to "2 Seconds",
                        3 to "3 Seconds (Default)",
                        5 to "5 Seconds",
                        8 to "8 Seconds",
                        10 to "10 Seconds",
                        0 to "Never Hide"
                    )
                    intervals.forEach { (sec, label) ->
                        val isSelected = autoHideSec == sec
                        SettingsActionRow(
                            title = label,
                            valueText = if (isSelected) "Selected" else null,
                            onClick = {
                                prefs.setControlAutoHideSeconds(sec)
                                showAutoHideDialog = false
                            }
                        )
                    }
                }
            },
            confirmButton = {}
        )
    }
}
