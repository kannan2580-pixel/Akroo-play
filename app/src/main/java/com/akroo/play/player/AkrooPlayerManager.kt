package com.akroo.play.player

import android.content.Context
import android.media.AudioManager
import android.media.audiofx.LoudnessEnhancer
import android.net.Uri
import android.util.Log
import kotlin.math.roundToInt
import com.akroo.play.data.model.VideoSmartPreferences
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.VideoSize
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.audio.AudioSink
import androidx.media3.exoplayer.audio.DefaultAudioSink
import androidx.media3.exoplayer.mediacodec.MediaCodecRenderer
import androidx.media3.exoplayer.util.EventLogger
import com.akroo.play.AkrooPlayApplication
import com.akroo.play.data.model.AkrooMoment
import com.akroo.play.data.model.VideoItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

@OptIn(UnstableApi::class)
class AkrooPlayerManager(
    private val context: Context,
    private val scope: CoroutineScope
) {
    companion object {
        private const val TAG = "AkrooPlayer"
    }

    val amplificationAudioProcessor = VolumeAmplificationAudioProcessor()

    private val renderersFactory = object : DefaultRenderersFactory(context.applicationContext) {
        override fun buildAudioSink(
            context: Context,
            enableFloatOutput: Boolean,
            enableAudioTrackPlaybackParams: Boolean
        ): AudioSink? {
            return DefaultAudioSink.Builder(context)
                .setEnableFloatOutput(enableFloatOutput)
                .setEnableAudioTrackPlaybackParams(enableAudioTrackPlaybackParams)
                .setAudioProcessors(arrayOf(amplificationAudioProcessor))
                .build()
        }
    }.apply {
        setExtensionRendererMode(DefaultRenderersFactory.EXTENSION_RENDERER_MODE_ON)
        setEnableDecoderFallback(true)
    }

    val exoPlayer: ExoPlayer = ExoPlayer.Builder(context.applicationContext, renderersFactory)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
                .setUsage(C.USAGE_MEDIA)
                .build(),
            true // handle audio focus
        )
        .setHandleAudioBecomingNoisy(true)
        .build()

    private val prefs = AkrooPlayApplication.instance.preferencesManager

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _playbackState = MutableStateFlow(Player.STATE_IDLE)
    val playbackState: StateFlow<Int> = _playbackState.asStateFlow()

    private val _currentPositionMs = MutableStateFlow(0L)
    val currentPositionMs: StateFlow<Long> = _currentPositionMs.asStateFlow()

    private val _durationMs = MutableStateFlow(0L)
    val durationMs: StateFlow<Long> = _durationMs.asStateFlow()

    private val _bufferedPositionMs = MutableStateFlow(0L)
    val bufferedPositionMs: StateFlow<Long> = _bufferedPositionMs.asStateFlow()

    private val _playbackSpeed = MutableStateFlow(prefs.defaultSpeed)
    val playbackSpeed: StateFlow<Float> = _playbackSpeed.asStateFlow()

    // Volume Booster & Amplification (Software PCM AudioProcessor + Hardware LoudnessEnhancer)
    private var loudnessEnhancer: LoudnessEnhancer? = null
    val audioEffectManager = AudioEffectManager(context)

    private val _amplificationFraction = MutableStateFlow(1.0f)
    val amplificationFraction: StateFlow<Float> = _amplificationFraction.asStateFlow()

    private val _isVolumeBoostEnabled = MutableStateFlow(prefs.isVolumeBoostEnabled)
    val isVolumeBoostEnabled: StateFlow<Boolean> = _isVolumeBoostEnabled.asStateFlow()

    private val _volumeBoostGainMb = MutableStateFlow(prefs.volumeBoostGainMb)
    val volumeBoostGainMb: StateFlow<Int> = _volumeBoostGainMb.asStateFlow()

    private val _isVolumeBoostSupported = MutableStateFlow(true)
    val isVolumeBoostSupported: StateFlow<Boolean> = _isVolumeBoostSupported.asStateFlow()

    // Temporary 2X playback speed on press-and-hold
    private var speedBeforeTemporaryBoost: Float? = null
    private val _isTemporarySpeedActive = MutableStateFlow(false)
    val isTemporarySpeedActive: StateFlow<Boolean> = _isTemporarySpeedActive.asStateFlow()

    // Screen Lock
    private val _isScreenLocked = MutableStateFlow(false)
    val isScreenLocked: StateFlow<Boolean> = _isScreenLocked.asStateFlow()

    // Sleep Timer
    private var sleepTimerJob: Job? = null
    private val _sleepTimerRemainingSeconds = MutableStateFlow<Long?>(null)
    val sleepTimerRemainingSeconds: StateFlow<Long?> = _sleepTimerRemainingSeconds.asStateFlow()

    private val _isSleepTimerActive = MutableStateFlow(false)
    val isSleepTimerActive: StateFlow<Boolean> = _isSleepTimerActive.asStateFlow()

    private val _sleepTimerEndOfVideo = MutableStateFlow(false)
    val sleepTimerEndOfVideo: StateFlow<Boolean> = _sleepTimerEndOfVideo.asStateFlow()

    // Audio Tracks
    private val _availableAudioTracks = MutableStateFlow<List<AudioTrackInfo>>(emptyList())
    val availableAudioTracks: StateFlow<List<AudioTrackInfo>> = _availableAudioTracks.asStateFlow()

    // Subtitle Tracks & Sync
    private val _availableSubtitleTracks = MutableStateFlow<List<SubtitleTrackInfo>>(emptyList())
    val availableSubtitleTracks: StateFlow<List<SubtitleTrackInfo>> = _availableSubtitleTracks.asStateFlow()

    private val _subtitleOffsetMs = MutableStateFlow(0L)
    val subtitleOffsetMs: StateFlow<Long> = _subtitleOffsetMs.asStateFlow()

    private var originalSubtitleUri: Uri? = null
    private var originalSubtitleName: String? = null

    private val _lastResumedPositionMs = MutableStateFlow<Long?>(null)
    val lastResumedPositionMs: StateFlow<Long?> = _lastResumedPositionMs.asStateFlow()

    private val _smartPlayRestoredNotice = MutableStateFlow<String?>(null)
    val smartPlayRestoredNotice: StateFlow<String?> = _smartPlayRestoredNotice.asStateFlow()

    private val _currentVideo = MutableStateFlow<VideoItem?>(null)
    val currentVideo: StateFlow<VideoItem?> = _currentVideo.asStateFlow()

    private val _playlist = MutableStateFlow<List<VideoItem>>(emptyList())
    val playlist: StateFlow<List<VideoItem>> = _playlist.asStateFlow()

    private val _currentIndex = MutableStateFlow(-1)
    val currentIndex: StateFlow<Int> = _currentIndex.asStateFlow()

    private val _aspectRatioMode = MutableStateFlow(AspectRatioMode.FIT)
    val aspectRatioMode: StateFlow<AspectRatioMode> = _aspectRatioMode.asStateFlow()

    private val _activeSubtitleUri = MutableStateFlow<Uri?>(null)
    val activeSubtitleUri: StateFlow<Uri?> = _activeSubtitleUri.asStateFlow()

    private val _activeSubtitleName = MutableStateFlow<String?>(null)
    val activeSubtitleName: StateFlow<String?> = _activeSubtitleName.asStateFlow()

    private val _isSubtitleEnabled = MutableStateFlow(true)
    val isSubtitleEnabled: StateFlow<Boolean> = _isSubtitleEnabled.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _isVideoTrackUnsupported = MutableStateFlow(false)
    val isVideoTrackUnsupported: StateFlow<Boolean> = _isVideoTrackUnsupported.asStateFlow()

    private val _unsupportedTrackDetails = MutableStateFlow<String?>(null)
    val unsupportedTrackDetails: StateFlow<String?> = _unsupportedTrackDetails.asStateFlow()

    private val _hasRenderedFirstFrame = MutableStateFlow(false)
    val hasRenderedFirstFrame: StateFlow<Boolean> = _hasRenderedFirstFrame.asStateFlow()

    private var progressJob: Job? = null

    init {
        exoPlayer.playbackParameters = PlaybackParameters(prefs.defaultSpeed)
        exoPlayer.addAnalyticsListener(EventLogger(TAG))

        exoPlayer.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                Log.d(TAG, "onIsPlayingChanged: $playing")
                _isPlaying.value = playing
                if (playing) {
                    startProgressPolling()
                } else {
                    stopProgressPolling()
                    saveCurrentPosition()
                }
            }

            override fun onAudioSessionIdChanged(audioSessionId: Int) {
                Log.d(TAG, "onAudioSessionIdChanged: $audioSessionId")
                attachLoudnessEnhancer(audioSessionId)
                audioEffectManager.attachToSession(
                    sessionId = audioSessionId,
                    enabled = prefs.isEqualizerEnabledFlow.value,
                    bassStrength = prefs.bassBoostStrengthFlow.value,
                    virtStrength = prefs.virtualizerStrengthFlow.value
                )
            }

            override fun onPlaybackStateChanged(state: Int) {
                val stateName = when (state) {
                    Player.STATE_IDLE -> "STATE_IDLE"
                    Player.STATE_BUFFERING -> "STATE_BUFFERING"
                    Player.STATE_READY -> "STATE_READY"
                    Player.STATE_ENDED -> "STATE_ENDED"
                    else -> "STATE_$state"
                }
                Log.d(TAG, "onPlaybackStateChanged: $stateName")
                _playbackState.value = state
                if (state == Player.STATE_READY) {
                    _durationMs.value = exoPlayer.duration.coerceAtLeast(0L)
                    val sid = exoPlayer.audioSessionId
                    attachLoudnessEnhancer(sid)
                    audioEffectManager.attachToSession(
                        sessionId = sid,
                        enabled = prefs.isEqualizerEnabledFlow.value,
                        bassStrength = prefs.bassBoostStrengthFlow.value,
                        virtStrength = prefs.virtualizerStrengthFlow.value
                    )
                    if (!_isVideoTrackUnsupported.value) {
                        _errorMessage.value = null
                    }
                } else if (state == Player.STATE_ENDED) {
                    saveCurrentPosition()
                    if (_sleepTimerEndOfVideo.value) {
                        pause()
                        cancelSleepTimer()
                    } else if (prefs.isAutoPlayNextEnabled && hasNext()) {
                        playNext()
                    }
                }
            }

            override fun onTracksChanged(tracks: Tracks) {
                Log.d(TAG, "onTracksChanged: evaluating ${tracks.groups.size} track groups")
                var hasVideoInMedia = false
                var isAnyVideoSupported = false
                var isAnyVideoSelected = false
                var unsupportedInfo: String? = null

                // 1. Process Video Tracks
                for (group in tracks.groups) {
                    if (group.type == C.TRACK_TYPE_VIDEO) {
                        hasVideoInMedia = true
                        for (i in 0 until group.length) {
                            val format = group.getTrackFormat(i)
                            val isSupported = group.isTrackSupported(i)
                            val isSelected = group.isTrackSelected(i)
                            val supportLevel = when (group.getTrackSupport(i)) {
                                C.FORMAT_HANDLED -> "FORMAT_HANDLED"
                                C.FORMAT_EXCEEDS_CAPABILITIES -> "FORMAT_EXCEEDS_CAPABILITIES"
                                C.FORMAT_UNSUPPORTED_SUBTYPE -> "FORMAT_UNSUPPORTED_SUBTYPE"
                                C.FORMAT_UNSUPPORTED_TYPE -> "FORMAT_UNSUPPORTED_TYPE"
                                else -> "UNSUPPORTED"
                            }
                            val mime = format.sampleMimeType ?: "unknown"
                            val codecs = format.codecs ?: "none"
                            val res = "${format.width}x${format.height}"
                            Log.d(TAG, "VideoTrack[$i]: mime=$mime, codecs=$codecs, res=$res, support=$supportLevel, selected=$isSelected")

                            if (isSupported) {
                                isAnyVideoSupported = true
                            }
                            if (isSelected) {
                                isAnyVideoSelected = true
                            }
                            if (!isSupported && unsupportedInfo == null) {
                                unsupportedInfo = buildString {
                                    append(mime.substringAfter("video/").uppercase())
                                    if (!format.codecs.isNullOrBlank()) append(" (${format.codecs})")
                                    if (format.width > 0 && format.height > 0) append(" ${format.width}x${format.height}")
                                }
                            }
                        }
                    }
                }

                if (hasVideoInMedia && !isAnyVideoSupported) {
                    val details = unsupportedInfo ?: "Unsupported video codec"
                    Log.w(TAG, "Media has video stream, but NO compatible decoder exists on this device ($details). Audio-only playback.")
                    _isVideoTrackUnsupported.value = true
                    _unsupportedTrackDetails.value = details
                    _errorMessage.value = "Video codec ($details) is not supported by your device's decoders. Audio only."
                } else if (hasVideoInMedia && !isAnyVideoSelected) {
                    val details = unsupportedInfo ?: "Decoder constraints"
                    Log.w(TAG, "Video track present but could not be selected ($details). Audio-only playback.")
                    _isVideoTrackUnsupported.value = true
                    _unsupportedTrackDetails.value = details
                    _errorMessage.value = "Video track could not be selected ($details). Audio only."
                } else {
                    _isVideoTrackUnsupported.value = false
                    _unsupportedTrackDetails.value = null
                }

                // 2. Process Audio Tracks
                val audioList = mutableListOf<AudioTrackInfo>()
                val audioGroups = tracks.groups.filter { it.type == C.TRACK_TYPE_AUDIO }
                audioGroups.forEachIndexed { groupIdx, group ->
                    for (i in 0 until group.length) {
                        val format = group.getTrackFormat(i)
                        audioList.add(
                            AudioTrackInfo(
                                groupIndex = groupIdx,
                                trackIndex = i,
                                label = format.label ?: "",
                                language = format.language,
                                channelCount = format.channelCount,
                                sampleRate = format.sampleRate,
                                mimeType = format.sampleMimeType,
                                isSelected = group.isTrackSelected(i)
                            )
                        )
                    }
                }
                _availableAudioTracks.value = audioList

                // Smart Play: Restore preferred audio track if saved and compatible
                val current = _currentVideo.value
                val smartRepo = AkrooPlayApplication.instance.smartPlayRepository
                if (current != null && smartRepo.isSmartPlayEnabled && smartRepo.isRememberPreferencesEnabled) {
                    val smartPrefs = smartRepo.getPreferences(current.id, current.uri.toString())
                    if (smartPrefs?.preferredAudioTrackLanguage != null || smartPrefs?.preferredAudioTrackLabel != null) {
                        val matching = audioList.firstOrNull {
                            (smartPrefs.preferredAudioTrackLanguage != null && it.language == smartPrefs.preferredAudioTrackLanguage) ||
                            (smartPrefs.preferredAudioTrackLabel != null && it.label == smartPrefs.preferredAudioTrackLabel)
                        }
                        if (matching != null && !matching.isSelected) {
                            selectAudioTrack(matching)
                        }
                    }
                }

                // 3. Process Subtitle Tracks
                val subList = mutableListOf<SubtitleTrackInfo>()
                val textGroups = tracks.groups.filter { it.type == C.TRACK_TYPE_TEXT }
                textGroups.forEachIndexed { groupIdx, group ->
                    for (i in 0 until group.length) {
                        val format = group.getTrackFormat(i)
                        subList.add(
                            SubtitleTrackInfo(
                                id = "embedded_${groupIdx}_$i",
                                groupIndex = groupIdx,
                                trackIndex = i,
                                label = format.label ?: "",
                                language = format.language,
                                isExternal = false,
                                uri = null,
                                isSelected = group.isTrackSelected(i) && _isSubtitleEnabled.value
                            )
                        )
                    }
                }

                // If external subtitle is loaded, add it as first entry
                val extUri = originalSubtitleUri
                if (extUri != null) {
                    subList.add(
                        0,
                        SubtitleTrackInfo(
                            id = "external_0",
                            groupIndex = -1,
                            trackIndex = -1,
                            label = originalSubtitleName ?: "External Subtitle",
                            language = null,
                            isExternal = true,
                            uri = extUri,
                            isSelected = _isSubtitleEnabled.value && _activeSubtitleUri.value != null
                        )
                    )
                }
                _availableSubtitleTracks.value = subList
            }

            override fun onVideoSizeChanged(videoSize: VideoSize) {
                Log.d(TAG, "onVideoSizeChanged: ${videoSize.width}x${videoSize.height}")
            }

            override fun onRenderedFirstFrame() {
                Log.d(TAG, "onRenderedFirstFrame: First frame rendered successfully to output surface")
                _hasRenderedFirstFrame.value = true
                _isVideoTrackUnsupported.value = false
                if (_errorMessage.value?.contains("Audio only") == true) {
                    _errorMessage.value = null
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                Log.e(TAG, "Playback error [code=${error.errorCode}, name=${error.errorCodeName}]: ${error.message}", error)
                val cause = error.cause
                var decoderName: String? = null
                if (cause is MediaCodecRenderer.DecoderInitializationException) {
                    decoderName = cause.codecInfo?.name ?: cause.diagnosticInfo
                    Log.e(TAG, "DecoderInitializationException for codec: $decoderName, mime: ${cause.mimeType}, secure: ${cause.secureDecoderRequired}", cause)
                }

                val message = when (error.errorCode) {
                    PlaybackException.ERROR_CODE_DECODER_INIT_FAILED -> {
                        val codecDetail = if (!decoderName.isNullOrBlank()) " ($decoderName)" else ""
                        "Decoder initialization failed$codecDetail. This video format or color profile (e.g. 10-bit HEVC) could not be initialized by device decoders."
                    }
                    PlaybackException.ERROR_CODE_DECODER_QUERY_FAILED ->
                        "Unable to query device media decoders for this video format."
                    PlaybackException.ERROR_CODE_DECODING_FAILED ->
                        "Decoding failed during playback. The video stream may contain unsupported parameters, corrupted data, or unsupported bitrate."
                    PlaybackException.ERROR_CODE_DECODING_FORMAT_EXCEEDS_CAPABILITIES ->
                        "Video format exceeds this device's hardware decoder capabilities (resolution, profile, or frame rate too high)."
                    PlaybackException.ERROR_CODE_DECODING_FORMAT_UNSUPPORTED ->
                        "The media codec used in this video is not supported by any decoder on this device."
                    PlaybackException.ERROR_CODE_IO_FILE_NOT_FOUND ->
                        "Video file was not found or has been moved."
                    PlaybackException.ERROR_CODE_IO_NO_PERMISSION ->
                        "Permission denied to access this file."
                    PlaybackException.ERROR_CODE_PARSING_CONTAINER_MALFORMED,
                    PlaybackException.ERROR_CODE_PARSING_CONTAINER_UNSUPPORTED ->
                        "Unsupported container format or corrupted file."
                    else -> "Playback error: ${error.localizedMessage ?: error.errorCodeName}"
                }
                _errorMessage.value = message
                _isPlaying.value = false
            }
        })
    }

    fun playVideo(video: VideoItem, playlist: List<VideoItem> = listOf(video), startPositionMs: Long? = null) {
        Log.d(TAG, "playVideo: '${video.title}', uri=${video.uri}, dimensions=${video.width}x${video.height}")
        _playlist.value = playlist
        val idx = playlist.indexOfFirst { it.uri == video.uri || it.id == video.id }
        _currentIndex.value = if (idx != -1) idx else 0
        _currentVideo.value = video
        _errorMessage.value = null
        _isVideoTrackUnsupported.value = false
        _unsupportedTrackDetails.value = null
        _hasRenderedFirstFrame.value = false
        _activeSubtitleUri.value = null
        _activeSubtitleName.value = null
        originalSubtitleUri = null
        originalSubtitleName = null
        _subtitleOffsetMs.value = 0L

        val smartRepo = AkrooPlayApplication.instance.smartPlayRepository
        val smartPrefs = if (smartRepo.isSmartPlayEnabled) {
            smartRepo.getPreferences(video.id, video.uri.toString())
        } else null

        val resumePos = if (startPositionMs != null) {
            startPositionMs
        } else if (prefs.isAutoResumeEnabledFlow.value) {
            getAutoResumePosition(video)
        } else {
            0L
        }

        // Restore compatible Smart Play preferences (Speed, Audio DNA, Aspect Ratio, Subtitles)
        if (smartRepo.isSmartPlayEnabled && smartRepo.isRememberPreferencesEnabled && smartPrefs != null) {
            if (smartPrefs.playbackSpeed in 0.25f..3.0f) {
                setPlaybackSpeed(smartPrefs.playbackSpeed)
            } else {
                setPlaybackSpeed(prefs.defaultSpeed)
            }
            setAspectRatio(smartPrefs.aspectRatioMode)
            if (smartPrefs.volumeFraction in 0.0f..2.0f) {
                restoreVolume(smartPrefs.volumeFraction)
            }
            if (smartPrefs.isSubtitleEnabled) {
                toggleSubtitles(true)
                _subtitleOffsetMs.value = smartPrefs.subtitleOffsetMs
            } else {
                _isSubtitleEnabled.value = false
            }
        } else {
            setPlaybackSpeed(prefs.defaultSpeed)
            val defaultAspect = try {
                AspectRatioMode.valueOf(prefs.defaultAspectRatioFlow.value)
            } catch (_: Exception) {
                AspectRatioMode.FIT
            }
            setAspectRatio(defaultAspect)
        }
        _smartPlayRestoredNotice.value = null
        _lastResumedPositionMs.value = null

        val mediaItem = buildMediaItem(video.uri, null)
        exoPlayer.setMediaItem(mediaItem)
        exoPlayer.prepare()

        if (resumePos > 0L) {
            exoPlayer.seekTo(resumePos)
        }
        exoPlayer.play()
    }

    fun getAutoResumePosition(video: VideoItem): Long {
        val smartRepo = AkrooPlayApplication.instance.smartPlayRepository
        val smartPrefs = smartRepo.getPreferences(video.id, video.uri.toString())
        val pos = if (smartPrefs != null && smartPrefs.lastPositionMs > 0L) {
            smartPrefs.lastPositionMs
        } else {
            prefs.getSavedVideoPosition(video.id, video.uri.toString())
        }

        val dur = if (video.durationMs > 0) video.durationMs else (smartPrefs?.durationMs ?: 0L)
        if (dur > 0L) {
            // Finished if >= 95% or within last 3 seconds
            if (pos >= dur - 3000L || (pos.toFloat() / dur.toFloat() >= 0.95f) || pos >= dur) {
                return 0L
            }
        }
        return if (pos > 2000L) pos else 0L
    }

    fun clearResumedPositionBanner() {
        _lastResumedPositionMs.value = null
    }

    fun restartCurrentVideo() {
        clearResumedPositionBanner()
        seekTo(0L)
        exoPlayer.play()
    }

    fun retryCurrentVideo() {
        val current = _currentVideo.value ?: return
        val pos = exoPlayer.currentPosition
        Log.d(TAG, "retryCurrentVideo: '${current.title}' at position $pos")
        playVideo(current, _playlist.value, pos)
    }

    fun playNext() {
        val nextIdx = _currentIndex.value + 1
        val list = _playlist.value
        if (nextIdx in list.indices && list[nextIdx].id != _currentVideo.value?.id) {
            saveCurrentPosition()
            playVideo(list[nextIdx], list, 0L)
        }
    }

    fun playPrevious() {
        // If played more than 3 seconds, replay current video
        if (exoPlayer.currentPosition > 3000L) {
            exoPlayer.seekTo(0)
            return
        }
        val prevIdx = _currentIndex.value - 1
        val list = _playlist.value
        if (prevIdx in list.indices) {
            saveCurrentPosition()
            playVideo(list[prevIdx], list, 0L)
        } else {
            exoPlayer.seekTo(0)
        }
    }

    fun hasNext(): Boolean {
        return _currentIndex.value + 1 in _playlist.value.indices
    }

    fun hasPrevious(): Boolean {
        return _currentIndex.value > 0 || exoPlayer.currentPosition > 3000L
    }

    fun togglePlayPause() {
        if (exoPlayer.isPlaying) {
            exoPlayer.pause()
        } else {
            if (exoPlayer.playbackState == Player.STATE_ENDED) {
                exoPlayer.seekTo(0)
            }
            exoPlayer.play()
        }
    }

    fun seekTo(positionMs: Long) {
        val duration = exoPlayer.duration
        val target = if (duration > 0) positionMs.coerceIn(0L, duration) else positionMs.coerceAtLeast(0L)
        exoPlayer.seekTo(target)
        _currentPositionMs.value = target
    }

    fun playMoment(moment: AkrooMoment, allVideos: List<VideoItem>) {
        val current = _currentVideo.value
        if (current != null && (current.id == moment.videoId || current.uri.toString() == moment.videoUri)) {
            val duration = exoPlayer.duration
            val target = if (duration > 0) moment.positionMs.coerceIn(0L, duration) else moment.positionMs.coerceAtLeast(0L)
            seekTo(target)
            exoPlayer.play()
        } else {
            val matched = allVideos.firstOrNull { it.id == moment.videoId || it.uri.toString() == moment.videoUri }
            val targetVideo = matched ?: VideoItem(
                id = moment.videoId,
                uri = Uri.parse(moment.videoUri),
                title = moment.videoTitle,
                displayName = moment.videoTitle,
                durationMs = moment.durationMs,
                sizeBytes = 0L,
                path = moment.videoUri,
                dateAddedMs = moment.createdAt,
                dateModifiedMs = moment.createdAt,
                folderName = "Moments",
                bucketId = "moments",
                width = 0,
                height = 0,
                resolution = ""
            )
            playVideo(targetVideo, allVideos.ifEmpty { listOf(targetVideo) }, startPositionMs = moment.positionMs)
        }
    }

    fun seekBy(offsetMs: Long) {
        val target = (exoPlayer.currentPosition + offsetMs).coerceIn(0L, exoPlayer.duration.coerceAtLeast(0L))
        seekTo(target)
    }

    fun setPlaybackSpeed(speed: Float) {
        _playbackSpeed.value = speed
        _isTemporarySpeedActive.value = false
        speedBeforeTemporaryBoost = null
        exoPlayer.playbackParameters = PlaybackParameters(speed)
    }

    fun startTemporarySpeed(targetSpeed: Float = 2.0f) {
        if (!_isTemporarySpeedActive.value) {
            speedBeforeTemporaryBoost = _playbackSpeed.value
            _isTemporarySpeedActive.value = true
            exoPlayer.playbackParameters = PlaybackParameters(targetSpeed)
        }
    }

    fun stopTemporarySpeed() {
        if (_isTemporarySpeedActive.value) {
            val original = speedBeforeTemporaryBoost ?: _playbackSpeed.value
            speedBeforeTemporaryBoost = null
            _isTemporarySpeedActive.value = false
            exoPlayer.playbackParameters = PlaybackParameters(original)
        }
    }

    // Screen Lock
    fun setScreenLocked(locked: Boolean) {
        _isScreenLocked.value = locked
    }

    fun toggleScreenLock(): Boolean {
        val next = !_isScreenLocked.value
        _isScreenLocked.value = next
        return next
    }

    // Sleep Timer
    fun startSleepTimer(minutes: Int) {
        cancelSleepTimer()
        if (minutes <= 0) return
        _isSleepTimerActive.value = true
        _sleepTimerEndOfVideo.value = false
        _sleepTimerRemainingSeconds.value = minutes * 60L

        sleepTimerJob = scope.launch(Dispatchers.Main) {
            var remaining = minutes * 60L
            while (isActive && remaining > 0) {
                delay(1000L)
                remaining--
                _sleepTimerRemainingSeconds.value = remaining
            }
            if (isActive) {
                pause()
                cancelSleepTimer()
            }
        }
    }

    fun startSleepTimerEndOfVideo() {
        cancelSleepTimer()
        _isSleepTimerActive.value = true
        _sleepTimerEndOfVideo.value = true
        _sleepTimerRemainingSeconds.value = null
    }

    fun cancelSleepTimer() {
        sleepTimerJob?.cancel()
        sleepTimerJob = null
        _isSleepTimerActive.value = false
        _sleepTimerEndOfVideo.value = false
        _sleepTimerRemainingSeconds.value = null
    }

    // Audio Track Selection
    fun selectAudioTrack(track: AudioTrackInfo) {
        val audioGroups = exoPlayer.currentTracks.groups.filter { it.type == C.TRACK_TYPE_AUDIO }
        val group = audioGroups.getOrNull(track.groupIndex) ?: return
        exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
            .buildUpon()
            .clearOverridesOfType(C.TRACK_TYPE_AUDIO)
            .setOverrideForType(TrackSelectionOverride(group.mediaTrackGroup, track.trackIndex))
            .build()
    }

    fun selectDefaultAudioTrack() {
        exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
            .buildUpon()
            .clearOverridesOfType(C.TRACK_TYPE_AUDIO)
            .build()
    }

    // Subtitle Track Selection & Sync
    fun selectSubtitleTrack(track: SubtitleTrackInfo) {
        _isSubtitleEnabled.value = true
        if (track.isExternal && track.uri != null) {
            loadExternalSubtitle(track.uri, track.label)
            return
        }
        val textGroups = exoPlayer.currentTracks.groups.filter { it.type == C.TRACK_TYPE_TEXT }
        val group = textGroups.getOrNull(track.groupIndex) ?: return
        exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
            .buildUpon()
            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
            .clearOverridesOfType(C.TRACK_TYPE_TEXT)
            .setOverrideForType(TrackSelectionOverride(group.mediaTrackGroup, track.trackIndex))
            .build()
        _activeSubtitleName.value = track.displayTitle
    }

    fun setSubtitleOffset(offsetMs: Long) {
        val clamped = offsetMs.coerceIn(-15_000L, 15_000L)
        _subtitleOffsetMs.value = clamped
        val origUri = originalSubtitleUri ?: return
        val origName = originalSubtitleName ?: "Subtitle"
        val currentPos = exoPlayer.currentPosition
        val wasPlaying = exoPlayer.isPlaying

        scope.launch(Dispatchers.Main) {
            val syncedUri = SubtitleSyncHelper.applyOffset(
                context = context,
                sourceUri = origUri,
                offsetMs = clamped,
                originalFileName = origName
            )
            _activeSubtitleUri.value = syncedUri
            val current = _currentVideo.value ?: return@launch
            val mediaItem = buildMediaItem(current.uri, syncedUri)
            exoPlayer.setMediaItem(mediaItem)
            exoPlayer.prepare()
            exoPlayer.seekTo(currentPos)
            if (wasPlaying) {
                exoPlayer.play()
            }
        }
    }

    fun adjustSubtitleOffset(deltaMs: Long) {
        val next = (_subtitleOffsetMs.value + deltaMs).coerceIn(-15_000L, 15_000L)
        setSubtitleOffset(next)
    }

    private fun attachLoudnessEnhancer(audioSessionId: Int) {
        if (audioSessionId == C.AUDIO_SESSION_ID_UNSET || audioSessionId == 0) {
            return
        }
        try {
            if (loudnessEnhancer == null) {
                loudnessEnhancer = LoudnessEnhancer(audioSessionId)
            }
            loudnessEnhancer?.let { enhancer ->
                val isBoosted = _amplificationFraction.value > 1.0f
                enhancer.enabled = isBoosted
                if (isBoosted) {
                    enhancer.setTargetGain(_volumeBoostGainMb.value)
                }
            }
            _isVolumeBoostSupported.value = true
        } catch (e: Exception) {
            Log.w(TAG, "LoudnessEnhancer not supported on this device/session: ${e.message}")
            _isVolumeBoostSupported.value = false
            releaseLoudnessEnhancer()
        }
    }

    private fun releaseLoudnessEnhancer() {
        try {
            loudnessEnhancer?.enabled = false
            loudnessEnhancer?.release()
        } catch (e: Exception) {
            Log.w(TAG, "Error releasing LoudnessEnhancer: ${e.message}")
        } finally {
            loudnessEnhancer = null
        }
    }

    /**
     * Unified volume amplification (0.0 to 2.0).
     * 0.0 .. 1.0: Normal volume range, amplification disabled (gain = 1.0f).
     * 1.01 .. 2.0: Amplified volume range, PCM amplification applied via AudioProcessor
     * and synchronized with hardware LoudnessEnhancer.
     */
    fun setVolumeAmplification(levelFraction: Float) {
        val clamped = levelFraction.coerceIn(0f, 2.0f)
        if (clamped > 1.0f) {
            _amplificationFraction.value = clamped
            amplificationAudioProcessor.gain = clamped
            _isVolumeBoostEnabled.value = true
            prefs.isVolumeBoostEnabled = true
            val gainMb = ((clamped - 1.0f) * 1500).toInt()
            _volumeBoostGainMb.value = gainMb
            try {
                if (loudnessEnhancer == null) {
                    attachLoudnessEnhancer(exoPlayer.audioSessionId)
                } else {
                    loudnessEnhancer?.enabled = true
                    loudnessEnhancer?.setTargetGain(gainMb)
                }
            } catch (e: Exception) {
                Log.w(TAG, "Hardware LoudnessEnhancer error: ${e.message}")
            }
        } else {
            _amplificationFraction.value = 1.0f
            amplificationAudioProcessor.gain = 1.0f
            _isVolumeBoostEnabled.value = false
            prefs.isVolumeBoostEnabled = false
            try {
                loudnessEnhancer?.enabled = false
            } catch (e: Exception) {
                Log.w(TAG, "Error disabling LoudnessEnhancer: ${e.message}")
            }
        }
    }

    fun setVolumeBoostEnabled(enabled: Boolean) {
        _isVolumeBoostEnabled.value = enabled
        prefs.isVolumeBoostEnabled = enabled
        if (enabled) {
            attachLoudnessEnhancer(exoPlayer.audioSessionId)
        } else {
            try {
                loudnessEnhancer?.enabled = false
            } catch (e: Exception) {
                Log.w(TAG, "Error disabling LoudnessEnhancer: ${e.message}")
            }
        }
    }

    fun setVolumeBoostGain(gainMb: Int) {
        val clamped = gainMb.coerceIn(0, 1500)
        _volumeBoostGainMb.value = clamped
        prefs.volumeBoostGainMb = clamped
        if (_isVolumeBoostEnabled.value) {
            try {
                if (loudnessEnhancer == null) {
                    attachLoudnessEnhancer(exoPlayer.audioSessionId)
                } else {
                    loudnessEnhancer?.setTargetGain(clamped)
                }
            } catch (e: Exception) {
                Log.w(TAG, "Error setting target gain: ${e.message}")
            }
        }
    }

    fun pause() {
        stopTemporarySpeed()
        if (exoPlayer.isPlaying) {
            exoPlayer.pause()
        }
        saveCurrentPosition()
    }

    fun stopPlayback() {
        stopTemporarySpeed()
        setVolumeAmplification(1.0f)
        cancelSleepTimer()
        saveCurrentPosition()
        stopProgressPolling()
        exoPlayer.stop()
        exoPlayer.clearMediaItems()
        _isPlaying.value = false
        _currentVideo.value = null
        _isScreenLocked.value = false
        _lastResumedPositionMs.value = null
    }

    fun cycleAspectRatio(): AspectRatioMode {
        val next = _aspectRatioMode.value.next()
        _aspectRatioMode.value = next
        return next
    }

    fun setAspectRatio(mode: AspectRatioMode) {
        _aspectRatioMode.value = mode
    }

    fun loadExternalSubtitle(uri: Uri, name: String) {
        val current = _currentVideo.value ?: return
        originalSubtitleUri = uri
        originalSubtitleName = name
        _subtitleOffsetMs.value = 0L
        _activeSubtitleUri.value = uri
        _activeSubtitleName.value = name
        _isSubtitleEnabled.value = true

        val currentPos = exoPlayer.currentPosition
        val wasPlaying = exoPlayer.isPlaying

        val mediaItem = buildMediaItem(current.uri, uri)
        exoPlayer.setMediaItem(mediaItem)
        exoPlayer.prepare()
        exoPlayer.seekTo(currentPos)
        if (wasPlaying) {
            exoPlayer.play()
        }
    }

    fun toggleSubtitles(enabled: Boolean) {
        _isSubtitleEnabled.value = enabled
        exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
            .buildUpon()
            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, !enabled)
            .build()
    }

    fun disableSubtitles() {
        val current = _currentVideo.value ?: return
        _activeSubtitleUri.value = null
        _activeSubtitleName.value = null
        _isSubtitleEnabled.value = false
        originalSubtitleUri = null
        originalSubtitleName = null
        _subtitleOffsetMs.value = 0L

        exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
            .buildUpon()
            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
            .clearOverridesOfType(C.TRACK_TYPE_TEXT)
            .build()

        val currentPos = exoPlayer.currentPosition
        val wasPlaying = exoPlayer.isPlaying

        val mediaItem = buildMediaItem(current.uri, null)
        exoPlayer.setMediaItem(mediaItem)
        exoPlayer.prepare()
        exoPlayer.seekTo(currentPos)
        if (wasPlaying) {
            exoPlayer.play()
        }
    }

    private fun buildMediaItem(videoUri: Uri, subtitleUri: Uri?): MediaItem {
        val builder = MediaItem.Builder().setUri(videoUri)

        if (subtitleUri != null) {
            val uriStr = subtitleUri.toString().lowercase()
            val mimeType = when {
                uriStr.endsWith(".vtt") || uriStr.contains("vtt") -> MimeTypes.TEXT_VTT
                uriStr.endsWith(".ssa") || uriStr.endsWith(".ass") -> MimeTypes.TEXT_SSA
                else -> MimeTypes.APPLICATION_SUBRIP // default SRT
            }

            val subtitleConfig = MediaItem.SubtitleConfiguration.Builder(subtitleUri)
                .setMimeType(mimeType)
                .setSelectionFlags(C.SELECTION_FLAG_DEFAULT)
                .build()

            builder.setSubtitleConfigurations(listOf(subtitleConfig))
        }

        return builder.build()
    }

    fun saveCurrentPosition() {
        val video = _currentVideo.value ?: return
        val pos = exoPlayer.currentPosition
        val dur = exoPlayer.duration
        if (dur > 0) {
            prefs.saveVideoPosition(video.id, video.uri.toString(), pos, dur)
            prefs.updatePlaybackHistory(
                videoId = video.id,
                uriString = video.uri.toString(),
                title = video.title,
                positionMs = pos,
                durationMs = dur,
                folderName = video.folderName
            )

            // Save Smart Play Memory
            val smartRepo = AkrooPlayApplication.instance.smartPlayRepository
            val volFrac = getCurrentTotalVolumeFraction()
            val selectedAudio = _availableAudioTracks.value.firstOrNull { it.isSelected }
            smartRepo.updateSmartMemory(
                video = video,
                positionMs = pos,
                durationMs = dur,
                speed = _playbackSpeed.value,
                volumeFraction = volFrac,
                isVolumeBoostEnabled = _isVolumeBoostEnabled.value,
                volumeBoostGainMb = _volumeBoostGainMb.value,
                isSubtitleEnabled = _isSubtitleEnabled.value,
                subtitleOffsetMs = _subtitleOffsetMs.value,
                audioLang = selectedAudio?.language,
                audioLabel = selectedAudio?.label,
                aspectRatio = _aspectRatioMode.value
            )
        }
    }

    fun getCurrentTotalVolumeFraction(): Float {
        if (_amplificationFraction.value > 1.0f) {
            return _amplificationFraction.value
        }
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return 1.0f
        val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).toFloat()
        val currentVol = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat()
        return if (maxVol > 0) currentVol / maxVol else 1.0f
    }

    fun restoreVolume(volumeFraction: Float) {
        val clamped = volumeFraction.coerceIn(0f, 2.0f)
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        val maxVol = audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC) ?: 15
        if (clamped <= 1.0f) {
            setVolumeAmplification(1.0f)
            val targetVol = (clamped * maxVol).roundToInt()
            audioManager?.setStreamVolume(AudioManager.STREAM_MUSIC, targetVol, 0)
        } else {
            audioManager?.setStreamVolume(AudioManager.STREAM_MUSIC, maxVol, 0)
            setVolumeAmplification(clamped)
        }
    }

    fun resetCurrentVideoPreferences() {
        val video = _currentVideo.value ?: return
        AkrooPlayApplication.instance.smartPlayRepository.resetPreferencesForVideo(video.id)
        prefs.clearSavedVideoPosition(video.id)
        setPlaybackSpeed(1.0f)
        setAspectRatio(AspectRatioMode.FIT)
        restoreVolume(1.0f)
        _smartPlayRestoredNotice.value = null
    }

    private fun startProgressPolling() {
        progressJob?.cancel()
        progressJob = scope.launch(Dispatchers.Main) {
            var lastSaveTime = System.currentTimeMillis()
            while (isActive) {
                _currentPositionMs.value = exoPlayer.currentPosition
                _durationMs.value = exoPlayer.duration.coerceAtLeast(0L)
                _bufferedPositionMs.value = exoPlayer.bufferedPosition

                val now = System.currentTimeMillis()
                if (now - lastSaveTime >= 5000L) {
                    lastSaveTime = now
                    saveCurrentPosition()
                }

                delay(200)
            }
        }
    }

    private fun stopProgressPolling() {
        progressJob?.cancel()
        progressJob = null
        _currentPositionMs.value = exoPlayer.currentPosition
        _bufferedPositionMs.value = exoPlayer.bufferedPosition
    }

    fun release() {
        Log.d(TAG, "Releasing player")
        stopTemporarySpeed()
        cancelSleepTimer()
        saveCurrentPosition()
        stopProgressPolling()
        releaseLoudnessEnhancer()
        audioEffectManager.release()
        exoPlayer.clearVideoSurface()
        exoPlayer.release()
    }
}
