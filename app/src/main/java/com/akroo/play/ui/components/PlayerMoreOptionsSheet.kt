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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.akroo.play.player.AspectRatioMode
import com.akroo.play.ui.theme.NexusBorder
import com.akroo.play.ui.theme.NexusDeepSurface
import com.akroo.play.ui.theme.NexusElevatedSurface
import com.akroo.play.ui.theme.NexusMetallicSilver
import com.akroo.play.ui.theme.NexusPrimaryText
import com.akroo.play.ui.theme.NexusRoyalPurple
import com.akroo.play.ui.theme.NexusSecondaryText
import com.akroo.play.ui.theme.NexusSoftLavender

/**
 * AKROO NEXUS Player Quick Settings Panel
 * Modal bottom sheet with quick controls for Aspect Ratio, Sleep Timer, PiP, Moments,
 * Renderer, and Screen Lock.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerMoreOptionsSheet(
    isSleepTimerActive: Boolean,
    sleepTimerText: String?,
    isPipSupported: Boolean,
    momentsCount: Int,
    useTextureView: Boolean,
    isAudioBoostActive: Boolean = false,
    onOpenAudioEffects: () -> Unit = {},
    onSelectSleepTimer: () -> Unit,
    onEnterPip: () -> Unit,
    onOpenMoments: () -> Unit,
    onToggleRenderer: () -> Unit,
    onLockScreen: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = NexusDeepSurface,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(vertical = 10.dp)
                    .size(width = 38.dp, height = 4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(NexusBorder)
            )
        },
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Player Quick Settings",
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = NexusPrimaryText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                )

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(NexusElevatedSurface)
                        .border(0.6.dp, NexusBorder, RoundedCornerShape(6.dp))
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "NEXUS",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = NexusSoftLavender,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp,
                            letterSpacing = 0.6.sp
                        )
                    )
                }
            }

            // Audio Effects & Boost Option
            PlayerOptionItem(
                icon = Icons.Rounded.GraphicEq,
                title = "Audio Studio (Boost & EQ)",
                subtitle = if (isAudioBoostActive) "Volume boost or EQ active" else "Amplification, equalizer & bass boost",
                badgeActive = isAudioBoostActive,
                onClick = {
                    onDismiss()
                    onOpenAudioEffects()
                }
            )

            // Sleep Timer Option
            PlayerOptionItem(
                icon = Icons.Rounded.Bedtime,
                title = "Sleep Timer",
                subtitle = if (isSleepTimerActive) (sleepTimerText ?: "Active") else "Off",
                badgeActive = isSleepTimerActive,
                onClick = {
                    onDismiss()
                    onSelectSleepTimer()
                }
            )

            // Picture-in-Picture Option
            if (isPipSupported) {
                PlayerOptionItem(
                    icon = Icons.Rounded.PictureInPictureAlt,
                    title = "Picture in Picture",
                    subtitle = "Minimize video into a floating window",
                    onClick = {
                        onDismiss()
                        onEnterPip()
                    }
                )
            }

            // AKROO Moments Option
            PlayerOptionItem(
                icon = Icons.Rounded.AutoAwesome,
                title = "AKROO Moments",
                subtitle = if (momentsCount > 0) "$momentsCount saved highlight(s)" else "No moments saved yet",
                badgeActive = momentsCount > 0,
                onClick = {
                    onDismiss()
                    onOpenMoments()
                }
            )

            // Rendering Engine Option
            PlayerOptionItem(
                icon = Icons.Rounded.Layers,
                title = "Rendering Engine",
                subtitle = if (useTextureView) "TextureView (Max Compatibility)" else "SurfaceView (Hardware Accelerated)",
                onClick = {
                    onToggleRenderer()
                }
            )

            // Lock Screen Option
            PlayerOptionItem(
                icon = Icons.Rounded.Lock,
                title = "Lock Controls",
                subtitle = "Prevent accidental touch input",
                iconTint = NexusRoyalPurple,
                onClick = {
                    onDismiss()
                    onLockScreen()
                }
            )
        }
    }
}

@Composable
private fun PlayerOptionItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    iconTint: Color = NexusSoftLavender,
    badgeActive: Boolean = false,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 11.dp, horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(if (badgeActive) NexusRoyalPurple.copy(alpha = 0.25f) else NexusElevatedSurface)
                .border(
                    1.dp,
                    if (badgeActive) NexusRoyalPurple.copy(alpha = 0.7f) else NexusBorder,
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (badgeActive) NexusRoyalPurple else iconTint,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = NexusPrimaryText,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.5.sp
                )
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = if (badgeActive) NexusSoftLavender else NexusSecondaryText,
                    fontSize = 11.5.sp
                )
            )
        }

        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = NexusMetallicSilver,
            modifier = Modifier.size(18.dp)
        )
    }
}

