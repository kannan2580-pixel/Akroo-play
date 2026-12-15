package com.akroo.play.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeDown
import androidx.compose.material.icons.automirrored.rounded.VolumeMute
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.BrightnessLow
import androidx.compose.material.icons.rounded.BrightnessMedium
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.akroo.play.data.model.VideoItem
import com.akroo.play.ui.theme.NexusBorder
import com.akroo.play.ui.theme.NexusDeepSurface
import com.akroo.play.ui.theme.NexusElevatedSurface
import com.akroo.play.ui.theme.NexusMetallicSilver
import com.akroo.play.ui.theme.NexusPrimaryText
import com.akroo.play.ui.theme.NexusRoyalPurple
import com.akroo.play.ui.theme.NexusSecondaryText
import com.akroo.play.ui.theme.NexusSoftLavender
import kotlin.math.abs

enum class GestureType {
    NONE,
    VOLUME,
    BRIGHTNESS
}

/**
 * AKROO NEXUS Gesture Overlay
 * Minimalist, luxury HUD popup for volume and brightness gestures.
 */
@Composable
fun GestureOverlay(
    gestureType: GestureType,
    levelFraction: Float,
    visible: Boolean,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible && gestureType != GestureType.NONE,
        enter = fadeIn(animationSpec = tween(150)) + scaleIn(initialScale = 0.92f),
        exit = fadeOut(animationSpec = tween(200)) + scaleOut(targetScale = 0.92f),
        modifier = modifier
    ) {
        val isBoosted = gestureType == GestureType.VOLUME && levelFraction > 1.0f

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(NexusDeepSurface.copy(alpha = 0.92f))
                .border(
                    width = 1.2.dp,
                    color = if (isBoosted) NexusRoyalPurple else NexusBorder,
                    shape = RoundedCornerShape(20.dp)
                )
                .padding(horizontal = 24.dp, vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                val icon = when (gestureType) {
                    GestureType.BRIGHTNESS -> when {
                        levelFraction > 0.66f -> Icons.Rounded.BrightnessHigh
                        levelFraction > 0.33f -> Icons.Rounded.BrightnessMedium
                        else -> Icons.Rounded.BrightnessLow
                    }
                    GestureType.VOLUME -> when {
                        levelFraction <= 0.01f -> Icons.AutoMirrored.Rounded.VolumeMute
                        levelFraction < 0.5f -> Icons.AutoMirrored.Rounded.VolumeDown
                        else -> Icons.AutoMirrored.Rounded.VolumeUp
                    }
                    GestureType.NONE -> Icons.AutoMirrored.Rounded.VolumeUp
                }

                val title = if (gestureType == GestureType.BRIGHTNESS) "Brightness" else "Volume"
                val percent = (levelFraction * 100).toInt()

                // Circular icon container
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(NexusElevatedSurface)
                        .border(1.dp, if (isBoosted) NexusRoyalPurple.copy(alpha = 0.8f) else NexusBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = if (isBoosted) NexusSoftLavender else NexusRoyalPurple,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Progress Indicator (standard 0-100% or amplified 101-200%)
                if (isBoosted) {
                    LinearProgressIndicator(
                        progress = { (levelFraction - 1.0f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .size(width = 120.dp, height = 5.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = NexusSoftLavender,
                        trackColor = NexusRoyalPurple
                    )
                } else {
                    LinearProgressIndicator(
                        progress = { levelFraction.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .size(width = 110.dp, height = 5.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = NexusRoyalPurple,
                        trackColor = NexusElevatedSurface
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                AnimatedContent(
                    targetState = isBoosted,
                    transitionSpec = {
                        (fadeIn(animationSpec = tween(180)) + scaleIn(initialScale = 0.9f))
                            .togetherWith(fadeOut(animationSpec = tween(120)) + scaleOut(targetScale = 0.9f))
                    },
                    label = "NexusBoostIndicatorAnim"
                ) { boosted ->
                    if (boosted) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(NexusRoyalPurple.copy(alpha = 0.35f))
                                .border(1.dp, NexusRoyalPurple, RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 3.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "BOOST · $percent%",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = NexusSoftLavender,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp,
                                    letterSpacing = 0.6.sp
                                )
                            )
                        }
                    } else {
                        Text(
                            text = "$percent%",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = NexusPrimaryText,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        )
                    }
                }
            }
        }
    }
}

/**
 * AKROO NEXUS Seek Gesture Overlay
 * Minimalist HUD popup for horizontal swipe seeking.
 */
@Composable
fun SeekGestureOverlay(
    visible: Boolean,
    seekDeltaMs: Long,
    targetPositionMs: Long,
    durationMs: Long,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(150)) + scaleIn(initialScale = 0.9f),
        exit = fadeOut(animationSpec = tween(200)) + scaleOut(targetScale = 0.9f),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(NexusDeepSurface.copy(alpha = 0.92f))
                .border(1.2.dp, NexusRoyalPurple.copy(alpha = 0.7f), RoundedCornerShape(20.dp))
                .padding(horizontal = 24.dp, vertical = 18.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                val isForward = seekDeltaMs >= 0
                val icon = if (isForward) Icons.Rounded.FastForward else Icons.Rounded.FastRewind
                val sign = if (isForward) "+" else "-"
                val deltaFormatted = VideoItem.formatDuration(abs(seekDeltaMs))
                val deltaText = "$sign$deltaFormatted"

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(NexusElevatedSurface),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = if (isForward) "Forward" else "Rewind",
                            tint = NexusSoftLavender,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Text(
                        text = deltaText,
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = NexusPrimaryText,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp,
                            letterSpacing = 0.8.sp
                        )
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                val targetFormatted = VideoItem.formatDuration(targetPositionMs)
                val durationFormatted = VideoItem.formatDuration(durationMs)
                Text(
                    text = "$targetFormatted / $durationFormatted",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = NexusSecondaryText,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                val progress = if (durationMs > 0) {
                    (targetPositionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
                } else 0f

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .size(width = 140.dp, height = 4.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = NexusRoyalPurple,
                    trackColor = NexusElevatedSurface
                )
            }
        }
    }
}

