package com.akroo.play.ui.components

import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.akroo.play.R
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ClosedCaption
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.akroo.play.data.model.PlaybackHistoryItem
import com.akroo.play.data.model.VideoItem
import com.akroo.play.navigation.MainBottomNavTab
import com.akroo.play.ui.theme.NexusAmoledBlack
import com.akroo.play.ui.theme.NexusBorder
import com.akroo.play.ui.theme.NexusBorderSubtle
import com.akroo.play.ui.theme.NexusDeepSurface
import com.akroo.play.ui.theme.NexusElevatedSurface
import com.akroo.play.ui.theme.NexusGlow
import com.akroo.play.ui.theme.NexusMetallicSilver
import com.akroo.play.ui.theme.NexusPrimaryText
import com.akroo.play.ui.theme.NexusRoyalPurple
import com.akroo.play.ui.theme.NexusSecondaryText
import com.akroo.play.ui.theme.NexusSoftLavender

/**
 * AKROO NEXUS Brand Header
 * Refined wordmark, purple brand accent, NEXUS badge, and search / settings actions.
 */
@Composable
fun NexusBrandHeader(
    onSearchClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
            .background(NexusAmoledBlack)
            .padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Brand Logo & Wordmark
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            // AKROO PLAY Brand Emblem
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(NexusElevatedSurface, NexusAmoledBlack)
                        )
                    )
                    .border(1.2.dp, NexusRoyalPurple.copy(alpha = 0.7f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.akroo_logo),
                    contentDescription = "AKROO PLAY Logo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(28.dp)
                        .padding(1.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Custom Wordmark
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "AKROO",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = NexusPrimaryText,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.4.sp,
                            fontSize = 19.sp
                        )
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "PLAY",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = NexusRoyalPurple,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.4.sp,
                            fontSize = 19.sp
                        )
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    // AKROO NEXUS Edition Badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(NexusElevatedSurface)
                            .border(0.8.dp, NexusRoyalPurple.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "NEXUS",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = NexusSoftLavender,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp,
                                letterSpacing = 0.8.sp
                            )
                        )
                    }
                }
            }
        }

        // Action Shortcuts
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Search Button
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(NexusDeepSurface)
                    .border(1.dp, NexusBorder, CircleShape)
                    .clickable(onClick = onSearchClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Search",
                    tint = NexusMetallicSilver,
                    modifier = Modifier.size(20.dp)
                )
            }

            // Settings Button
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(NexusDeepSurface)
                    .border(1.dp, NexusBorder, CircleShape)
                    .clickable(onClick = onSettingsClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = "Settings",
                    tint = NexusMetallicSilver,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

/**
 * AKROO NEXUS Cinematic Featured Video Hero Section
 * Visually dominant presentation with real video thumbnail, readable gradient overlay,
 * video metadata, watched progress (if any), and prominent Play action.
 */
@Composable
fun NexusFeaturedVideoCard(
    video: VideoItem,
    historyItem: PlaybackHistoryItem?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.985f else 1.0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "nexus_featured_scale"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(260.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(24.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = NexusDeepSurface),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = Brush.verticalGradient(
                listOf(
                    NexusRoyalPurple.copy(alpha = 0.45f),
                    NexusBorder
                )
            )
        )
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Real Local Video Thumbnail as Cinematic Background
            VideoThumbnailView(
                uri = video.uri,
                contentDescription = video.title,
                modifier = Modifier.fillMaxSize()
            )

            // Subtle Cinematic Dark Gradient Overlay for optimal legibility
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.25f),
                                Color.Black.copy(alpha = 0.55f),
                                NexusAmoledBlack.copy(alpha = 0.94f)
                            )
                        )
                    )
            )

            // Top Status Bar: Tag & Quality Badge
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Featured / Continue Watching Pill
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(NexusRoyalPurple.copy(alpha = 0.85f))
                        .border(1.dp, NexusSoftLavender.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 9.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (historyItem != null && historyItem.progressFraction > 0.05f) "RESUME PLAYBACK" else "FEATURED VIDEO",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 9.sp,
                            letterSpacing = 0.9.sp
                        )
                    )
                }

                // Resolution or Duration Badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color.Black.copy(alpha = 0.75f))
                        .border(0.8.dp, NexusBorder, RoundedCornerShape(6.dp))
                        .padding(horizontal = 7.dp, vertical = 3.dp)
                ) {
                    val badgeText = if (video.displayResolution.isNotBlank() && video.displayResolution != "Video") {
                        video.displayResolution
                    } else {
                        video.formattedDuration
                    }
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = NexusMetallicSilver,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.sp
                        )
                    )
                }
            }

            // Bottom Cinematic Information & Play CTA
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                // Video Title
                Text(
                    text = video.title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = NexusPrimaryText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        lineHeight = 22.sp
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Metadata Row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = video.folderName,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = NexusSoftLavender,
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.sp
                        )
                    )

                    Text(
                        text = "•",
                        style = MaterialTheme.typography.bodySmall.copy(color = NexusSecondaryText)
                    )

                    Text(
                        text = video.formattedDuration,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = NexusSecondaryText,
                            fontSize = 11.sp
                        )
                    )

                    if (video.formattedSize.isNotBlank()) {
                        Text(
                            text = "•",
                            style = MaterialTheme.typography.bodySmall.copy(color = NexusSecondaryText)
                        )
                        Text(
                            text = video.formattedSize,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = NexusSecondaryText,
                                fontSize = 11.sp
                            )
                        )
                    }
                }

                // Watched Progress Indicator (if active in history)
                if (historyItem != null && historyItem.progressFraction > 0f) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        LinearProgressIndicator(
                            progress = { historyItem.progressFraction },
                            modifier = Modifier
                                .weight(1f)
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp)),
                            color = NexusRoyalPurple,
                            trackColor = NexusElevatedSurface
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = historyItem.formattedRemainingTime,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = NexusSoftLavender,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 10.sp
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Prominent Play Action Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Button(
                        onClick = onClick,
                        colors = ButtonDefaults.buttonColors(containerColor = NexusRoyalPurple),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (historyItem != null && historyItem.progressFraction > 0.05f) "Resume Watching" else "Watch Now",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        )
                    }
                }
            }
        }
    }
}

