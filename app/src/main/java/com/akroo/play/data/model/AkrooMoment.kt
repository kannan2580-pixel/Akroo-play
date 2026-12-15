package com.akroo.play.data.model

import java.util.UUID

/**
 * Represents a saved scene/timestamp within a video.
 * Tagline: "Save the Scene. Relive the Moment."
 */
data class AkrooMoment(
    val id: String = UUID.randomUUID().toString(),
    val videoId: Long,
    val videoUri: String,
    val videoTitle: String,
    val momentName: String,
    val positionMs: Long,
    val durationMs: Long,
    val createdAt: Long = System.currentTimeMillis(),
    val category: String? = null,
    val thumbnailPath: String? = null
) {
    val formattedPosition: String
        get() = VideoItem.formatDuration(positionMs)

    val formattedDuration: String
        get() = VideoItem.formatDuration(durationMs)

    val isFavorite: Boolean
        get() = category != null && (category.equals("Favourite", ignoreCase = true) || category.equals("Favorite", ignoreCase = true))
}
