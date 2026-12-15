package com.akroo.play.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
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
import com.akroo.play.player.AspectRatioMode
import com.akroo.play.ui.theme.NexusBorder
import com.akroo.play.ui.theme.NexusDeepSurface
import com.akroo.play.ui.theme.NexusElevatedSurface
import com.akroo.play.ui.theme.NexusPrimaryText
import com.akroo.play.ui.theme.NexusRoyalPurple
import com.akroo.play.ui.theme.NexusSecondaryText
import com.akroo.play.ui.theme.NexusSoftLavender

/**
 * AKROO PLAY 2.0 Display Mode Selector
 * Bottom sheet modal to switch between Fit Screen, Crop, Fill, Stretch,
 * Original Aspect Ratio, and Zoom with visual selection highlights.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AspectRatioSelectionDialog(
    currentMode: AspectRatioMode,
    onSelectMode: (AspectRatioMode) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val descriptions = mapOf(
        AspectRatioMode.FIT to "Fit entire video inside screen without cropping or distortion",
        AspectRatioMode.CROP to "Crop overflowing edges to fill screen without distortion",
        AspectRatioMode.FILL to "Fill screen width while preserving video aspect ratio",
        AspectRatioMode.STRETCH to "Stretch video to fill entire screen geometry",
        AspectRatioMode.ORIGINAL to "Preserve exact source video aspect ratio",
        AspectRatioMode.ZOOM to "Zoom in (1.2x) for an immersive close-up view"
    )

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
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.AspectRatio,
                    contentDescription = null,
                    tint = NexusRoyalPurple,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.size(12.dp))
                Column {
                    Text(
                        text = "Display Mode",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = NexusPrimaryText,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    )
                    Text(
                        text = "Choose how video adapts to your screen",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = NexusSecondaryText,
                            fontSize = 12.sp
                        )
                    )
                }
            }

            AspectRatioMode.entries.forEach { mode ->
                val isSelected = currentMode == mode
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) NexusElevatedSurface else Color.Transparent)
                        .border(
                            width = if (isSelected) 1.dp else 0.dp,
                            color = if (isSelected) NexusRoyalPurple.copy(alpha = 0.7f) else Color.Transparent,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable {
                            onSelectMode(mode)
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
                                onSelectMode(mode)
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
                                text = mode.displayName,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    color = if (isSelected) NexusSoftLavender else NexusPrimaryText,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 14.5.sp
                                )
                            )
                            descriptions[mode]?.let { desc ->
                                Spacer(modifier = Modifier.height(1.dp))
                                Text(
                                    text = desc,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = NexusSecondaryText,
                                        fontSize = 11.sp
                                    )
                                )
                            }
                        }
                    }

                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Selected",
                            tint = NexusRoyalPurple,
                            modifier = Modifier
                                .padding(end = 6.dp)
                                .size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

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