/**
 * AKROO NEXUS Continue Watching Card
 * Premium horizontal carousel card with real local thumbnail, sleek progress bar,
 * remaining duration, dismiss action, and smooth press feedback.
 */
@Composable
fun NexusContinueWatchingCard(
    item: PlaybackHistoryItem,
    onClick: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1.0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "nexus_continue_scale"
    )

    Card(
        modifier = modifier
            .width(264.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(18.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = NexusDeepSurface),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = SolidColor(NexusBorder)
        )
    ) {
        Column {
            // Thumbnail container with overlays
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(138.dp)
            ) {
                VideoThumbnailView(
                    uri = item.uri,
                    contentDescription = item.title,
                    modifier = Modifier.fillMaxSize()
                )

                // Quick Play Center Button Overlay
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.65f))
                        .border(1.dp, NexusRoyalPurple.copy(alpha = 0.7f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Resume",
                        tint = NexusSoftLavender,
                        modifier = Modifier.size(22.dp)
                    )
                }

                // Dismiss / Remove from History Button
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(26.dp)
                        .background(Color.Black.copy(alpha = 0.65f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Remove",
                        tint = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.size(14.dp)
                    )
                }

                // Current Position / Total Duration Badge
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(horizontal = 8.dp, vertical = 7.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(Color.Black.copy(alpha = 0.82f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "${VideoItem.formatDuration(item.lastPositionMs)} / ${VideoItem.formatDuration(item.durationMs)}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.5.sp
                        )
                    )
                }

                // Seamless Watched Progress Bar at bottom of thumbnail
                LinearProgressIndicator(
                    progress = { item.progressFraction },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(3.5.dp),
                    color = NexusRoyalPurple,
                    trackColor = NexusElevatedSurface
                )
            }

            // Card Bottom Details
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = NexusPrimaryText,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = item.folderName,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = NexusSecondaryText,
                            fontSize = 11.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )

                    Text(
                        text = item.formattedRemainingTime,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = NexusSoftLavender,
                            fontWeight = FontWeight.Medium,
                            fontSize = 10.5.sp
                        )
                    )
                }
            }
        }
    }
}

/**
 * AKROO NEXUS Recently Added Video Card
 * Thumbnail-first gallery item with clean folder pill, duration tag, and press scale.
 */
