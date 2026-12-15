package com.akroo.play.data.model

enum class MomentCategory(val displayName: String) {
    FAVOURITE("Favourite"),
    ACTION("Action"),
    COMEDY("Comedy"),
    EMOTIONAL("Emotional"),
    OTHER("Other");

    companion object {
        fun fromDisplayName(name: String?): MomentCategory? {
            if (name == null) return null
            return entries.firstOrNull { it.displayName.equals(name, ignoreCase = true) || it.name.equals(name, ignoreCase = true) }
        }
    }
}
