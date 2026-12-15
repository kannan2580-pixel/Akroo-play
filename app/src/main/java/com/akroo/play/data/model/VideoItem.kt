package com.akroo.play.data.model

import android.net.Uri
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

data class VideoItem(
    val id: Long,
    val uri: Uri,
    val title: String,
    val displayName: String,
    val durationMs: Long,
    val sizeBytes: Long,
    val path: String,
    val dateAddedMs: Long,
    val dateModifiedMs: Long,
    val folderName: String,
    val bucketId: String,
    val width: Int,
    val height: Int,
    val resolution: String,
    val isFavorite: Boolean = false
) {
    val formattedDuration: String
        get() = formatDuration(durationMs)

    val formattedSize: String
        get() = formatFileSize(sizeBytes)

    val formattedDate: String
        get() {
            val date = if (dateModifiedMs > 0) Date(dateModifiedMs) else Date(dateAddedMs)
            return SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(date)
        }

    val displayResolution: String
        get() {
            return if (width > 0 && height > 0) {
                "${width}x${height}"
            } else if (resolution.isNotBlank()) {
                resolution
            } else {
                "Video"
            }
        }

    companion object {
        fun formatDuration(ms: Long): String {
            if (ms <= 0) return "00:00"
            val hours = TimeUnit.MILLISECONDS.toHours(ms)
            val minutes = TimeUnit.MILLISECONDS.toMinutes(ms) % 60
            val seconds = TimeUnit.MILLISECONDS.toSeconds(ms) % 60
            return if (hours > 0) {
                String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
            } else {
                String.format(Locale.US, "%02d:%02d", minutes, seconds)
            }
        }

        fun formatFileSize(bytes: Long): String {
            if (bytes <= 0) return "0 B"
            val kb = bytes / 1024.0
            val mb = kb / 1024.0
            val gb = mb / 1024.0
            return when {
                gb >= 1.0 -> String.format(Locale.US, "%.1f GB", gb)
                mb >= 1.0 -> String.format(Locale.US, "%.1f MB", mb)
                kb >= 1.0 -> String.format(Locale.US, "%.1f KB", kb)
                else -> "$bytes B"
            }
        }
    }
}
