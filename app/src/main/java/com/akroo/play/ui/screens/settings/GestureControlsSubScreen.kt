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
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.BrightnessMedium
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.Gesture
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Swipe
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VolumeUp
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
import com.akroo.play.ui.theme.AmoledBlack
import com.akroo.play.ui.theme.CardDark
import com.akroo.play.ui.theme.CardDarkBorder
import com.akroo.play.ui.theme.RoyalPurple
import com.akroo.play.ui.theme.TextPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GestureControlsSubScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val prefs = AkrooPlayApplication.instance.preferencesManager

    val areGesturesEnabled by prefs.areGesturesEnabledFlow.collectAsState()
    val isSwipeSeekingEnabled by prefs.isSwipeSeekingEnabledFlow.collectAsState()
    val isVolumeGestureEnabled by prefs.isVolumeGestureEnabledFlow.collectAsState()
    val isBrightnessGestureEnabled by prefs.isBrightnessGestureEnabledFlow.collectAsState()
    val isDoubleTapSeekEnabled by prefs.isDoubleTapSeekEnabledFlow.collectAsState()
    val doubleTapSeekSeconds by prefs.doubleTapSeekSecondsFlow.collectAsState()
    val isLongPress2xEnabled by prefs.isLongPress2xEnabledFlow.collectAsState()

    var showDoubleTapSecondsDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Gesture Controls",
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
            // Master Gesture Switch
            Text(
                text = "GESTURE ENGINE",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = RoyalPurple,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            )

            SettingsSectionCard {
                SettingsSwitchItem(
                    icon = Icons.Rounded.Gesture,
                    title = "Enable Gestures",
                    subtitle = "Master switch for all on-screen touch gestures",
                    checked = areGesturesEnabled,
                    onCheckedChange = { prefs.areGesturesEnabled = it }
                )
            }

            if (areGesturesEnabled) {
                // Section 1: Seeking Gestures
                Text(
                    text = "SEEKING & PLAYBACK MOTION",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = RoyalPurple,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                )

                SettingsSectionCard {
                    SettingsSwitchItem(
                        icon = Icons.Rounded.Swipe,
                        title = "Horizontal Swipe Seeking",
                        subtitle = "Swipe horizontally anywhere to scrub forward or backward with time preview",
                        checked = isSwipeSeekingEnabled,
                        onCheckedChange = { prefs.setSwipeSeekingEnabled(it) }
                    )

                    HorizontalDivider(color = CardDarkBorder.copy(alpha = 0.3f), thickness = 0.5.dp)

                    SettingsSwitchItem(
                        icon = Icons.Rounded.FastForward,
                        title = "Double-Tap to Seek",
                        subtitle = "Double tap left or right screen half to jump by set interval",
                        checked = isDoubleTapSeekEnabled,
                        onCheckedChange = { prefs.setDoubleTapSeekEnabled(it) }
                    )

                    if (isDoubleTapSeekEnabled) {
                        HorizontalDivider(color = CardDarkBorder.copy(alpha = 0.3f), thickness = 0.5.dp)

                        SettingsActionRow(
                            icon = Icons.Rounded.Timer,
                            title = "Double-Tap Seek Interval",
                            subtitle = "Seconds to seek per double-tap",
                            valueText = "${doubleTapSeekSeconds}s",
                            onClick = { showDoubleTapSecondsDialog = true }
                        )
                    }

                    HorizontalDivider(color = CardDarkBorder.copy(alpha = 0.3f), thickness = 0.5.dp)

                    SettingsSwitchItem(
                        icon = Icons.Rounded.Speed,
                        title = "Press & Hold for 2.0x Speed",
                        subtitle = "Long press anywhere during playback to temporarily accelerate to 2.0x",
                        checked = isLongPress2xEnabled,
                        onCheckedChange = { prefs.setLongPress2xEnabled(it) }
                    )
                }

                // Section 2: Volume & Brightness Sliders
                Text(
                    text = "VERTICAL SLIDERS",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = RoyalPurple,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                )

                SettingsSectionCard {
                    SettingsSwitchItem(
                        icon = Icons.AutoMirrored.Rounded.VolumeUp,
                        title = "Vertical Volume Gesture",
                        subtitle = "Slide vertically on the right half of screen (supports up to 200% volume boost)",
                        checked = isVolumeGestureEnabled,
                        onCheckedChange = { prefs.setVolumeGestureEnabled(it) }
                    )

                    HorizontalDivider(color = CardDarkBorder.copy(alpha = 0.3f), thickness = 0.5.dp)

                    SettingsSwitchItem(
                        icon = Icons.Rounded.BrightnessMedium,
                        title = "Vertical Brightness Gesture",
                        subtitle = "Slide vertically on the left half of screen to control screen brightness directly",
                        checked = isBrightnessGestureEnabled,
                        onCheckedChange = { prefs.setBrightnessGestureEnabled(it) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showDoubleTapSecondsDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showDoubleTapSecondsDialog = false },
            containerColor = CardDark,
            title = {
                Text(
                    text = "Double-Tap Seek Duration",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val intervals = listOf(
                        5 to "5 Seconds",
                        10 to "10 Seconds (Default)",
                        15 to "15 Seconds",
                        30 to "30 Seconds"
                    )
                    intervals.forEach { (sec, label) ->
                        val isSelected = doubleTapSeekSeconds == sec
                        SettingsActionRow(
                            title = label,
                            valueText = if (isSelected) "Selected" else null,
                            onClick = {
                                prefs.setDoubleTapSeekSeconds(sec)
                                showDoubleTapSecondsDialog = false
                            }
                        )
                    }
                }
            },
            confirmButton = {}
        )
    }
}