@Composable
fun NexusRecentlyAddedCard(
    video: VideoItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1.0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "nexus_recent_scale"
    )

    Card(
        modifier = modifier
            .width(220.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(18.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = NexusDeepSurface),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = SolidColor(NexusBorder)
        )
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(124.dp)
            ) {
                VideoThumbnailView(
                    uri = video.uri,
                    contentDescription = video.title,
                    modifier = Modifier.fillMaxSize()
                )

                // Quick Play Center Icon
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.55f))
                        .border(0.8.dp, NexusRoyalPurple.copy(alpha = 0.5f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Play",
                        tint = NexusSoftLavender,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Duration Badge
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(Color.Black.copy(alpha = 0.82f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = video.formattedDuration,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.5.sp
                        )
                    )
                }

                // Quality tag if available
                if (video.displayResolution.isNotBlank() && video.displayResolution != "Video") {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(6.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color.Black.copy(alpha = 0.75f))
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = video.displayResolution,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = NexusMetallicSilver,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Medium
                            )
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(11.dp)
            ) {
                Text(
                    text = video.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = NexusPrimaryText,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f, fill = false)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Folder,
                            contentDescription = null,
                            tint = NexusSecondaryText,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = video.folderName,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = NexusSecondaryText,
                                fontSize = 11.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Text(
                        text = video.formattedDate,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = NexusSecondaryText,
                            fontSize = 10.sp
                        )
                    )
                }
            }
        }
    }
}

/**
 * AKROO NEXUS Smart Viewing Insights
 * Retains real user playback preferences & habits only (speed, Audio DNA, subtitles, favorite moments).
 */
@Composable
fun NexusSmartInsightsSection(
    frequentlyUsedSpeed: Float?,
    audioDnaCount: Int,
    recentSubtitlePref: Pair<Boolean, Long>?,
    favoriteMomentsCount: Int,
    onFavoriteMomentsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Bolt,
                contentDescription = null,
                tint = NexusSoftLavender,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Smart Insights",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = NexusPrimaryText,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            )
            Spacer(modifier = Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(NexusElevatedSurface)
                    .border(0.6.dp, NexusBorder, RoundedCornerShape(6.dp))
                    .padding(horizontal = 7.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "Real Habits",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = NexusSoftLavender,
                        fontWeight = FontWeight.Medium,
                        fontSize = 10.sp
                    )
                )
            }
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(vertical = 2.dp)
        ) {
            if (favoriteMomentsCount > 0) {
                item {
                    NexusInsightChip(
                        icon = Icons.Rounded.AutoAwesome,
                        title = "$favoriteMomentsCount Favorite Moments",
                        subtitle = "Saved Highlights",
                        onClick = onFavoriteMomentsClick
                    )
                }
            }

            if (frequentlyUsedSpeed != null) {
                item {
                    NexusInsightChip(
                        icon = Icons.Rounded.Speed,
                        title = "${frequentlyUsedSpeed}x Playback",
                        subtitle = "Frequent Speed",
                        onClick = {}
                    )
                }
            }

            if (audioDnaCount > 0) {
                item {
                    NexusInsightChip(
                        icon = Icons.Rounded.GraphicEq,
                        title = "$audioDnaCount Audio DNA",
                        subtitle = "Amplified & Custom EQ",
                        onClick = {}
                    )
                }
            }

            if (recentSubtitlePref != null) {
                val (subEnabled, subOffset) = recentSubtitlePref
                val subText = if (subOffset != 0L) "${subOffset}ms sync" else if (subEnabled) "Enabled" else "Off"
                item {
                    NexusInsightChip(
                        icon = Icons.Rounded.ClosedCaption,
                        title = "Subtitles: $subText",
                        subtitle = "Recent Habit",
                        onClick = {}
                    )
                }
            }
        }
    }
}

@Composable
fun NexusInsightChip(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1.0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "nexus_insight_chip"
    )

    Box(
        modifier = Modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(14.dp))
            .background(NexusDeepSurface)
            .border(1.dp, NexusBorder, RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 14.dp, vertical = 9.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(NexusRoyalPurple.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = NexusSoftLavender,
                    modifier = Modifier.size(17.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = NexusPrimaryText,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = NexusSecondaryText,
                        fontSize = 10.sp
                    )
                )
            }
        }
    }
}

/**
 * AKROO NEXUS Library Overview
 * Distinctive 3-entry point hub for All Videos, Folders, and Favorites.
 */
