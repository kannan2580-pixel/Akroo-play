package com.akroo.play.player

import android.net.Uri

data class SubtitleTrackInfo(
    val id: String,
    val groupIndex: Int,
    val trackIndex: Int,
    val label: String,
    val language: String?,
    val isExternal: Boolean,
    val uri: Uri? = null,
    val isSelected: Boolean
) {
    val displayTitle: String
        get() {
            if (isExternal) return label
            val langName = language?.takeIf { it.isNotBlank() && it != "und" }?.let {
                try {
                    java.util.Locale(it).displayLanguage.takeIf { d -> d.isNotBlank() } ?: it
                } catch (_: Exception) {
                    it
                }
            }
            val mainLabel = label.takeIf { it.isNotBlank() } ?: langName ?: "Subtitle ${trackIndex + 1}"
            return if (langName != null && label.isNotBlank() && !label.contains(langName, ignoreCase = true)) {
                "$mainLabel ($langName)"
            } else mainLabel
        }
}
