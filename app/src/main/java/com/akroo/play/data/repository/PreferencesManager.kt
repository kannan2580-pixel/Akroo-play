package com.akroo.play.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.akroo.play.data.model.AppTheme
import com.akroo.play.data.model.PlaybackHistoryItem
import com.akroo.play.data.model.SortOption
import com.akroo.play.data.model.ViewMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

class PreferencesManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _favoritesFlow = MutableStateFlow<Set<Long>>(loadFavorites())
    val favoritesFlow: StateFlow<Set<Long>> = _favoritesFlow.asStateFlow()

    private val _historyFlow = MutableStateFlow<List<PlaybackHistoryItem>>(loadHistory())
    val historyFlow: StateFlow<List<PlaybackHistoryItem>> = _historyFlow.asStateFlow()

    private val _sortOptionFlow = MutableStateFlow(loadSortOption())
    val sortOptionFlow: StateFlow<SortOption> = _sortOptionFlow.asStateFlow()

    private val _viewModeFlow = MutableStateFlow(loadViewMode())
    val viewModeFlow: StateFlow<ViewMode> = _viewModeFlow.asStateFlow()

    private val _useTextureViewFlow = MutableStateFlow(loadUseTextureView())
    val useTextureViewFlow: StateFlow<Boolean> = _useTextureViewFlow.asStateFlow()

    private val _volumeBoostEnabledFlow = MutableStateFlow(loadVolumeBoostEnabled())
    val volumeBoostEnabledFlow: StateFlow<Boolean> = _volumeBoostEnabledFlow.asStateFlow()

    private val _volumeBoostGainMbFlow = MutableStateFlow(loadVolumeBoostGainMb())
    val volumeBoostGainMbFlow: StateFlow<Int> = _volumeBoostGainMbFlow.asStateFlow()

    private val _pipEnabledFlow = MutableStateFlow(loadPipEnabled())
    val pipEnabledFlow: StateFlow<Boolean> = _pipEnabledFlow.asStateFlow()

    // Appearance & Layout
    private val _appThemeFlow = MutableStateFlow(loadAppTheme())
    val appThemeFlow: StateFlow<AppTheme> = _appThemeFlow.asStateFlow()

    private val _isAnimationsEnabledFlow = MutableStateFlow(loadAnimationsEnabled())
    val isAnimationsEnabledFlow: StateFlow<Boolean> = _isAnimationsEnabledFlow.asStateFlow()

    private val _isCompactLayoutFlow = MutableStateFlow(loadCompactLayout())
    val isCompactLayoutFlow: StateFlow<Boolean> = _isCompactLayoutFlow.asStateFlow()

    // Playback Settings
    private val _defaultAspectRatioFlow = MutableStateFlow(loadDefaultAspectRatio())
    val defaultAspectRatioFlow: StateFlow<String> = _defaultAspectRatioFlow.asStateFlow()

    private val _controlAutoHideSecondsFlow = MutableStateFlow(loadControlAutoHideSeconds())
    val controlAutoHideSecondsFlow: StateFlow<Int> = _controlAutoHideSecondsFlow.asStateFlow()

    private val _autoRotateOnFullscreenFlow = MutableStateFlow(loadAutoRotateOnFullscreen())
    val autoRotateOnFullscreenFlow: StateFlow<Boolean> = _autoRotateOnFullscreenFlow.asStateFlow()

    private val _isAutoResumeEnabledFlow = MutableStateFlow(loadAutoResumeEnabled())
    val isAutoResumeEnabledFlow: StateFlow<Boolean> = _isAutoResumeEnabledFlow.asStateFlow()

    // Gesture Controls
    private val _areGesturesEnabledFlow = MutableStateFlow(loadGesturesEnabled())
    val areGesturesEnabledFlow: StateFlow<Boolean> = _areGesturesEnabledFlow.asStateFlow()

    private val _isSwipeSeekingEnabledFlow = MutableStateFlow(loadSwipeSeekingEnabled())
    val isSwipeSeekingEnabledFlow: StateFlow<Boolean> = _isSwipeSeekingEnabledFlow.asStateFlow()

    private val _isVolumeGestureEnabledFlow = MutableStateFlow(loadVolumeGestureEnabled())
    val isVolumeGestureEnabledFlow: StateFlow<Boolean> = _isVolumeGestureEnabledFlow.asStateFlow()

    private val _isBrightnessGestureEnabledFlow = MutableStateFlow(loadBrightnessGestureEnabled())
    val isBrightnessGestureEnabledFlow: StateFlow<Boolean> = _isBrightnessGestureEnabledFlow.asStateFlow()

    private val _isDoubleTapSeekEnabledFlow = MutableStateFlow(loadDoubleTapSeekEnabled())
    val isDoubleTapSeekEnabledFlow: StateFlow<Boolean> = _isDoubleTapSeekEnabledFlow.asStateFlow()

    private val _doubleTapSeekSecondsFlow = MutableStateFlow(loadDoubleTapSeekSeconds())
    val doubleTapSeekSecondsFlow: StateFlow<Int> = _doubleTapSeekSecondsFlow.asStateFlow()

    private val _isLongPress2xEnabledFlow = MutableStateFlow(loadLongPress2xEnabled())
    val isLongPress2xEnabledFlow: StateFlow<Boolean> = _isLongPress2xEnabledFlow.asStateFlow()

    // Audio Studio
    private val _isEqualizerEnabledFlow = MutableStateFlow(loadEqualizerEnabled())
    val isEqualizerEnabledFlow: StateFlow<Boolean> = _isEqualizerEnabledFlow.asStateFlow()

    private val _equalizerPresetFlow = MutableStateFlow(loadEqualizerPreset())
    val equalizerPresetFlow: StateFlow<Int> = _equalizerPresetFlow.asStateFlow()

    private val _bassBoostStrengthFlow = MutableStateFlow(loadBassBoostStrength())
    val bassBoostStrengthFlow: StateFlow<Int> = _bassBoostStrengthFlow.asStateFlow()

    private val _virtualizerStrengthFlow = MutableStateFlow(loadVirtualizerStrength())
    val virtualizerStrengthFlow: StateFlow<Int> = _virtualizerStrengthFlow.asStateFlow()

    // Subtitle Studio
    private val _subtitleFontSizeSpFlow = MutableStateFlow(loadSubtitleFontSizeSp())
    val subtitleFontSizeSpFlow: StateFlow<Int> = _subtitleFontSizeSpFlow.asStateFlow()

    private val _subtitleFontColorFlow = MutableStateFlow(loadSubtitleFontColor())
    val subtitleFontColorFlow: StateFlow<String> = _subtitleFontColorFlow.asStateFlow()

    private val _subtitleBackgroundColorFlow = MutableStateFlow(loadSubtitleBackgroundColor())
    val subtitleBackgroundColorFlow: StateFlow<String> = _subtitleBackgroundColorFlow.asStateFlow()

    private val _subtitleBottomPaddingDpFlow = MutableStateFlow(loadSubtitleBottomPaddingDp())
    val subtitleBottomPaddingDpFlow: StateFlow<Int> = _subtitleBottomPaddingDpFlow.asStateFlow()

    private val _defaultSubtitleLanguageFlow = MutableStateFlow(loadDefaultSubtitleLanguage())
    val defaultSubtitleLanguageFlow: StateFlow<String> = _defaultSubtitleLanguageFlow.asStateFlow()

    // Notifications
    private val _isBackgroundNotificationEnabledFlow = MutableStateFlow(loadBackgroundNotificationEnabled())
    val isBackgroundNotificationEnabledFlow: StateFlow<Boolean> = _isBackgroundNotificationEnabledFlow.asStateFlow()

    var defaultSpeed: Float
        get() = prefs.getFloat(KEY_DEFAULT_SPEED, 1.0f)
        set(value) = prefs.edit().putFloat(KEY_DEFAULT_SPEED, value).apply()

    var isAutoPlayNextEnabled: Boolean
        get() = prefs.getBoolean(KEY_AUTO_PLAY_NEXT, true)
        set(value) = prefs.edit().putBoolean(KEY_AUTO_PLAY_NEXT, value).apply()

    var areGesturesEnabled: Boolean
        get() = prefs.getBoolean(KEY_GESTURES_ENABLED, true)
        set(value) {
            prefs.edit().putBoolean(KEY_GESTURES_ENABLED, value).apply()
            _areGesturesEnabledFlow.value = value
        }

    var isHistoryEnabled: Boolean
        get() = prefs.getBoolean(KEY_HISTORY_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_HISTORY_ENABLED, value).apply()

    var useTextureView: Boolean
        get() = prefs.getBoolean(KEY_USE_TEXTURE_VIEW, false)
        set(value) {
            prefs.edit().putBoolean(KEY_USE_TEXTURE_VIEW, value).apply()
            _useTextureViewFlow.value = value
        }

    var isVolumeBoostEnabled: Boolean
        get() = prefs.getBoolean(KEY_VOLUME_BOOST_ENABLED, false)
        set(value) {
            prefs.edit().putBoolean(KEY_VOLUME_BOOST_ENABLED, value).apply()
            _volumeBoostEnabledFlow.value = value
        }

    var volumeBoostGainMb: Int
        get() = prefs.getInt(KEY_VOLUME_BOOST_GAIN_MB, 500)
        set(value) {
            val clamped = value.coerceIn(0, 1500)
            prefs.edit().putInt(KEY_VOLUME_BOOST_GAIN_MB, clamped).apply()
            _volumeBoostGainMbFlow.value = clamped
        }

    var isPipEnabled: Boolean
        get() = prefs.getBoolean(KEY_PIP_ENABLED, true)
        set(value) {
            prefs.edit().putBoolean(KEY_PIP_ENABLED, value).apply()
            _pipEnabledFlow.value = value
        }

    private fun loadUseTextureView(): Boolean = prefs.getBoolean(KEY_USE_TEXTURE_VIEW, false)
    private fun loadVolumeBoostEnabled(): Boolean = prefs.getBoolean(KEY_VOLUME_BOOST_ENABLED, false)
    private fun loadVolumeBoostGainMb(): Int = prefs.getInt(KEY_VOLUME_BOOST_GAIN_MB, 500)
    private fun loadPipEnabled(): Boolean = prefs.getBoolean(KEY_PIP_ENABLED, true)

    // Loaders for new settings
    private fun loadAppTheme(): AppTheme {
        val id = prefs.getString(KEY_APP_THEME, AppTheme.AMOLED_BLACK.id)
        return AppTheme.values().firstOrNull { it.id == id } ?: AppTheme.AMOLED_BLACK
    }
    private fun loadAnimationsEnabled(): Boolean = prefs.getBoolean(KEY_ANIMATIONS_ENABLED, true)
    private fun loadCompactLayout(): Boolean = prefs.getBoolean(KEY_COMPACT_LAYOUT, false)
    private fun loadDefaultAspectRatio(): String = prefs.getString(KEY_DEFAULT_ASPECT_RATIO, "FIT") ?: "FIT"
    private fun loadControlAutoHideSeconds(): Int = prefs.getInt(KEY_CONTROL_AUTO_HIDE_SECONDS, 3)
    private fun loadAutoRotateOnFullscreen(): Boolean = prefs.getBoolean(KEY_AUTO_ROTATE_FULLSCREEN, true)
    private fun loadAutoResumeEnabled(): Boolean = prefs.getBoolean(KEY_AUTO_RESUME_ENABLED, true)
    private fun loadGesturesEnabled(): Boolean = prefs.getBoolean(KEY_GESTURES_ENABLED, true)
    private fun loadSwipeSeekingEnabled(): Boolean = prefs.getBoolean(KEY_SWIPE_SEEKING, true)
    private fun loadVolumeGestureEnabled(): Boolean = prefs.getBoolean(KEY_VOLUME_GESTURE, true)
    private fun loadBrightnessGestureEnabled(): Boolean = prefs.getBoolean(KEY_BRIGHTNESS_GESTURE, true)
    private fun loadDoubleTapSeekEnabled(): Boolean = prefs.getBoolean(KEY_DOUBLE_TAP_SEEK, true)
    private fun loadDoubleTapSeekSeconds(): Int = prefs.getInt(KEY_DOUBLE_TAP_SECONDS, 10)
    private fun loadLongPress2xEnabled(): Boolean = prefs.getBoolean(KEY_LONG_PRESS_2X, true)
    private fun loadEqualizerEnabled(): Boolean = prefs.getBoolean(KEY_EQUALIZER_ENABLED, false)
    private fun loadEqualizerPreset(): Int = prefs.getInt(KEY_EQUALIZER_PRESET, -1)
    private fun loadBassBoostStrength(): Int = prefs.getInt(KEY_BASS_BOOST_STRENGTH, 0)
    private fun loadVirtualizerStrength(): Int = prefs.getInt(KEY_VIRTUALIZER_STRENGTH, 0)
    private fun loadSubtitleFontSizeSp(): Int = prefs.getInt(KEY_SUBTITLE_FONT_SIZE_SP, 18)
    private fun loadSubtitleFontColor(): String = prefs.getString(KEY_SUBTITLE_FONT_COLOR, "#FFFFFF") ?: "#FFFFFF"
    private fun loadSubtitleBackgroundColor(): String = prefs.getString(KEY_SUBTITLE_BG_COLOR, "#80000000") ?: "#80000000"
    private fun loadSubtitleBottomPaddingDp(): Int = prefs.getInt(KEY_SUBTITLE_BOTTOM_PADDING_DP, 16)
    private fun loadDefaultSubtitleLanguage(): String = prefs.getString(KEY_DEFAULT_SUBTITLE_LANG, "All / System") ?: "All / System"
    private fun loadBackgroundNotificationEnabled(): Boolean = prefs.getBoolean(KEY_BACKGROUND_NOTIFICATION, true)

    // Setters for new settings
    fun setAppTheme(theme: AppTheme) {
        prefs.edit().putString(KEY_APP_THEME, theme.id).apply()
        _appThemeFlow.value = theme
    }

    fun setAnimationsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_ANIMATIONS_ENABLED, enabled).apply()
        _isAnimationsEnabledFlow.value = enabled
    }

    fun setCompactLayout(compact: Boolean) {
        prefs.edit().putBoolean(KEY_COMPACT_LAYOUT, compact).apply()
        _isCompactLayoutFlow.value = compact
    }

    fun setDefaultAspectRatio(ratio: String) {
        prefs.edit().putString(KEY_DEFAULT_ASPECT_RATIO, ratio).apply()
        _defaultAspectRatioFlow.value = ratio
    }

    fun setControlAutoHideSeconds(seconds: Int) {
        prefs.edit().putInt(KEY_CONTROL_AUTO_HIDE_SECONDS, seconds).apply()
        _controlAutoHideSecondsFlow.value = seconds
    }

    fun setAutoRotateOnFullscreen(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_ROTATE_FULLSCREEN, enabled).apply()
        _autoRotateOnFullscreenFlow.value = enabled
    }

    fun setAutoResumeEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_RESUME_ENABLED, enabled).apply()
        _isAutoResumeEnabledFlow.value = enabled
    }

    fun setSwipeSeekingEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SWIPE_SEEKING, enabled).apply()
        _isSwipeSeekingEnabledFlow.value = enabled
    }

    fun setVolumeGestureEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_VOLUME_GESTURE, enabled).apply()
        _isVolumeGestureEnabledFlow.value = enabled
    }

    fun setBrightnessGestureEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_BRIGHTNESS_GESTURE, enabled).apply()
        _isBrightnessGestureEnabledFlow.value = enabled
    }

    fun setDoubleTapSeekEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DOUBLE_TAP_SEEK, enabled).apply()
        _isDoubleTapSeekEnabledFlow.value = enabled
    }

    fun setDoubleTapSeekSeconds(seconds: Int) {
        prefs.edit().putInt(KEY_DOUBLE_TAP_SECONDS, seconds).apply()
        _doubleTapSeekSecondsFlow.value = seconds
    }

    fun setLongPress2xEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_LONG_PRESS_2X, enabled).apply()
        _isLongPress2xEnabledFlow.value = enabled
    }

    fun setEqualizerEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_EQUALIZER_ENABLED, enabled).apply()
        _isEqualizerEnabledFlow.value = enabled
    }

    fun setEqualizerPreset(preset: Int) {
        prefs.edit().putInt(KEY_EQUALIZER_PRESET, preset).apply()
        _equalizerPresetFlow.value = preset
    }

    fun setBassBoostStrength(strength: Int) {
        val clamped = strength.coerceIn(0, 1000)
        prefs.edit().putInt(KEY_BASS_BOOST_STRENGTH, clamped).apply()
        _bassBoostStrengthFlow.value = clamped
    }

    fun setVirtualizerStrength(strength: Int) {
        val clamped = strength.coerceIn(0, 1000)
        prefs.edit().putInt(KEY_VIRTUALIZER_STRENGTH, clamped).apply()
        _virtualizerStrengthFlow.value = clamped
    }

    fun setSubtitleFontSizeSp(sizeSp: Int) {
        prefs.edit().putInt(KEY_SUBTITLE_FONT_SIZE_SP, sizeSp).apply()
        _subtitleFontSizeSpFlow.value = sizeSp
    }

    fun setSubtitleFontColor(hex: String) {
        prefs.edit().putString(KEY_SUBTITLE_FONT_COLOR, hex).apply()
        _subtitleFontColorFlow.value = hex
    }

    fun setSubtitleBackgroundColor(hex: String) {
        prefs.edit().putString(KEY_SUBTITLE_BG_COLOR, hex).apply()
        _subtitleBackgroundColorFlow.value = hex
    }

    fun setSubtitleBottomPaddingDp(paddingDp: Int) {
        prefs.edit().putInt(KEY_SUBTITLE_BOTTOM_PADDING_DP, paddingDp).apply()
        _subtitleBottomPaddingDpFlow.value = paddingDp
    }

    fun setDefaultSubtitleLanguage(lang: String) {
        prefs.edit().putString(KEY_DEFAULT_SUBTITLE_LANG, lang).apply()
        _defaultSubtitleLanguageFlow.value = lang
    }

    fun setBackgroundNotificationEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_BACKGROUND_NOTIFICATION, enabled).apply()
        _isBackgroundNotificationEnabledFlow.value = enabled
    }

    fun clearAllSavedPositions() {
        val editor = prefs.edit()
        val allKeys = prefs.all.keys
        allKeys.filter { it.startsWith(KEY_POS_PREFIX) }.forEach { editor.remove(it) }
        editor.apply()
    }

    fun setSortOption(option: SortOption) {
        prefs.edit().putString(KEY_SORT_OPTION, option.name).apply()
        _sortOptionFlow.value = option
    }

    private fun loadSortOption(): SortOption {
        val name = prefs.getString(KEY_SORT_OPTION, SortOption.DATE_DESC.name)
        return try {
            SortOption.valueOf(name ?: SortOption.DATE_DESC.name)
        } catch (_: Exception) {
            SortOption.DATE_DESC
        }
    }

    fun setViewMode(mode: ViewMode) {
        prefs.edit().putString(KEY_VIEW_MODE, mode.name).apply()
        _viewModeFlow.value = mode
    }

    private fun loadViewMode(): ViewMode {
        val name = prefs.getString(KEY_VIEW_MODE, ViewMode.GRID.name)
        return try {
            ViewMode.valueOf(name ?: ViewMode.GRID.name)
        } catch (_: Exception) {
            ViewMode.GRID
        }
    }

    fun toggleFavorite(videoId: Long) {
        val current = _favoritesFlow.value.toMutableSet()
        if (current.contains(videoId)) {
            current.remove(videoId)
        } else {
            current.add(videoId)
        }
        saveFavorites(current)
        _favoritesFlow.value = current
    }

    fun isFavorite(videoId: Long): Boolean {
        return _favoritesFlow.value.contains(videoId)
    }

    fun clearFavorites() {
        saveFavorites(emptySet())
        _favoritesFlow.value = emptySet()
    }

    private fun loadFavorites(): Set<Long> {
        val stringSet = prefs.getStringSet(KEY_FAVORITES, emptySet()) ?: emptySet()
        return stringSet.mapNotNull { it.toLongOrNull() }.toSet()
    }

    private fun saveFavorites(favs: Set<Long>) {
        val stringSet = favs.map { it.toString() }.toSet()
        prefs.edit().putStringSet(KEY_FAVORITES, stringSet).apply()
    }

    fun updatePlaybackHistory(
        videoId: Long,
        uriString: String,
        title: String,
        positionMs: Long,
        durationMs: Long,
        folderName: String
    ) {
        if (!isHistoryEnabled) return
        if (durationMs <= 0) return

        // If played almost to the end (>95%), remove from continue watching
        val progress = positionMs.toFloat() / durationMs.toFloat()
        val currentList = _historyFlow.value.toMutableList()
        currentList.removeAll { it.videoId == videoId || it.uriString == uriString }

        if (progress in 0.02f..0.95f) {
            val item = PlaybackHistoryItem(
                videoId = videoId,
                uriString = uriString,
                title = title,
                lastPositionMs = positionMs,
                durationMs = durationMs,
                timestamp = System.currentTimeMillis(),
                folderName = folderName
            )
            currentList.add(0, item)
        }

        // Keep maximum 30 history items
        val trimmed = if (currentList.size > 30) currentList.take(30) else currentList
        saveHistory(trimmed)
        _historyFlow.value = trimmed
    }

    fun removeHistoryItem(videoId: Long) {
        val currentList = _historyFlow.value.toMutableList()
        currentList.removeAll { it.videoId == videoId }
        saveHistory(currentList)
        _historyFlow.value = currentList
    }

    fun clearHistory() {
        saveHistory(emptyList())
        _historyFlow.value = emptyList()
    }

    private fun getPositionKey(videoId: Long, uriString: String?): String {
        return if (videoId > 0L) {
            KEY_POS_PREFIX + videoId
        } else if (!uriString.isNullOrBlank()) {
            KEY_POS_PREFIX + "uri_" + uriString.hashCode()
        } else {
            KEY_POS_PREFIX + videoId
        }
    }

    fun saveVideoPosition(videoId: Long, uriString: String? = null, positionMs: Long, durationMs: Long) {
        if (durationMs <= 0L) return
        val editor = prefs.edit()
        val key = getPositionKey(videoId, uriString)
        val isFinished = positionMs >= durationMs - 3000L || (durationMs > 0 && positionMs.toFloat() / durationMs.toFloat() >= 0.95f)
        if (isFinished || positionMs <= 2000L) {
            editor.remove(key)
            if (videoId > 0L) editor.remove(KEY_POS_PREFIX + videoId)
        } else {
            editor.putLong(key, positionMs)
            if (videoId > 0L) editor.putLong(KEY_POS_PREFIX + videoId, positionMs)
        }
        editor.apply()
    }

    fun saveVideoPosition(videoId: Long, positionMs: Long, durationMs: Long) {
        saveVideoPosition(videoId, null, positionMs, durationMs)
    }

    fun getSavedVideoPosition(videoId: Long, uriString: String? = null): Long {
        val key = getPositionKey(videoId, uriString)
        val pos = prefs.getLong(key, 0L)
        if (pos > 0L) return pos
        if (videoId > 0L) {
            val byId = prefs.getLong(KEY_POS_PREFIX + videoId, 0L)
            if (byId > 0L) return byId
        }
        val historyPos = _historyFlow.value.firstOrNull {
            (videoId > 0L && it.videoId == videoId) || (!uriString.isNullOrBlank() && it.uriString == uriString)
        }?.lastPositionMs ?: 0L
        return if (historyPos > 2000L) historyPos else 0L
    }

    fun clearSavedVideoPosition(videoId: Long, uriString: String? = null) {
        val editor = prefs.edit()
        editor.remove(getPositionKey(videoId, uriString))
        if (videoId > 0L) editor.remove(KEY_POS_PREFIX + videoId)
        editor.apply()
    }

    fun getLastPosition(videoId: Long): Long {
        return _historyFlow.value.firstOrNull { it.videoId == videoId }?.lastPositionMs ?: 0L
    }

    private fun loadHistory(): List<PlaybackHistoryItem> {
        val jsonString = prefs.getString(KEY_HISTORY, null) ?: return emptyList()
        return try {
            val array = JSONArray(jsonString)
            val list = mutableListOf<PlaybackHistoryItem>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    PlaybackHistoryItem(
                        videoId = obj.optLong("videoId", 0L),
                        uriString = obj.optString("uriString", ""),
                        title = obj.optString("title", ""),
                        lastPositionMs = obj.optLong("lastPositionMs", 0L),
                        durationMs = obj.optLong("durationMs", 0L),
                        timestamp = obj.optLong("timestamp", 0L),
                        folderName = obj.optString("folderName", "")
                    )
                )
            }
            list
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun saveHistory(list: List<PlaybackHistoryItem>) {
        val array = JSONArray()
        list.forEach { item ->
            val obj = JSONObject().apply {
                put("videoId", item.videoId)
                put("uriString", item.uriString)
                put("title", item.title)
                put("lastPositionMs", item.lastPositionMs)
                put("durationMs", item.durationMs)
                put("timestamp", item.timestamp)
                put("folderName", item.folderName)
            }
            array.put(obj)
        }
        prefs.edit().putString(KEY_HISTORY, array.toString()).apply()
    }

    companion object {
        private const val PREFS_NAME = "akroo_play_prefs"
        private const val KEY_DEFAULT_SPEED = "key_default_speed"
        private const val KEY_AUTO_PLAY_NEXT = "key_auto_play_next"
        private const val KEY_GESTURES_ENABLED = "key_gestures_enabled"
        private const val KEY_HISTORY_ENABLED = "key_history_enabled"
        private const val KEY_SORT_OPTION = "key_sort_option"
        private const val KEY_VIEW_MODE = "key_view_mode"
        private const val KEY_FAVORITES = "key_favorites"
        private const val KEY_HISTORY = "key_history"
        private const val KEY_USE_TEXTURE_VIEW = "key_use_texture_view"
        private const val KEY_VOLUME_BOOST_ENABLED = "key_volume_boost_enabled"
        private const val KEY_VOLUME_BOOST_GAIN_MB = "key_volume_boost_gain_mb"
        private const val KEY_PIP_ENABLED = "key_pip_enabled"
        private const val KEY_POS_PREFIX = "key_pos_"

        // Appearance
        private const val KEY_APP_THEME = "key_app_theme"
        private const val KEY_ANIMATIONS_ENABLED = "key_animations_enabled"
        private const val KEY_COMPACT_LAYOUT = "key_compact_layout"

        // Playback
        private const val KEY_DEFAULT_ASPECT_RATIO = "key_default_aspect_ratio"
        private const val KEY_CONTROL_AUTO_HIDE_SECONDS = "key_control_auto_hide_seconds"
        private const val KEY_AUTO_ROTATE_FULLSCREEN = "key_auto_rotate_fullscreen"
        private const val KEY_AUTO_RESUME_ENABLED = "key_auto_resume_enabled"

        // Gestures
        private const val KEY_SWIPE_SEEKING = "key_swipe_seeking"
        private const val KEY_VOLUME_GESTURE = "key_volume_gesture"
        private const val KEY_BRIGHTNESS_GESTURE = "key_brightness_gesture"
        private const val KEY_DOUBLE_TAP_SEEK = "key_double_tap_seek"
        private const val KEY_DOUBLE_TAP_SECONDS = "key_double_tap_seconds"
        private const val KEY_LONG_PRESS_2X = "key_long_press_2x"

        // Audio
        private const val KEY_EQUALIZER_ENABLED = "key_equalizer_enabled"
        private const val KEY_EQUALIZER_PRESET = "key_equalizer_preset"
        private const val KEY_BASS_BOOST_STRENGTH = "key_bass_boost_strength"
        private const val KEY_VIRTUALIZER_STRENGTH = "key_virtualizer_strength"

        // Subtitles
        private const val KEY_SUBTITLE_FONT_SIZE_SP = "key_subtitle_font_size_sp"
        private const val KEY_SUBTITLE_FONT_COLOR = "key_subtitle_font_color"
        private const val KEY_SUBTITLE_BG_COLOR = "key_subtitle_bg_color"
        private const val KEY_SUBTITLE_BOTTOM_PADDING_DP = "key_subtitle_bottom_padding_dp"
        private const val KEY_DEFAULT_SUBTITLE_LANG = "key_default_subtitle_lang"

        // Notifications
        private const val KEY_BACKGROUND_NOTIFICATION = "key_background_notification"
    }
}
