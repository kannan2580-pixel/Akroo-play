package com.akroo.play.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.akroo.play.data.model.PlaybackHistoryItem
import com.akroo.play.data.model.VideoItem
import com.akroo.play.data.model.ViewMode
import com.akroo.play.navigation.LibraryCategory
import com.akroo.play.ui.theme.NexusAmoledBlack
import com.akroo.play.ui.theme.NexusBorder
import com.akroo.play.ui.theme.NexusBorderSubtle
import com.akroo.play.ui.theme.NexusDeepSurface
import com.akroo.play.ui.theme.NexusElevatedSurface
import com.akroo.play.ui.theme.NexusPrimaryText
import com.akroo.play.ui.theme.NexusRoyalPurple
import com.akroo.play.ui.theme.NexusSecondaryText
import com.akroo.play.ui.theme.NexusSoftLavender

/**
 * AKROO NEXUS Library Header
 * Custom brand wordmark "AKROO LIBRARY", dynamic video count badge,
 * view mode toggle (Grid/List), sort action, and search button.
 */
@Composable
fun NexusLibraryHeader(
    totalVideosCount: Int,
    viewMode: ViewMode,
    isCategoryWithViewToggle: Boolean,
    onToggleViewMode: () -> Unit,
    onSortClick: () -> Unit,
    onSearchClick: () -> Unit,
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
        // Brand Title & Count Badge
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "AKROO",
                style = MaterialTheme.typography.titleLarge.copy(
                    color = NexusPrimaryText,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.2.sp,
                    fontSize = 20.sp
                )
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "LIBRARY",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = NexusSoftLavender,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.5.sp,
                    fontSize = 14.sp
                )
            )

            if (totalVideosCount > 0) {
                Spacer(modifier = Modifier.width(10.dp))
                Box(
                    modifier = Modifier
                        .background(
                            color = NexusElevatedSurface,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .border(1.dp, NexusBorder, RoundedCornerShape(12.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "$totalVideosCount ${if (totalVideosCount == 1) "Video" else "Videos"}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = NexusSecondaryText,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }
        }

        // Actions: View Toggle, Sort, Search
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (isCategoryWithViewToggle) {
                // View Mode Toggle (Grid/List)
                IconButton(
                    onClick = onToggleViewMode,
                    modifier = Modifier.size(38.dp)
                ) {
                    Icon(
                        imageVector = if (viewMode == ViewMode.GRID) Icons.AutoMirrored.Filled.List else Icons.Rounded.GridView,
                        contentDescription = "Toggle Grid/List View",
                        tint = NexusSoftLavender,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Sort Action
                IconButton(
                    onClick = onSortClick,
                    modifier = Modifier.size(38.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Sort,
                        contentDescription = "Sort Videos",
                        tint = NexusSoftLavender,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Search Action
            IconButton(
                onClick = onSearchClick,
                modifier = Modifier.size(38.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Search Library",
                    tint = NexusPrimaryText,
                    modifier = Modifier.size(21.dp)
                )
            }
        }
    }
}

/**
 * AKROO NEXUS Library Category Filter Tabs
 * Smooth, pill-based category selector showing real counts for all categories.
 */
@Composable
fun NexusLibraryCategoryTabs(
    categories: Array<LibraryCategory>,
    currentCategory: LibraryCategory,
    counts: Map<LibraryCategory, Int>,
    onCategorySelect: (LibraryCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(categories) { category ->
            val isSelected = currentCategory == category
            val count = counts[category] ?: 0

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isSelected) NexusRoyalPurple else NexusDeepSurface)
                    .border(
                        width = 1.dp,
                        color = if (isSelected) NexusRoyalPurple else NexusBorder,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable { onCategorySelect(category) }
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = category.title,
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = if (isSelected) Color.White else NexusSecondaryText,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 13.sp
                        )
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "($count)",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (isSelected) Color.White.copy(alpha = 0.85f) else NexusSecondaryText.copy(alpha = 0.7f),
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.5.sp
                        )
                    )
                }
            }
        }
    }
}

/**
 * AKROO NEXUS Recently Played Item
 * Displays recently watched video with real thumbnail, duration badge,
 * progress bar indicator reflecting resume position, remaining time, and quick actions.
 */
@Composable
fun NexusRecentlyPlayedItem(
    historyItem: PlaybackHistoryItem,
    displayVideo: VideoItem,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onOptionsClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.98f else 1.0f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "nexus_recently_played_scale"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = NexusDeepSurface
        ),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = SolidColor(NexusBorder)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Thumbnail container with duration badge and progress bar
            Box(
                modifier = Modifier
                    .width(120.dp)
                    .clip(RoundedCornerShape(10.dp))
            ) {
                VideoThumbnailView(
                    uri = displayVideo.uri,
                    contentDescription = displayVideo.title,
                    modifier = Modifier.fillMaxWidth()
                )

                // Duration Badge
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(5.dp)
                        .background(
                            NexusAmoledBlack.copy(alpha = 0.85f),
                            shape = RoundedCornerShape(5.dp)
                        )
                        .padding(horizontal = 5.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = displayVideo.formattedDuration,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        )
                    )
                }

                // Progress Bar Indicator at bottom edge
                if (historyItem.progressFraction > 0f) {
                    LinearProgressIndicator(
                        progress = { historyItem.progressFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .align(Alignment.BottomCenter),
                        color = NexusRoyalPurple,
                        trackColor = NexusAmoledBlack.copy(alpha = 0.6f)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Metadata Column
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = displayVideo.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = NexusPrimaryText,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Folder,
                        contentDescription = null,
                        tint = NexusSecondaryText.copy(alpha = 0.7f),
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = displayVideo.folderName,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = NexusSecondaryText,
                            fontSize = 12.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(3.dp))

                // Last played / remaining time indicator
                Text(
                    text = if (historyItem.progressFraction > 0f) {
                        "${historyItem.formattedRemainingTime} • Resume watching"
                    } else {
                        "Watched recently"
                    },
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = if (historyItem.progressFraction > 0f) NexusSoftLavender else NexusSecondaryText.copy(alpha = 0.75f),
                        fontSize = 11.sp,
                        fontWeight = if (historyItem.progressFraction > 0f) FontWeight.Medium else FontWeight.Normal
                    ),
                    maxLines = 1
                )
            }

            // Quick Actions
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = if (displayVideo.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = if (displayVideo.isFavorite) "Remove Favorite" else "Add Favorite",
                        tint = if (displayVideo.isFavorite) NexusRoyalPurple else NexusSecondaryText,
                        modifier = Modifier.size(19.dp)
                    )
                }

                if (onOptionsClick != null) {
                    IconButton(
                        onClick = onOptionsClick,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = "Options",
                            tint = NexusSecondaryText,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }
    }
}
