package com.akroo.play.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ClosedCaption
import androidx.compose.material.icons.rounded.ClosedCaptionDisabled
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.akroo.play.player.SubtitleSyncHelper
import com.akroo.play.player.SubtitleTrackInfo
import com.akroo.play.ui.theme.NexusBorder
import com.akroo.play.ui.theme.NexusDeepSurface
import com.akroo.play.ui.theme.NexusElevatedSurface
import com.akroo.play.ui.theme.NexusPrimaryText
import com.akroo.play.ui.theme.NexusRoyalPurple
import com.akroo.play.ui.theme.NexusSecondaryText
import com.akroo.play.ui.theme.NexusSoftLavender

/**
 * AKROO NEXUS SubtitleSelectionDialog
 * Comprehensive subtitle track switcher with sync calibration and external file picker.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubtitleSelectionDialog(
    availableTracks: List<SubtitleTrackInfo>,
    activeSubtitleName: String?,
    isSubtitleEnabled: Boolean,
    subtitleOffsetMs: Long,
    onSelectTrack: (SubtitleTrackInfo) -> Unit,
    onDisableSubtitle: () -> Unit,
    onOffsetChanged: (Long) -> Unit,
    onPickExternalSubtitle: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = NexusDeepSurface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 8.dp)
                .padding(bottom = 28.dp)
        ) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.ClosedCaption,
                    contentDescription = null,
                    tint = NexusRoyalPurple,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.size(12.dp))
                Column {
                    Text(
                        text = "Subtitles",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = NexusPrimaryText,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    )
                    Text(
                        text = "Select, synchronize or load external subtitles",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = NexusSecondaryText,
                            fontSize = 12.sp
                        )
                    )
                }
            }

            // Subtitle Off Option
            val isOff = !isSubtitleEnabled
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable {
                        onDisableSubtitle()
                        onDismiss()
                    }
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = isOff,
                        onClick = {
                            onDisableSubtitle()
                            onDismiss()
                        },
                        colors = RadioButtonDefaults.colors(
                            selectedColor = NexusRoyalPurple,
                            unselectedColor = NexusSecondaryText
                        )
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Icon(
                        imageVector = Icons.Rounded.ClosedCaptionDisabled,
                        contentDescription = null,
                        tint = if (isOff) NexusSoftLavender else NexusSecondaryText,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = "Off",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            color = if (isOff) NexusSoftLavender else NexusPrimaryText,
                            fontWeight = if (isOff) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 15.sp
                        )
                    )
                }

                if (isOff) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Selected",
                        tint = NexusRoyalPurple,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Available Subtitle Tracks
            availableTracks.forEach { track ->
                val isSelected = isSubtitleEnabled && (track.isSelected || track.displayTitle == activeSubtitleName || track.label == activeSubtitleName)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            onSelectTrack(track)
                            onDismiss()
                        }
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        RadioButton(
                            selected = isSelected,
                            onClick = {
                                onSelectTrack(track)
                                onDismiss()
                            },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = NexusRoyalPurple,
                                unselectedColor = NexusSecondaryText
                            )
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Column {
                            Text(
                                text = track.displayTitle,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    color = if (isSelected) NexusSoftLavender else NexusPrimaryText,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 15.sp
                                )
                            )
                            Text(
                                text = if (track.isExternal) "External subtitle" else (track.language ?: "Default"),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = NexusSecondaryText,
                                    fontSize = 11.5.sp
                                )
                            )
                        }
                    }

                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Selected",
                            tint = NexusRoyalPurple,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // External Subtitle Picker Button
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable {
                        onPickExternalSubtitle()
                        onDismiss()
                    }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    tint = NexusSoftLavender,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Load Subtitle File (.srt, .vtt, .ass)",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = NexusSoftLavender,
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }

            // Subtitle Synchronization Adjustment (when subtitle is active)
            if (isSubtitleEnabled) {
                HorizontalDivider(
                    color = NexusBorder,
                    thickness = 0.5.dp,
                    modifier = Modifier.padding(vertical = 12.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Sync,
                            contentDescription = null,
                            tint = NexusRoyalPurple,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Subtitle Synchronization",
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = NexusPrimaryText,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }

                    Box(
                        modifier = Modifier
                            .background(NexusElevatedSurface, RoundedCornerShape(6.dp))
                            .border(1.dp, NexusBorder, RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = SubtitleSyncHelper.formatOffset(subtitleOffsetMs),
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = NexusSoftLavender,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Slider(
                    value = subtitleOffsetMs.toFloat(),
                    onValueChange = { onOffsetChanged(it.toLong()) },
                    valueRange = -10_000f..10_000f,
                    steps = 39,
                    colors = SliderDefaults.colors(
                        thumbColor = NexusSoftLavender,
                        activeTrackColor = NexusRoyalPurple,
                        inactiveTrackColor = NexusElevatedSurface
                    )
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = NexusRoyalPurple,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(
                    text = "Done",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                )
            }
        }
    }
}
