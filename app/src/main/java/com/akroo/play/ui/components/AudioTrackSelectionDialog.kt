package com.akroo.play.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Audiotrack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import com.akroo.play.player.AudioTrackInfo
import com.akroo.play.ui.theme.NexusBorder
import com.akroo.play.ui.theme.NexusDeepSurface
import com.akroo.play.ui.theme.NexusElevatedSurface
import com.akroo.play.ui.theme.NexusPrimaryText
import com.akroo.play.ui.theme.NexusRoyalPurple
import com.akroo.play.ui.theme.NexusSecondaryText
import com.akroo.play.ui.theme.NexusSoftLavender
import kotlin.math.roundToInt

/**
 * AKROO NEXUS AudioTrackSelectionDialog
 * Bottom sheet to inspect and switch active audio tracks across multi-language audio streams,
 * with a quick shortcut to Audio Studio (Volume Boost, Equalizer & Bass Boost).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AudioTrackSelectionDialog(
    availableTracks: List<AudioTrackInfo>,
    onSelectTrack: (AudioTrackInfo) -> Unit,
    onOpenAudioEffects: (() -> Unit)? = null,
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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Audiotrack,
                    contentDescription = null,
                    tint = NexusRoyalPurple,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.size(12.dp))
                Column {
                    Text(
                        text = "Audio Track",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = NexusPrimaryText,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    )
                    Text(
                        text = if (availableTracks.size > 1) "${availableTracks.size} audio streams available" else "Audio stream",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = NexusSecondaryText,
                            fontSize = 12.sp
                        )
                    )
                }
            }

            if (availableTracks.isEmpty()) {
                Text(
                    text = "Default Audio Stream",
                    style = MaterialTheme.typography.bodyMedium.copy(color = NexusSecondaryText),
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            } else {
                availableTracks.forEach { track ->
                    val isSelected = track.isSelected
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                onSelectTrack(track)
                                onDismiss()
                            }
                            .padding(horizontal = 8.dp, vertical = 12.dp),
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
                                    text = "${track.mimeType ?: "Audio"} • ${track.channelCount} channels",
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
            }

            if (onOpenAudioEffects != null) {
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onOpenAudioEffects()
                    },
                    border = androidx.compose.foundation.BorderStroke(1.dp, NexusRoyalPurple.copy(alpha = 0.7f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GraphicEq,
                        contentDescription = null,
                        tint = NexusSoftLavender,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Audio Studio (Boost & Equalizer)",
                        color = NexusSoftLavender,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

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

/**
 * AKROO PLAY 2.0 In-Player Audio Studio Quick Sheet
 * Provides direct access to Volume Amplification (100%-200%), Equalizer presets,
 * and Bass Boost without interrupting playback.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerAudioEffectsSheet(
    amplificationFraction: Float,
    isEqualizerEnabled: Boolean,
    equalizerPreset: Int,
    presets: List<String>,
    bassBoostStrength: Int,
    onAmplificationChange: (Float) -> Unit,
    onEqualizerToggle: (Boolean) -> Unit,
    onSelectPreset: (Int) -> Unit,
    onBassBoostChange: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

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
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.GraphicEq,
                    contentDescription = null,
                    tint = NexusRoyalPurple,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Audio Studio",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = NexusPrimaryText,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    )
                    Text(
                        text = "Volume amplification, equalizer & bass boost",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = NexusSecondaryText,
                            fontSize = 12.sp
                        )
                    )
                }
            }

            // Volume Amplification Slider (100% - 200%)
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Volume Amplification",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = NexusPrimaryText,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    val pct = (amplificationFraction * 100f).roundToInt()
                    Text(
                        text = if (pct > 100) "$pct% (BOOST ON)" else "100% (Normal)",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = if (pct > 100) NexusRoyalPurple else NexusSecondaryText,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
                Slider(
                    value = amplificationFraction.coerceIn(1.0f, 2.0f),
                    onValueChange = onAmplificationChange,
                    valueRange = 1.0f..2.0f,
                    colors = SliderDefaults.colors(
                        thumbColor = NexusSoftLavender,
                        activeTrackColor = NexusRoyalPurple,
                        inactiveTrackColor = NexusElevatedSurface
                    )
                )
            }

            HorizontalDivider(color = NexusBorder, thickness = 0.5.dp)

            // Equalizer Toggle + Presets
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Hardware Equalizer",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = NexusPrimaryText,
                        fontWeight = FontWeight.SemiBold
                    )
                )
                Switch(
                    checked = isEqualizerEnabled,
                    onCheckedChange = onEqualizerToggle,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = NexusRoyalPurple,
                        uncheckedThumbColor = NexusSecondaryText,
                        uncheckedTrackColor = NexusElevatedSurface
                    )
                )
            }

            if (isEqualizerEnabled && presets.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presets.forEachIndexed { idx, name ->
                        val isSelected = idx == equalizerPreset
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) NexusRoyalPurple else NexusElevatedSurface)
                                .border(
                                    1.dp,
                                    if (isSelected) NexusRoyalPurple else NexusBorder,
                                    RoundedCornerShape(10.dp)
                                )
                                .clickable { onSelectPreset(idx) }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = name,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = if (isSelected) Color.White else NexusSecondaryText,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            )
                        }
                    }
                }
            }

            // Bass Boost Slider (0 - 1000)
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Bass Boost",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = NexusPrimaryText,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    Text(
                        text = "${(bassBoostStrength / 10)}%",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = NexusSoftLavender,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
                Slider(
                    value = bassBoostStrength.toFloat().coerceIn(0f, 1000f),
                    onValueChange = { onBassBoostChange(it.roundToInt()) },
                    valueRange = 0f..1000f,
                    colors = SliderDefaults.colors(
                        thumbColor = NexusSoftLavender,
                        activeTrackColor = NexusRoyalPurple,
                        inactiveTrackColor = NexusElevatedSurface
                    )
                )
            }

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
                Text("Done", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
