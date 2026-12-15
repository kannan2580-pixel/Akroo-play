package com.akroo.play.data.model

import android.net.Uri

data class PlaybackHistoryItem(
    val videoId: Long,
    val uriString: String,
    val title: String,
    val lastPositionMs: Long,
    val durationMs: Long,
    val timestamp: Long,
    val folderName: String
) {
    val uri: Uri
        get() = Uri.parse(uriString)

    val progressFraction: Float
        get() {
            if (durationMs <= 0) return 0f
            return (lastPositionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
        }

    val formattedRemainingTime: String
        get() {
            val remaining = (durationMs - lastPositionMs).coerceAtLeast(0)
            return "${VideoItem.formatDuration(remaining)} left"
        }
}
