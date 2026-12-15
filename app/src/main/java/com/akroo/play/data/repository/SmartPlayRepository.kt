package com.akroo.play.data.repository

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.akroo.play.data.model.VideoItem
import com.akroo.play.data.model.VideoSmartPreferences
import com.akroo.play.player.AspectRatioMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

/**
 * Repository managing AKROO SMART PLAY per-video memory,
 * Audio DNA amplification levels, preferred speeds, aspect ratios,
 * and smart playback history.
 */
class SmartPlayRepository(private val context: Context) {

    companion object {
        private const val TAG = "SmartPlayRepository"
        private const val PREFS_NAME = "akroo_smart_play_prefs"
        private const val KEY_SMART_PLAY_ENABLED = "key_smart_play_enabled"
        private const val KEY_REMEMBER_PREFS_ENABLED = "key_remember_prefs_enabled"
        private const val KEY_SMART_RESUME_ENABLED = "key_smart_resume_enabled"
        private const val KEY_PREFERENCES_JSON = "key_preferences_json"
    }

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    private val _isSmartPlayEnabledFlow = MutableStateFlow(
        prefs.getBoolean(KEY_SMART_PLAY_ENABLED, true)
    )
    val isSmartPlayEnabledFlow: StateFlow<Boolean> = _isSmartPlayEnabledFlow.asStateFlow()

    private val _isRememberPreferencesEnabledFlow = MutableStateFlow(
        prefs.getBoolean(KEY_REMEMBER_PREFS_ENABLED, true)
    )
    val isRememberPreferencesEnabledFlow: StateFlow<Boolean> = _isRememberPreferencesEnabledFlow.asStateFlow()

    private val _isSmartResumeEnabledFlow = MutableStateFlow(
        prefs.getBoolean(KEY_SMART_RESUME_ENABLED, true)
    )
    val isSmartResumeEnabledFlow: StateFlow<Boolean> = _isSmartResumeEnabledFlow.asStateFlow()

    private val _preferencesMapFlow = MutableStateFlow<Map<Long, VideoSmartPreferences>>(loadPreferencesMap())
    val preferencesMapFlow: StateFlow<Map<Long, VideoSmartPreferences>> = _preferencesMapFlow.asStateFlow()

    var isSmartPlayEnabled: Boolean
        get() = _isSmartPlayEnabledFlow.value
        set(value) {
            prefs.edit().putBoolean(KEY_SMART_PLAY_ENABLED, value).apply()
            _isSmartPlayEnabledFlow.value = value
        }

    var isRememberPreferencesEnabled: Boolean
        get() = _isRememberPreferencesEnabledFlow.value
        set(value) {
            prefs.edit().putBoolean(KEY_REMEMBER_PREFS_ENABLED, value).apply()
            _isRememberPreferencesEnabledFlow.value = value
        }

    var isSmartResumeEnabled: Boolean
        get() = _isSmartResumeEnabledFlow.value
        set(value) {
            prefs.edit().putBoolean(KEY_SMART_RESUME_ENABLED, value).apply()
            _isSmartResumeEnabledFlow.value = value
        }

    fun getPreferences(videoId: Long, uriString: String? = null): VideoSmartPreferences? {
        val map = _preferencesMapFlow.value
        if (videoId != 0L) {
            map[videoId]?.let { return it }
        }
        if (!uriString.isNullOrBlank()) {
            return map.values.firstOrNull { it.videoUri == uriString }
        }
        return null
    }

    fun getPreferencesForVideo(videoId: Long): VideoSmartPreferences? = getPreferences(videoId)

    fun getSavedVideosCount(): Int = _preferencesMapFlow.value.size

    fun updateSmartMemory(
        video: VideoItem,
        positionMs: Long,
        durationMs: Long,
        speed: Float,
        volumeFraction: Float,
        isVolumeBoostEnabled: Boolean,
        volumeBoostGainMb: Int,
        isSubtitleEnabled: Boolean,
        subtitleOffsetMs: Long,
        audioLang: String?,
        audioLabel: String?,
        aspectRatio: AspectRatioMode
    ) {
        if (!isSmartPlayEnabled) return

        val currentMap = _preferencesMapFlow.value.toMutableMap()
        val existing = currentMap[video.id]

        // If played almost to the end (>95%), reset saved position to 0 so next watch starts fresh
        val isFinished = durationMs > 0 && (positionMs.toFloat() / durationMs.toFloat() > 0.95f || positionMs >= durationMs - 3000L)
        val targetPosition = if (isFinished) 0L else positionMs.coerceAtLeast(0L)

        val updatedItem = VideoSmartPreferences(
            videoId = video.id,
            videoUri = video.uri.toString(),
            videoTitle = video.title,
            playbackSpeed = if (isRememberPreferencesEnabled) speed else 1.0f,
            volumeFraction = if (isRememberPreferencesEnabled) volumeFraction else 1.0f,
            volumeBoostGainMb = if (isRememberPreferencesEnabled) volumeBoostGainMb else 0,
            isVolumeBoostEnabled = if (isRememberPreferencesEnabled) isVolumeBoostEnabled else false,
            isSubtitleEnabled = if (isRememberPreferencesEnabled) isSubtitleEnabled else false,
            subtitleOffsetMs = if (isRememberPreferencesEnabled) subtitleOffsetMs else 0L,
            preferredAudioTrackLanguage = if (isRememberPreferencesEnabled) audioLang else null,
            preferredAudioTrackLabel = if (isRememberPreferencesEnabled) audioLabel else null,
            aspectRatioMode = if (isRememberPreferencesEnabled) aspectRatio else AspectRatioMode.FIT,
            lastPositionMs = if (isSmartResumeEnabled) targetPosition else 0L,
            durationMs = if (durationMs > 0) durationMs else video.durationMs,
            watchCount = (existing?.watchCount ?: 0) + 1,
            lastUpdated = System.currentTimeMillis()
        )

        currentMap[video.id] = updatedItem
        persistPreferencesMap(currentMap)
        _preferencesMapFlow.value = currentMap
    }

