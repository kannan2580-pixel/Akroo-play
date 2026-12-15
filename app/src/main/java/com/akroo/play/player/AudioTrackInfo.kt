package com.akroo.play.player

data class AudioTrackInfo(
    val groupIndex: Int,
    val trackIndex: Int,
    val label: String,
    val language: String?,
    val channelCount: Int,
    val sampleRate: Int,
    val mimeType: String?,
    val isSelected: Boolean
) {
    val displayTitle: String
        get() {
            val langName = language?.takeIf { it.isNotBlank() && it != "und" }?.let {
                try {
                    java.util.Locale(it).displayLanguage.takeIf { d -> d.isNotBlank() } ?: it
                } catch (_: Exception) {
                    it
                }
            }
            val mainLabel = label.takeIf { it.isNotBlank() } ?: langName ?: "Audio Track ${trackIndex + 1}"
            val details = buildList {
                if (langName != null && label.isNotBlank() && !label.contains(langName, ignoreCase = true)) {
                    add(langName)
                }
                when (channelCount) {
                    1 -> add("Mono")
                    2 -> add("Stereo")
                    6 -> add("5.1 Surround")
                    8 -> add("7.1 Surround")
                    in 3..5 -> add("${channelCount}ch")
                }
                mimeType?.substringAfter("audio/")?.uppercase()?.let { add(it) }
            }.joinToString(", ")

            return if (details.isNotBlank()) "$mainLabel ($details)" else mainLabel
        }
}
