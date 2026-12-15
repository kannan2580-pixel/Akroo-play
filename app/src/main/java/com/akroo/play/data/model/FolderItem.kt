package com.akroo.play.data.model

import android.net.Uri

data class FolderItem(
    val bucketId: String,
    val name: String,
    val path: String,
    val videoCount: Int,
    val totalDurationMs: Long,
    val firstVideoUri: Uri? = null
) {
    val formattedDuration: String
        get() = VideoItem.formatDuration(totalDurationMs)
}
