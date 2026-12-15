package com.akroo.play.ui.components

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.akroo.play.data.model.AkrooMoment
import com.akroo.play.media.ThumbnailLoader
import com.akroo.play.ui.theme.NexusAmoledBlack
import com.akroo.play.ui.theme.NexusBorder
import com.akroo.play.ui.theme.NexusElevatedSurface
import com.akroo.play.ui.theme.NexusSoftLavender

/**
 * AKROO NEXUS MomentThumbnailView
 * Renders the high-definition captured frame for a saved scene with
 * floating timestamp badge and moment indicator.
 */
@Composable
fun MomentThumbnailView(
    moment: AkrooMoment,
    contentDescription: String?,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var bitmap by remember(moment.id, moment.thumbnailPath) { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(moment.id, moment.thumbnailPath, moment.videoUri) {
        val uri = try {
            Uri.parse(moment.videoUri)
        } catch (_: Exception) {
            null
        }
        bitmap = ThumbnailLoader.loadMomentThumbnail(
            context = context,
            thumbnailPath = moment.thumbnailPath,
            fallbackUri = uri
        )
    }

    Box(
        modifier = modifier
            .aspectRatio(16f / 9f)
            .background(NexusElevatedSurface),
        contentAlignment = Alignment.Center
    ) {
        val currentBitmap = bitmap
        if (currentBitmap != null) {
            Image(
                bitmap = currentBitmap.asImageBitmap(),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            // Branded placeholder when frame is decoding or unavailable
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(NexusElevatedSurface)
                    .border(1.dp, NexusBorder),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = NexusSoftLavender.copy(alpha = 0.7f),
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        // Moment Timestamp Badge at bottom-end
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(8.dp)
                .background(
                    NexusAmoledBlack.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(6.dp)
                )
                .padding(horizontal = 7.dp, vertical = 2.5.dp)
        ) {
            Text(
                text = moment.formattedPosition,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    letterSpacing = 0.3.sp
                )
            )
        }

        // Top-start Category or Moment Pill
        val tagText = if (!moment.category.isNullOrBlank()) {
            moment.category.replaceFirstChar { it.uppercase() }
        } else {
            "✦ MOMENT"
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(8.dp)
                .background(
                    NexusElevatedSurface.copy(alpha = 0.9f),
                    shape = RoundedCornerShape(6.dp)
                )
                .border(1.dp, NexusBorder, RoundedCornerShape(6.dp))
                .padding(horizontal = 6.dp, vertical = 2.5.dp)
        ) {
            Text(
                text = tagText,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = NexusSoftLavender,
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp,
                    letterSpacing = 0.3.sp
                )
            )
        }
    }
}
