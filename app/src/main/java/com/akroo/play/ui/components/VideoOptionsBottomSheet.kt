package com.akroo.play.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.akroo.play.data.model.VideoItem
import com.akroo.play.ui.theme.NexusBorder
import com.akroo.play.ui.theme.NexusBorderSubtle
import com.akroo.play.ui.theme.NexusDeepSurface
import com.akroo.play.ui.theme.NexusElevatedSurface
import com.akroo.play.ui.theme.NexusPrimaryText
import com.akroo.play.ui.theme.NexusRoyalPurple
import com.akroo.play.ui.theme.NexusSecondaryText
import com.akroo.play.ui.theme.NexusSoftLavender
import com.akroo.play.ui.theme.StatusError

/**
 * AKROO NEXUS VideoOptionsBottomSheet
 * Context action menu for video items with elevated option tiles,
 * thumbnail preview header, and verified MediaStore delete flow.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoOptionsBottomSheet(
    video: VideoItem,
    onPlay: () -> Unit,
    onToggleFavorite: () -> Unit,
    onViewDetails: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit,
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
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
        ) {
            // Header with thumbnail & title
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 72.dp, height = 48.dp)
                        .clip(RoundedCornerShape(8.dp))
                ) {
                    VideoThumbnailView(
                        uri = video.uri,
                        contentDescription = video.title,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = video.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = NexusPrimaryText,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "${video.formattedDuration} • ${video.folderName} • ${video.formattedSize}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = NexusSecondaryText,
                            fontSize = 12.sp
                        ),
                        maxLines = 1
                    )
                }
            }

            HorizontalDivider(color = NexusBorder, thickness = 0.5.dp)
            Spacer(modifier = Modifier.height(10.dp))

            // 1. Play
            NexusVideoOptionRow(
                icon = Icons.Rounded.PlayArrow,
                title = "Play Video",
                iconTint = NexusSoftLavender,
                onClick = {
                    onDismiss()
                    onPlay()
                }
            )

            // 2. Favorite Toggle
            NexusVideoOptionRow(
                icon = if (video.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                title = if (video.isFavorite) "Remove from Favorites" else "Add to Favorites",
                iconTint = if (video.isFavorite) NexusRoyalPurple else NexusSoftLavender,
                onClick = {
                    onDismiss()
                    onToggleFavorite()
                }
            )

            // 3. View Details
            NexusVideoOptionRow(
                icon = Icons.Rounded.Info,
                title = "View Details",
                iconTint = NexusSoftLavender,
                onClick = {
                    onDismiss()
                    onViewDetails()
                }
            )

            // 4. Share
            NexusVideoOptionRow(
                icon = Icons.Rounded.Share,
                title = "Share Video",
                iconTint = NexusSoftLavender,
                onClick = {
                    onDismiss()
                    onShare()
                }
            )

            // 5. Delete (Destructive action)
            NexusVideoOptionRow(
                icon = Icons.Rounded.Delete,
                title = "Delete from Device",
                iconTint = StatusError,
                titleColor = StatusError,
                isDestructive = true,
                onClick = {
                    onDismiss()
                    onDelete()
                }
            )
        }
    }
}

@Composable
private fun NexusVideoOptionRow(
    icon: ImageVector,
    title: String,
    iconTint: Color,
    titleColor: Color = NexusPrimaryText,
    isDestructive: Boolean = false,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(
                    if (isDestructive) StatusError.copy(alpha = 0.15f)
                    else NexusElevatedSurface
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge.copy(
                color = titleColor,
                fontWeight = if (isDestructive) FontWeight.SemiBold else FontWeight.Medium,
                fontSize = 14.5.sp
            )
        )
    }
}