@Composable
fun NexusLibraryOverview(
    videoCount: Int,
    folderCount: Int,
    favoriteCount: Int,
    onAllVideosClick: () -> Unit,
    onFoldersClick: () -> Unit,
    onFavoritesClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Library Overview",
            style = MaterialTheme.typography.titleLarge.copy(
                color = NexusPrimaryText,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            ),
            modifier = Modifier.padding(bottom = 12.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // All Videos Tile
            NexusOverviewCard(
                title = "All Videos",
                countText = "$videoCount videos",
                icon = Icons.Rounded.VideoLibrary,
                iconTint = NexusSoftLavender,
                iconBg = NexusRoyalPurple.copy(alpha = 0.25f),
                onClick = onAllVideosClick,
                modifier = Modifier.weight(1f)
            )

            // Folders Tile
            NexusOverviewCard(
                title = "Folders",
                countText = "$folderCount folders",
                icon = Icons.Rounded.Folder,
                iconTint = NexusMetallicSilver,
                iconBg = NexusElevatedSurface,
                onClick = onFoldersClick,
                modifier = Modifier.weight(1f)
            )

            // Favorites Tile
            NexusOverviewCard(
                title = "Favorites",
                countText = "$favoriteCount saved",
                icon = Icons.Rounded.Favorite,
                iconTint = Color(0xFFF43F5E),
                iconBg = Color(0x22F43F5E),
                onClick = onFavoritesClick,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun NexusOverviewCard(
    title: String,
    countText: String,
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1.0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "nexus_overview_scale"
    )

    Card(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = NexusDeepSurface),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = SolidColor(NexusBorder)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(19.dp)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    color = NexusPrimaryText,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = countText,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = NexusSecondaryText,
                    fontSize = 10.5.sp
                ),
                maxLines = 1
            )
        }
    }
}

/**
 * AKROO NEXUS Bottom Navigation Bar
 * Custom luxury navigation bar with glowing purple active indicator and smooth feedback.
 */
@Composable
fun NexusBottomNavigationBar(
    currentTab: MainBottomNavTab,
    onTabSelected: (MainBottomNavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
            .background(NexusDeepSurface)
            .border(
                width = 0.8.dp,
                color = NexusBorderSubtle
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceAround
    ) {
        NexusNavItem(
            label = "Home",
            icon = Icons.Rounded.Home,
            isSelected = currentTab == MainBottomNavTab.HOME,
            onClick = { onTabSelected(MainBottomNavTab.HOME) },
            modifier = Modifier.weight(1f)
        )

        NexusNavItem(
            label = "Library",
            icon = Icons.Rounded.VideoLibrary,
            isSelected = currentTab == MainBottomNavTab.LIBRARY,
            onClick = { onTabSelected(MainBottomNavTab.LIBRARY) },
            modifier = Modifier.weight(1f)
        )

        NexusNavItem(
            label = "Moments",
            icon = Icons.Rounded.AutoAwesome,
            isSelected = currentTab == MainBottomNavTab.MOMENTS,
            onClick = { onTabSelected(MainBottomNavTab.MOMENTS) },
            modifier = Modifier.weight(1f)
        )

        NexusNavItem(
            label = "Settings",
            icon = Icons.Rounded.Settings,
            isSelected = currentTab == MainBottomNavTab.SETTINGS,
            onClick = { onTabSelected(MainBottomNavTab.SETTINGS) },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun NexusNavItem(
    label: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1.0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "nexus_nav_scale"
    )

    val indicatorWidth by animateDpAsState(
        targetValue = if (isSelected) 22.dp else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "nexus_nav_indicator_width"
    )

    Column(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Signature Royal Purple top indicator bar
        Box(
            modifier = Modifier
                .width(indicatorWidth)
                .height(2.5.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(NexusRoyalPurple)
        )

        Spacer(modifier = Modifier.height(4.dp))

        // Distinctive Active Indicator Pill / Background
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(if (isSelected) NexusRoyalPurple.copy(alpha = 0.22f) else Color.Transparent)
                .padding(horizontal = 14.dp, vertical = 3.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isSelected) NexusRoyalPurple else NexusSecondaryText,
                modifier = Modifier.size(22.dp)
            )
        }

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = if (isSelected) NexusSoftLavender else NexusSecondaryText,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 10.sp
            )
        )
    }
}
