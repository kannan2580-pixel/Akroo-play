package com.akroo.play.data.model

import com.akroo.play.player.AspectRatioMode

/**
 * Encapsulates per-video customized viewing preferences for AKROO SMART PLAY.
 * Remembers playback speed, audio amplification level (Audio DNA), aspect ratio,
 * subtitle preferences, and exact resume position.
 */
data class VideoSmartPreferences(
    val videoId: Long,
    val videoUri: String,
    val videoTitle: String = "",
    val playbackSpeed: Float = 1.0f,
    val volumeFraction: Float = 1.0f, // 0.0f to 2.0f (1.0f = 100%, 1.25f = 125%)
    val volumeBoostGainMb: Int = 0,   // 0 to 1500 mB
    val isVolumeBoostEnabled: Boolean = false,
    val isSubtitleEnabled: Boolean = false,
    val subtitleOffsetMs: Long = 0L,
    val preferredAudioTrackLanguage: String? = null,
    val preferredAudioTrackLabel: String? = null,
    val aspectRatioMode: AspectRatioMode = AspectRatioMode.FIT,
    val lastPositionMs: Long = 0L,
    val durationMs: Long = 0L,
    val watchCount: Int = 1,
    val lastUpdated: Long = System.currentTimeMillis()
) {
    val formattedPosition: String
        get() = VideoItem.formatDuration(lastPositionMs)

    val formattedDuration: String
        get() = VideoItem.formatDuration(durationMs)

    val volumePercentage: Int
        get() = (volumeFraction * 100).toInt()

    val hasCustomizedPreferences: Boolean
        get() = playbackSpeed != 1.0f ||
                volumeFraction > 1.0f ||
                isVolumeBoostEnabled ||
                aspectRatioMode != AspectRatioMode.FIT ||
                isSubtitleEnabled ||
                subtitleOffsetMs != 0L ||
                !preferredAudioTrackLanguage.isNullOrBlank()

    fun summary(): String {
        val parts = mutableListOf<String>()
        if (playbackSpeed != 1.0f) parts.add("${playbackSpeed}x Speed")
        if (volumeFraction > 1.0f) parts.add("${(volumeFraction * 100).toInt()}% Vol")
        if (aspectRatioMode != AspectRatioMode.FIT) parts.add(aspectRatioMode.displayName)
        if (isSubtitleEnabled) {
            val subDesc = if (subtitleOffsetMs != 0L) "Subs (${subtitleOffsetMs}ms)" else "Subtitles"
            parts.add(subDesc)
        }
        return if (parts.isNotEmpty()) parts.joinToString(" • ") else "Default Settings"
    }
}
