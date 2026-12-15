package com.akroo.play.player

import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.AspectRatioFrameLayout

@OptIn(UnstableApi::class)
enum class AspectRatioMode(
    val displayName: String,
    val resizeMode: Int,
    val zoomScale: Float = 1.0f
) {
    FIT("Fit Screen", AspectRatioFrameLayout.RESIZE_MODE_FIT, 1.0f),
    CROP("Crop", AspectRatioFrameLayout.RESIZE_MODE_ZOOM, 1.0f),
    FILL("Fill", AspectRatioFrameLayout.RESIZE_MODE_FIXED_WIDTH, 1.0f),
    STRETCH("Stretch", AspectRatioFrameLayout.RESIZE_MODE_FILL, 1.0f),
    ORIGINAL("Original Aspect Ratio", AspectRatioFrameLayout.RESIZE_MODE_FIT, 1.0f),
    ZOOM("Zoom", AspectRatioFrameLayout.RESIZE_MODE_ZOOM, 1.2f);

    fun next(): AspectRatioMode {
        val values = entries
        val nextIdx = (ordinal + 1) % values.size
        return values[nextIdx]
    }
}