    fun resetPreferencesForVideo(videoId: Long) {
        val currentMap = _preferencesMapFlow.value.toMutableMap()
        currentMap.remove(videoId)
        persistPreferencesMap(currentMap)
        _preferencesMapFlow.value = currentMap
    }

    fun clearAllSmartPlayMemory() {
        val empty = emptyMap<Long, VideoSmartPreferences>()
        persistPreferencesMap(empty)
        _preferencesMapFlow.value = empty
    }

    fun getFrequentlyUsedSpeed(): Float? {
        val map = _preferencesMapFlow.value
        val speeds = map.values.map { it.playbackSpeed }.filter { it != 1.0f }
        if (speeds.size < 2) return null
        val grouped = speeds.groupingBy { it }.eachCount()
        return grouped.maxByOrNull { it.value }?.key
    }

    fun getAudioDnaCount(): Int {
        return _preferencesMapFlow.value.values.count { it.hasCustomizedPreferences }
    }

    fun getRecentlyUsedSubtitlePreference(): Pair<Boolean, Long>? {
        val map = _preferencesMapFlow.value
        val itemsWithSubs = map.values.filter { it.isSubtitleEnabled || it.subtitleOffsetMs != 0L }
            .sortedByDescending { it.lastUpdated }
        val mostRecent = itemsWithSubs.firstOrNull() ?: return null
        return Pair(mostRecent.isSubtitleEnabled, mostRecent.subtitleOffsetMs)
    }

    fun getRecentCustomizedPreferences(): List<VideoSmartPreferences> {
        return _preferencesMapFlow.value.values
            .filter { it.hasCustomizedPreferences }
            .sortedByDescending { it.lastUpdated }
            .take(6)
    }

    private fun loadPreferencesMap(): Map<Long, VideoSmartPreferences> {
        val jsonStr = prefs.getString(KEY_PREFERENCES_JSON, null) ?: return emptyMap()
        return try {
            val array = JSONArray(jsonStr)
            val map = mutableMapOf<Long, VideoSmartPreferences>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val id = obj.optLong("videoId", 0L)
                val aspectName = obj.optString("aspectRatioMode", AspectRatioMode.FIT.name)
                val mode = try {
                    AspectRatioMode.valueOf(aspectName)
                } catch (_: Exception) {
                    AspectRatioMode.FIT
                }

                val item = VideoSmartPreferences(
                    videoId = id,
                    videoUri = obj.optString("videoUri", ""),
                    videoTitle = obj.optString("videoTitle", ""),
                    playbackSpeed = obj.optDouble("playbackSpeed", 1.0).toFloat(),
                    volumeFraction = obj.optDouble("volumeFraction", 1.0).toFloat(),
                    volumeBoostGainMb = obj.optInt("volumeBoostGainMb", 0),
                    isVolumeBoostEnabled = obj.optBoolean("isVolumeBoostEnabled", false),
                    isSubtitleEnabled = obj.optBoolean("isSubtitleEnabled", false),
                    subtitleOffsetMs = obj.optLong("subtitleOffsetMs", 0L),
                    preferredAudioTrackLanguage = obj.optString("preferredAudioTrackLanguage").takeIf { !it.isNullOrBlank() && it != "null" },
                    preferredAudioTrackLabel = obj.optString("preferredAudioTrackLabel").takeIf { !it.isNullOrBlank() && it != "null" },
                    aspectRatioMode = mode,
                    lastPositionMs = obj.optLong("lastPositionMs", 0L),
                    durationMs = obj.optLong("durationMs", 0L),
                    watchCount = obj.optInt("watchCount", 1),
                    lastUpdated = obj.optLong("lastUpdated", System.currentTimeMillis())
                )
                if (id != 0L) {
                    map[id] = item
                }
            }
            map
        } catch (e: Exception) {
            Log.e(TAG, "Error loading smart preferences: ${e.message}")
            emptyMap()
        }
    }

    private fun persistPreferencesMap(map: Map<Long, VideoSmartPreferences>) {
        scope.launch {
            try {
                val array = JSONArray()
                map.values.forEach { item ->
                    val obj = JSONObject().apply {
                        put("videoId", item.videoId)
                        put("videoUri", item.videoUri)
                        put("videoTitle", item.videoTitle)
                        put("playbackSpeed", item.playbackSpeed.toDouble())
                        put("volumeFraction", item.volumeFraction.toDouble())
                        put("volumeBoostGainMb", item.volumeBoostGainMb)
                        put("isVolumeBoostEnabled", item.isVolumeBoostEnabled)
                        put("isSubtitleEnabled", item.isSubtitleEnabled)
                        put("subtitleOffsetMs", item.subtitleOffsetMs)
                        put("preferredAudioTrackLanguage", item.preferredAudioTrackLanguage)
                        put("preferredAudioTrackLabel", item.preferredAudioTrackLabel)
                        put("aspectRatioMode", item.aspectRatioMode.name)
                        put("lastPositionMs", item.lastPositionMs)
                        put("durationMs", item.durationMs)
                        put("watchCount", item.watchCount)
                        put("lastUpdated", item.lastUpdated)
                    }
                    array.put(obj)
                }
                prefs.edit().putString(KEY_PREFERENCES_JSON, array.toString()).apply()
            } catch (e: Exception) {
                Log.e(TAG, "Error saving smart preferences: ${e.message}")
            }
        }
    }
}
