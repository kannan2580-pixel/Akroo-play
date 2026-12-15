@file:kotlin.OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.akroo.play.ui.screens

import android.app.Activity
import android.content.Context
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.database.ContentObserver
import android.media.AudioManager
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.provider.OpenableColumns
import android.provider.Settings
import android.view.LayoutInflater
import android.view.OrientationEventListener
import android.view.ViewGroup
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.Audiotrack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.ClosedCaption
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.PlayerView
import com.akroo.play.AkrooPlayApplication
import com.akroo.play.R
import com.akroo.play.data.model.AkrooMoment
import com.akroo.play.data.model.VideoItem
import com.akroo.play.player.AkrooPlayerManager
import com.akroo.play.player.PictureInPictureHelper
import com.akroo.play.ui.components.AspectRatioSelectionDialog
import com.akroo.play.ui.components.AudioTrackSelectionDialog
import com.akroo.play.ui.components.EditMomentDialog
import com.akroo.play.ui.components.GestureOverlay
import com.akroo.play.ui.components.GestureType
import com.akroo.play.ui.components.PlayerAudioEffectsSheet
import com.akroo.play.ui.components.PlayerMoreOptionsSheet
import com.akroo.play.ui.components.SeekGestureOverlay
import com.akroo.play.ui.components.SleepTimerDialog
import com.akroo.play.ui.components.SpeedSelectionDialog
import com.akroo.play.ui.components.SubtitleSelectionDialog
import com.akroo.play.ui.components.VideoMomentsSheet
import com.akroo.play.ui.theme.AmoledBlack
import com.akroo.play.ui.theme.CardDarkBorder
import com.akroo.play.ui.theme.CardDarkElevated
import com.akroo.play.ui.theme.DarkCharcoal
import com.akroo.play.ui.theme.LavenderHighlight
import com.akroo.play.ui.theme.MetallicSilver
import com.akroo.play.ui.theme.NexusAmoledBlack
import com.akroo.play.ui.theme.NexusBorder
import com.akroo.play.ui.theme.NexusBorderSubtle
import com.akroo.play.ui.theme.NexusDeepSurface
import com.akroo.play.ui.theme.NexusElevatedSurface
import com.akroo.play.ui.theme.NexusGlow
import com.akroo.play.ui.theme.NexusMetallicSilver
import com.akroo.play.ui.theme.NexusPrimaryText
import com.akroo.play.ui.theme.NexusRoyalPurple
import com.akroo.play.ui.theme.NexusSecondaryText
import com.akroo.play.ui.theme.NexusSoftLavender
import com.akroo.play.ui.theme.RoyalPurple
import com.akroo.play.ui.theme.RoyalPurpleGlow
import com.akroo.play.ui.theme.SoftGrey
import com.akroo.play.ui.theme.StatusError
import com.akroo.play.ui.theme.TextMuted
import com.akroo.play.ui.theme.TextPrimary
import com.akroo.play.ui.theme.TextSecondary
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class GestureDragMode {
    NONE,
    HORIZONTAL_SEEK,
    VERTICAL_BRIGHTNESS,
    VERTICAL_VOLUME
}

@OptIn(UnstableApi::class)
@Composable
fun PlayerScreen(
    playerManager: AkrooPlayerManager,
    isInPipMode: Boolean,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val prefs = AkrooPlayApplication.instance.preferencesManager
    val scope = rememberCoroutineScope()

    val isPlaying by playerManager.isPlaying.collectAsState()
    val playbackState by playerManager.playbackState.collectAsState()
    val currentPositionMs by playerManager.currentPositionMs.collectAsState()
    val durationMs by playerManager.durationMs.collectAsState()
    val bufferedPositionMs by playerManager.bufferedPositionMs.collectAsState()
    val playbackSpeed by playerManager.playbackSpeed.collectAsState()
    val currentVideo by playerManager.currentVideo.collectAsState()
    val aspectRatioMode by playerManager.aspectRatioMode.collectAsState()
    val amplificationFraction by playerManager.amplificationFraction.collectAsState()
    val activeSubtitleName by playerManager.activeSubtitleName.collectAsState()
    val isSubtitleEnabled by playerManager.isSubtitleEnabled.collectAsState()
    val errorMessage by playerManager.errorMessage.collectAsState()
    val isVideoTrackUnsupported by playerManager.isVideoTrackUnsupported.collectAsState()
    val unsupportedTrackDetails by playerManager.unsupportedTrackDetails.collectAsState()
    val hasRenderedFirstFrame by playerManager.hasRenderedFirstFrame.collectAsState()
    val useTextureView by prefs.useTextureViewFlow.collectAsState()

    // Preferences & Configurable Controls
    val areGesturesEnabled by prefs.areGesturesEnabledFlow.collectAsState()
    val isSwipeSeekingEnabled by prefs.isSwipeSeekingEnabledFlow.collectAsState()
    val isVolumeGestureEnabled by prefs.isVolumeGestureEnabledFlow.collectAsState()
    val isBrightnessGestureEnabled by prefs.isBrightnessGestureEnabledFlow.collectAsState()
    val isDoubleTapSeekEnabled by prefs.isDoubleTapSeekEnabledFlow.collectAsState()
    val doubleTapSeekSeconds by prefs.doubleTapSeekSecondsFlow.collectAsState()
    val isLongPress2xEnabled by prefs.isLongPress2xEnabledFlow.collectAsState()
    val autoHideSeconds by prefs.controlAutoHideSecondsFlow.collectAsState()

    val subSizeSp by prefs.subtitleFontSizeSpFlow.collectAsState()
    val subFontColor by prefs.subtitleFontColorFlow.collectAsState()
    val subBgColor by prefs.subtitleBackgroundColorFlow.collectAsState()
    val subBottomPadding by prefs.subtitleBottomPaddingDpFlow.collectAsState()

    val isVolumeBoostEnabled by playerManager.isVolumeBoostEnabled.collectAsState()
    val volumeBoostGainMb by playerManager.volumeBoostGainMb.collectAsState()
    val isVolumeBoostSupported by playerManager.isVolumeBoostSupported.collectAsState()
    val isTemporarySpeedActive by playerManager.isTemporarySpeedActive.collectAsState()

    // Upgraded Features State
    val isScreenLocked by playerManager.isScreenLocked.collectAsState()
    val isSleepTimerActive by playerManager.isSleepTimerActive.collectAsState()
    val sleepTimerRemainingSeconds by playerManager.sleepTimerRemainingSeconds.collectAsState()
    val sleepTimerEndOfVideo by playerManager.sleepTimerEndOfVideo.collectAsState()
    val availableAudioTracks by playerManager.availableAudioTracks.collectAsState()
    val availableSubtitleTracks by playerManager.availableSubtitleTracks.collectAsState()
    val subtitleOffsetMs by playerManager.subtitleOffsetMs.collectAsState()

    val momentsRepo = AkrooPlayApplication.instance.momentsRepository
    val allMoments by momentsRepo.momentsFlow.collectAsState()
    val videoMoments = remember(currentVideo, allMoments) {
        currentVideo?.let { momentsRepo.getMomentsForVideo(it.id, it.uri.toString()) } ?: emptyList()
    }

    var isAudioOnlyBannerDismissed by remember { mutableStateOf(false) }

    LaunchedEffect(currentVideo) {
        isAudioOnlyBannerDismissed = false
    }

    var areControlsVisible by remember { mutableStateOf(true) }
    var isScrubbing by remember { mutableStateOf(false) }
    var scrubPositionMs by remember { mutableFloatStateOf(0f) }

    var showSpeedDialog by remember { mutableStateOf(false) }
    var showSubtitleDialog by remember { mutableStateOf(false) }
    var showAudioTrackDialog by remember { mutableStateOf(false) }
    var showAudioEffectsDialog by remember { mutableStateOf(false) }
    var showSleepTimerDialog by remember { mutableStateOf(false) }
    var showAspectRatioDialog by remember { mutableStateOf(false) }
    var showVideoMomentsSheet by remember { mutableStateOf(false) }
    var showMoreOptionsSheet by remember { mutableStateOf(false) }
    var isLongPress2xActive by remember { mutableStateOf(false) }

    // Seek Visual Feedback Indicator (-10s / +10s)
    var seekFeedbackSide by remember { mutableStateOf<String?>(null) } // "left" or "right"

    // Aspect Ratio HUD Pill
    var aspectRatioFeedbackText by remember { mutableStateOf<String?>(null) }

    // Moments Feedback & Edit State
    var momentSavedFeedbackText by remember { mutableStateOf<String?>(null) }
    var lastSavedMoment by remember { mutableStateOf<AkrooMoment?>(null) }
    var momentToEditInPlayer by remember { mutableStateOf<AkrooMoment?>(null) }

    // Screen Lock Overlay State & Coroutine Timeout Management
    var isLockOverlayVisible by remember { mutableStateOf(false) }
    var lockedFeedbackNotice by remember { mutableStateOf<String?>(null) }
    var lockOverlayTimeoutJob by remember { mutableStateOf<Job?>(null) }
    var lockNoticeTimeoutJob by remember { mutableStateOf<Job?>(null) }

    val hideLockOverlay: () -> Unit = {
        lockOverlayTimeoutJob?.cancel()
        lockOverlayTimeoutJob = null
        isLockOverlayVisible = false
    }

    val showLockOverlay: () -> Unit = {
        isLockOverlayVisible = true
        lockOverlayTimeoutJob?.cancel()
        lockOverlayTimeoutJob = scope.launch {
            delay(3000L)
            isLockOverlayVisible = false
        }
    }

    val showLockNotice: (String) -> Unit = { message ->
        lockedFeedbackNotice = message
        lockNoticeTimeoutJob?.cancel()
        lockNoticeTimeoutJob = scope.launch {
            delay(3000L)
            lockedFeedbackNotice = null
        }
    }

    val activateScreenLock: () -> Unit = {
        playerManager.setScreenLocked(true)
        areControlsVisible = false
        showLockNotice("Screen Locked")
        showLockOverlay()
    }

    // Gestures State
    var gestureType by remember { mutableStateOf(GestureType.NONE) }
    var gestureLevel by remember { mutableFloatStateOf(0.5f) }
    var isGestureOverlayVisible by remember { mutableStateOf(false) }

    // Seek Swipe Gesture State
    var isSeekOverlayVisible by remember { mutableStateOf(false) }
    var seekDeltaMs by remember { mutableLongStateOf(0L) }
    var seekTargetPositionMs by remember { mutableLongStateOf(0L) }
    var singleTapJob by remember { mutableStateOf<Job?>(null) }
    var lastTapTime by remember { mutableLongStateOf(0L) }
    var lastTapPosition by remember { mutableStateOf(Offset.Zero) }

    val audioManager = remember { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    val maxVolume = remember { audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC) }

    // Subtitle document picker
    val subtitlePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            var fileName = "External Subtitle"
            try {
                context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (nameIdx != -1) {
                            cursor.getString(nameIdx)?.let { fileName = it }
                        }
                    }
                }
            } catch (_: Exception) {}
            playerManager.loadExternalSubtitle(uri, fileName)
        }
    }

    // Check if any dialog or sheet is open
    val isAnyDialogOpen = showSpeedDialog || showSubtitleDialog ||
            showAudioTrackDialog || showAudioEffectsDialog || showSleepTimerDialog || showAspectRatioDialog ||
            showVideoMomentsSheet || showMoreOptionsSheet || (momentToEditInPlayer != null)

    // Auto-hide controls timer based on user preference (0 = never auto-hide)
    LaunchedEffect(areControlsVisible, isScrubbing, isScreenLocked, isAnyDialogOpen, autoHideSeconds) {
        if (areControlsVisible && !isScrubbing && !isScreenLocked && !isAnyDialogOpen && autoHideSeconds > 0) {
            delay(autoHideSeconds * 1000L)
            areControlsVisible = false
        }
    }

    // If screen is unlocked, immediately clear lock overlays and cancel timers
    LaunchedEffect(isScreenLocked) {
        if (!isScreenLocked) {
            hideLockOverlay()
            lockNoticeTimeoutJob?.cancel()
            lockNoticeTimeoutJob = null
            lockedFeedbackNotice = null
        }
    }

    // System Auto-Rotate & Sensor-Based Orientation Management
    fun isAutoRotateEnabled(ctx: Context): Boolean {
        return try {
            Settings.System.getInt(
                ctx.contentResolver,
                Settings.System.ACCELEROMETER_ROTATION,
                0
            ) == 1
        } catch (_: Exception) {
            false
        }
    }

    var isSystemAutoRotateOn by remember { mutableStateOf(isAutoRotateEnabled(context)) }
    var manualOrientationOverride by remember { mutableStateOf<Int?>(null) }

    fun applyPlayerOrientation() {
        val act = activity ?: return
        if (isInPipMode) {
            act.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            return
        }
        if (isScreenLocked) {
            act.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LOCKED
            return
        }
        val override = manualOrientationOverride
        if (override != null) {
            act.requestedOrientation = override
        } else if (isSystemAutoRotateOn) {
            act.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_FULL_SENSOR
        } else {
            act.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_USER_PORTRAIT
        }
    }

    // Monitor system Auto-Rotate setting in real-time
    DisposableEffect(context) {
        val resolver = context.contentResolver
        val autoRotateUri = Settings.System.getUriFor(Settings.System.ACCELEROMETER_ROTATION)
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                super.onChange(selfChange)
                isSystemAutoRotateOn = isAutoRotateEnabled(context)
            }
        }
        try {
            resolver.registerContentObserver(autoRotateUri, false, observer)
        } catch (_: Exception) {}

        onDispose {
            try {
                resolver.unregisterContentObserver(observer)
            } catch (_: Exception) {}
        }
    }

    // Orientation event listener for sensor-based orientation and automatic override recovery
    DisposableEffect(context, isScreenLocked, isSystemAutoRotateOn, manualOrientationOverride) {
        val listener = object : OrientationEventListener(context) {
            override fun onOrientationChanged(orientation: Int) {
                if (orientation == ORIENTATION_UNKNOWN) return
                if (isScreenLocked) return

                if (isSystemAutoRotateOn) {
                    val override = manualOrientationOverride
                    if (override != null) {
                        if (override == ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE &&
                            (orientation in 330..359 || orientation in 0..30)
                        ) {
                            manualOrientationOverride = null
                        } else if (override == ActivityInfo.SCREEN_ORIENTATION_USER_PORTRAIT &&
                            (orientation in 60..120 || orientation in 240..300)
                        ) {
                            manualOrientationOverride = null
                        }
                    }
                }
            }
        }

        if (listener.canDetectOrientation()) {
            listener.enable()
        }

        onDispose {
            listener.disable()
        }
    }

    LaunchedEffect(isScreenLocked, isSystemAutoRotateOn, manualOrientationOverride, isInPipMode) {
        applyPlayerOrientation()
    }

    // Hide system bars in fullscreen & apply player orientation
    DisposableEffect(Unit) {
        val window = activity?.window
        if (window != null) {
            val insetsController = WindowCompat.getInsetsController(window, window.decorView)
            insetsController.hide(WindowInsetsCompat.Type.systemBars())
            insetsController.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        applyPlayerOrientation()

        onDispose {
            lockOverlayTimeoutJob?.cancel()
            lockNoticeTimeoutJob?.cancel()
            playerManager.stopTemporarySpeed()
            window?.let {
                val insetsController = WindowCompat.getInsetsController(it, it.decorView)
                insetsController.show(WindowInsetsCompat.Type.systemBars())
                it.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            playerManager.saveCurrentPosition()
        }
    }

    val handleBack: () -> Unit = {
        playerManager.stopTemporarySpeed()
        playerManager.stopPlayback()
        onBackClick()
    }

    BackHandler {
        if (isScreenLocked) {
            showLockOverlay()
        } else {
            handleBack()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // ExoPlayer Rendering Surface (SurfaceView or TextureView based on preference)
        key(useTextureView) {
            AndroidView<PlayerView>(
                factory = { ctx ->
                    val layoutId = if (useTextureView) {
                        R.layout.view_player_texture
                    } else {
                        R.layout.view_player_surface
                    }
                    val pv = LayoutInflater.from(ctx).inflate(layoutId, null, false) as PlayerView
                    pv.apply {
                        player = playerManager.exoPlayer
                        useController = false
                        resizeMode = aspectRatioMode.resizeMode
                        scaleX = aspectRatioMode.zoomScale
                        scaleY = aspectRatioMode.zoomScale
                        setKeepContentOnPlayerReset(true)
                        setShutterBackgroundColor(android.graphics.Color.TRANSPARENT)
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                    }
                },
                update = { playerView ->
                    if (playerView.player != playerManager.exoPlayer) {
                        playerView.player = playerManager.exoPlayer
                    }
                    playerView.resizeMode = aspectRatioMode.resizeMode
                    playerView.scaleX = aspectRatioMode.zoomScale
                    playerView.scaleY = aspectRatioMode.zoomScale

                    // Apply customized subtitle styling
                    playerView.subtitleView?.let { subView ->
                        try {
                            val fg = android.graphics.Color.parseColor(subFontColor)
                            val bg = android.graphics.Color.parseColor(subBgColor)
                            val style = androidx.media3.ui.CaptionStyleCompat(
                                fg,
                                bg,
                                android.graphics.Color.TRANSPARENT,
                                androidx.media3.ui.CaptionStyleCompat.EDGE_TYPE_OUTLINE,
                                android.graphics.Color.BLACK,
                                null
                            )
                            subView.setStyle(style)
                            subView.setFixedTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, subSizeSp.toFloat())
                            val paddingFrac = (subBottomPadding.toFloat() / 500f).coerceIn(0.02f, 0.25f)
                            subView.setBottomPaddingFraction(paddingFrac)
                        } catch (_: Exception) {}
                    }
                },
                onRelease = { playerView ->
                    playerView.player = null
                },
                onReset = { playerView ->
                    playerView.player = null
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        // Touch & Gesture Interaction Surface (hidden when in PiP)
        if (!isInPipMode) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(
                        areGesturesEnabled,
                        isPlaying,
                        isScreenLocked,
                        isSwipeSeekingEnabled,
                        isVolumeGestureEnabled,
                        isBrightnessGestureEnabled,
                        isDoubleTapSeekEnabled,
                        doubleTapSeekSeconds,
                        isLongPress2xEnabled
                    ) {
                        val touchSlop = viewConfiguration.touchSlop
                        val doubleTapTimeout = 300L
                        val longPressTimeout = 400L

                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            val downPos = down.position
                            val downTime = SystemClock.uptimeMillis()
                            val screenWidth = size.width.toFloat()

                            if (isScreenLocked) {
                                if (!down.isConsumed) {
                                    down.consume()
                                    showLockOverlay()
                                }
                                do {
                                    val event = awaitPointerEvent()
                                    event.changes.forEach { it.consume() }
                                } while (event.changes.any { it.pressed })
                                return@awaitEachGesture
                            }

                            val isCandidateForDoubleTap = (downTime - lastTapTime < doubleTapTimeout) &&
                                    (downPos - lastTapPosition).getDistance() < 120.dp.toPx()

                            var totalDelta = Offset.Zero
                            var isDragging = false
                            var hasMovedPastSlop = false
                            var dragMode = GestureDragMode.NONE
                            var isLongPressActive = false

                            var initialSeekPositionMs = 0L
                            var totalSeekDragX = 0f

                            // Long press detection job (2.0x temporary speed if enabled)
                            val longPressJob = scope.launch {
                                delay(longPressTimeout)
                                if (isLongPress2xEnabled && !isDragging && !hasMovedPastSlop && isPlaying) {
                                    isLongPressActive = true
                                    isLongPress2xActive = true
                                    playerManager.startTemporarySpeed(2.0f)
                                }
                            }

                            try {
                                while (true) {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull { it.id == down.id }
                                        ?: event.changes.firstOrNull()
                                        ?: break
                                    if (!change.pressed) {
                                        break
                                    }

                                    val delta = change.positionChange()
                                    totalDelta += delta

                                    val dx = abs(totalDelta.x)
                                    val dy = abs(totalDelta.y)
                                    val distance = totalDelta.getDistance()

                                    if (distance > touchSlop) {
                                        hasMovedPastSlop = true
                                        longPressJob.cancel()
                                        singleTapJob?.cancel()
                                    }

                                    // Direction classification with strict threshold to ensure one gesture triggers only one action
                                    // and strictly prevent accidental seeking during vertical volume/brightness swipe
                                    if (!isDragging && areGesturesEnabled && hasMovedPastSlop) {
                                        val directionThresholdRatio = 1.4f
                                        val isHorizontalDominant = (dx > touchSlop && dx >= dy * directionThresholdRatio)
                                        val isVerticalDominant = (dy > touchSlop && dy >= dx * directionThresholdRatio)

                                        if (isSwipeSeekingEnabled && isHorizontalDominant) {
                                            dragMode = GestureDragMode.HORIZONTAL_SEEK
                                            isDragging = true
                                            initialSeekPositionMs = playerManager.currentPositionMs.value
                                            totalSeekDragX = totalDelta.x
                                            val dur = playerManager.durationMs.value
                                            val seekWindowMs = when {
                                                dur <= 0L -> 60_000L
                                                dur <= 60_000L -> dur
                                                dur <= 300_000L -> 90_000L
                                                dur <= 1_800_000L -> 180_000L
                                                else -> 300_000L
                                            }
                                            val seekDelta = ((totalSeekDragX / screenWidth) * seekWindowMs).toLong()
                                            val targetMs = (initialSeekPositionMs + seekDelta).coerceIn(0L, dur)
                                            seekDeltaMs = seekDelta
                                            seekTargetPositionMs = targetMs
                                            isSeekOverlayVisible = true
                                        } else if (isVerticalDominant) {
                                            if (isBrightnessGestureEnabled && downPos.x < screenWidth * 0.5f) {
                                                isDragging = true
                                                dragMode = GestureDragMode.VERTICAL_BRIGHTNESS
                                                gestureType = GestureType.BRIGHTNESS
                                                val currentBrightness = activity?.window?.attributes?.screenBrightness ?: 0.5f
                                                val baseBrightness = if (currentBrightness < 0f) 0.5f else currentBrightness
                                                val vDelta = -totalDelta.y / 380f
                                                gestureLevel = (baseBrightness + vDelta).coerceIn(0f, 1f)
                                                activity?.window?.let { win ->
                                                    val lp = win.attributes
                                                    lp.screenBrightness = gestureLevel
                                                    win.attributes = lp
                                                }
                                                isGestureOverlayVisible = true
                                            } else if (isVolumeGestureEnabled && downPos.x >= screenWidth * 0.5f) {
                                                isDragging = true
                                                dragMode = GestureDragMode.VERTICAL_VOLUME
                                                gestureType = GestureType.VOLUME
                                                val currentVol = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
                                                val maxVol = maxVolume.toFloat()
                                                val sysFrac = if (maxVol > 0) currentVol / maxVol else 0.5f
                                                val amp = playerManager.amplificationFraction.value
                                                val baseLevel = if (amp > 1.0f) amp else sysFrac
                                                val vDelta = -totalDelta.y / 380f
                                                gestureLevel = (baseLevel + vDelta).coerceIn(0f, 2.0f)
                                                if (gestureLevel <= 1.0f) {
                                                    playerManager.setVolumeAmplification(1.0f)
                                                    val targetVol = (gestureLevel * maxVolume).roundToInt()
                                                    audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, targetVol, 0)
                                                } else {
                                                    audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, maxVolume, 0)
                                                    playerManager.setVolumeAmplification(gestureLevel)
                                                }
                                                isGestureOverlayVisible = true
                                            }
                                        }
                                    }

                                    if (isDragging) {
                                        change.consume()
                                        when (dragMode) {
                                            GestureDragMode.HORIZONTAL_SEEK -> {
                                                totalSeekDragX += delta.x
                                                val dur = playerManager.durationMs.value
                                                val seekWindowMs = when {
                                                    dur <= 0L -> 60_000L
                                                    dur <= 60_000L -> dur
                                                    dur <= 300_000L -> 90_000L
                                                    dur <= 1_800_000L -> 180_000L
                                                    else -> 300_000L
                                                }
                                                val seekDelta = ((totalSeekDragX / screenWidth) * seekWindowMs).toLong()
                                                val targetMs = (initialSeekPositionMs + seekDelta).coerceIn(0L, dur)
                                                seekDeltaMs = seekDelta
                                                seekTargetPositionMs = targetMs
                                                isSeekOverlayVisible = true
                                            }
                                            GestureDragMode.VERTICAL_BRIGHTNESS -> {
                                                val vDelta = -delta.y / 380f
                                                gestureLevel = (gestureLevel + vDelta).coerceIn(0f, 1f)
                                                activity?.window?.let { win ->
                                                    val lp = win.attributes
                                                    lp.screenBrightness = gestureLevel
                                                    win.attributes = lp
                                                }
                                            }
                                            GestureDragMode.VERTICAL_VOLUME -> {
                                                val vDelta = -delta.y / 380f
                                                gestureLevel = (gestureLevel + vDelta).coerceIn(0f, 2.0f)
                                                if (gestureLevel <= 1.0f) {
                                                    playerManager.setVolumeAmplification(1.0f)
                                                    val targetVol = (gestureLevel * maxVolume).roundToInt()
                                                    audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, targetVol, 0)
                                                } else {
                                                    audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, maxVolume, 0)
                                                    playerManager.setVolumeAmplification(gestureLevel)
                                                }
                                            }
                                            GestureDragMode.NONE -> {}
                                        }
                                    }
                                }
                            } finally {
                                longPressJob.cancel()
                            }

                            if (isLongPressActive) {
                                playerManager.stopTemporarySpeed()
                                scope.launch {
                                    delay(100)
                                    isLongPress2xActive = false
                                }
                            } else if (isDragging) {
                                when (dragMode) {
                                    GestureDragMode.HORIZONTAL_SEEK -> {
                                        playerManager.seekTo(seekTargetPositionMs)
                                        isSeekOverlayVisible = false
                                    }
                                    GestureDragMode.VERTICAL_BRIGHTNESS,
                                    GestureDragMode.VERTICAL_VOLUME -> {
                                        scope.launch {
                                            delay(1000)
                                            isGestureOverlayVisible = false
                                            gestureType = GestureType.NONE
                                        }
                                    }
                                    GestureDragMode.NONE -> {}
                                }
                            } else if (!hasMovedPastSlop) {
                                val upTime = SystemClock.uptimeMillis()
                                if (isCandidateForDoubleTap) {
                                    singleTapJob?.cancel()
                                    singleTapJob = null
                                    lastTapTime = 0L

                                    if (isDoubleTapSeekEnabled) {
                                        val seekStepMs = doubleTapSeekSeconds * 1000L
                                        if (downPos.x < screenWidth * 0.4f) {
                                            playerManager.seekBy(-seekStepMs)
                                            areControlsVisible = true
                                            seekFeedbackSide = "left"
                                            scope.launch {
                                                delay(700)
                                                seekFeedbackSide = null
                                            }
                                        } else if (downPos.x > screenWidth * 0.6f) {
                                            playerManager.seekBy(seekStepMs)
                                            areControlsVisible = true
                                            seekFeedbackSide = "right"
                                            scope.launch {
                                                delay(700)
                                                seekFeedbackSide = null
                                            }
                                        } else {
                                            playerManager.togglePlayPause()
                                        }
                                    } else {
                                        playerManager.togglePlayPause()
                                    }
                                } else {
                                    lastTapTime = upTime
                                    lastTapPosition = downPos

                                    singleTapJob?.cancel()
                                    singleTapJob = scope.launch {
                                        delay(doubleTapTimeout)
                                        areControlsVisible = !areControlsVisible
                                    }
                                }
                            }
                        }
                    }
            )

            // Double Tap Seek Feedback Ripple Pill (Left)
            AnimatedVisibility(
                visible = seekFeedbackSide == "left",
                enter = fadeIn() + scaleIn(),
                exit = fadeOut() + scaleOut(),
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 48.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(CircleShape)
                        .background(NexusDeepSurface.copy(alpha = 0.90f))
                        .border(1.2.dp, NexusRoyalPurple, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.Replay10,
                            contentDescription = null,
                            tint = NexusSoftLavender,
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "-${doubleTapSeekSeconds}s",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        )
                    }
                }
            }

            // Double Tap Seek Feedback Ripple Pill (Right)
            AnimatedVisibility(
                visible = seekFeedbackSide == "right",
                enter = fadeIn() + scaleIn(),
                exit = fadeOut() + scaleOut(),
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 48.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(76.dp)
                        .clip(CircleShape)
                        .background(NexusDeepSurface.copy(alpha = 0.90f))
                        .border(1.2.dp, NexusRoyalPurple, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.Forward10,
                            contentDescription = null,
                            tint = NexusSoftLavender,
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "+${doubleTapSeekSeconds}s",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        )
                    }
                }
            }

            // Gesture Level Overlay (Volume & Brightness Center Popup)
            GestureOverlay(
                gestureType = gestureType,
                levelFraction = gestureLevel,
                visible = isGestureOverlayVisible,
                modifier = Modifier.align(Alignment.Center)
            )

            // Seek Gesture Overlay (Horizontal Swipe Center Popup)
            SeekGestureOverlay(
                visible = isSeekOverlayVisible,
                seekDeltaMs = seekDeltaMs,
                targetPositionMs = seekTargetPositionMs,
                durationMs = durationMs,
                modifier = Modifier.align(Alignment.Center)
            )

            // 2.0X Speed HUD Pill
            AnimatedVisibility(
                visible = isTemporarySpeedActive,
                enter = fadeIn() + scaleIn(),
                exit = fadeOut() + scaleOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 28.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(NexusDeepSurface.copy(alpha = 0.90f))
                        .border(1.2.dp, NexusRoyalPurple, RoundedCornerShape(20.dp))
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FastForward,
                            contentDescription = null,
                            tint = NexusSoftLavender,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "2.0X SPEED",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp,
                                fontSize = 13.sp
                            )
                        )
                    }
                }
            }

            // Aspect Ratio Changed HUD Pill
            AnimatedVisibility(
                visible = aspectRatioFeedbackText != null,
                enter = fadeIn() + scaleIn(),
                exit = fadeOut() + scaleOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 28.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(NexusDeepSurface.copy(alpha = 0.90f))
                        .border(1.2.dp, NexusRoyalPurple, RoundedCornerShape(20.dp))
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.AspectRatio,
                            contentDescription = null,
                            tint = NexusSoftLavender,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Display Mode: ${aspectRatioFeedbackText ?: ""}",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        )
                    }
                }
            }

            // Moment Saved HUD Animation
            AnimatedVisibility(
                visible = momentSavedFeedbackText != null,
                enter = fadeIn() + scaleIn(),
                exit = fadeOut() + scaleOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 28.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(NexusDeepSurface.copy(alpha = 0.92f))
                        .border(1.2.dp, NexusRoyalPurple, RoundedCornerShape(20.dp))
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = NexusSoftLavender,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = momentSavedFeedbackText ?: "✦ Moment Saved!",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        )
                        lastSavedMoment?.let { savedMoment ->
                            Text(
                                text = "• Edit",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = NexusSoftLavender,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                ),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable {
                                        momentToEditInPlayer = savedMoment
                                        momentSavedFeedbackText = null
                                    }
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            // Locked State Feedback Indicator HUD Pill (Disappears automatically after 3s)
            AnimatedVisibility(
                visible = lockedFeedbackNotice != null,
                enter = fadeIn() + scaleIn(initialScale = 0.9f),
                exit = fadeOut() + scaleOut(targetScale = 0.9f),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 28.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(NexusDeepSurface.copy(alpha = 0.90f))
                        .border(1.2.dp, NexusRoyalPurple, RoundedCornerShape(20.dp))
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = NexusSoftLavender,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = lockedFeedbackNotice ?: "Screen Locked",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp
                            )
                        )
                    }
                }
            }

            // Temporary "Tap to unlock" control (Disappears after 3s; tap screen to reveal)
            AnimatedVisibility(
                visible = isScreenLocked && isLockOverlayVisible,
                enter = fadeIn(animationSpec = tween(200)),
                exit = fadeOut(animationSpec = tween(200)),
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 24.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(24.dp))
                        .background(NexusDeepSurface.copy(alpha = 0.92f))
                        .border(1.2.dp, NexusRoyalPurple, RoundedCornerShape(24.dp))
                        .clickable {
                            playerManager.setScreenLocked(false)
                            areControlsVisible = true
                            hideLockOverlay()
                            lockedFeedbackNotice = null
                        }
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(NexusRoyalPurple.copy(alpha = 0.28f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = "Unlock Screen",
                                tint = NexusSoftLavender,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Tap to unlock",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = NexusPrimaryText,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.5.sp
                            )
                        )
                    }
                }
            }

            // Video Player Custom Controls Overlay (Hidden when locked)
            AnimatedVisibility(
                visible = areControlsVisible && !isScreenLocked,
                enter = fadeIn(animationSpec = tween(150)),
                exit = fadeOut(animationSpec = tween(200)),
                modifier = Modifier.fillMaxSize()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.38f))
                ) {
                    // TOP SECTION: Back Button, Video Title, Save Moment & More Options
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        NexusAmoledBlack.copy(alpha = 0.92f),
                                        NexusAmoledBlack.copy(alpha = 0.55f),
                                        Color.Transparent
                                    )
                                )
                            )
                            .padding(horizontal = 18.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Back Action Button
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(NexusDeepSurface)
                                .border(1.dp, NexusBorder, CircleShape)
                                .clickable(onClick = handleBack),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = NexusPrimaryText,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        // Current Video Title and Details
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = currentVideo?.title ?: "Video",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = NexusPrimaryText,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.5.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            currentVideo?.let { v ->
                                Spacer(modifier = Modifier.height(2.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = v.folderName,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            color = NexusSecondaryText,
                                            fontSize = 11.sp
                                        )
                                    )
                                    if (v.displayResolution.isNotBlank() && v.displayResolution != "Video") {
                                        Text(
                                            text = "•",
                                            style = MaterialTheme.typography.bodySmall.copy(color = NexusSecondaryText)
                                        )
                                        Text(
                                            text = v.displayResolution,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                color = NexusSoftLavender,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 10.5.sp
                                            )
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        // Save Moment Shortcut (AKROO MOMENTS)
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(NexusDeepSurface)
                                .border(1.dp, NexusBorder, CircleShape)
                                .clickable {
                                    val video = currentVideo
                                    if (video != null) {
                                        val pos = currentPositionMs
                                        val dur = durationMs
                                        scope.launch {
                                            val moment = AkrooPlayApplication.instance.momentsRepository.saveMoment(
                                                video = video,
                                                positionMs = pos,
                                                durationMs = dur
                                            )
                                            lastSavedMoment = moment
                                            momentSavedFeedbackText = "✦ Moment Saved! • ${VideoItem.formatDuration(pos)}"
                                            delay(3000)
                                            if (momentSavedFeedbackText?.startsWith("✦ Moment Saved!") == true) {
                                                momentSavedFeedbackText = null
                                            }
                                        }
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = "Save Moment",
                                tint = NexusSoftLavender,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        // More Options / Quick Settings Menu
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(NexusDeepSurface)
                                .border(1.dp, NexusBorder, CircleShape)
                                .clickable { showMoreOptionsSheet = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MoreVert,
                                contentDescription = "More Options",
                                tint = NexusMetallicSilver,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // COMPACT LEFT SIDE SCREEN LOCK BUTTON
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(start = 20.dp)
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(NexusDeepSurface.copy(alpha = 0.88f))
                            .border(1.2.dp, NexusRoyalPurple, CircleShape)
                            .clickable {
                                activateScreenLock()
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LockOpen,
                            contentDescription = "Lock Screen",
                            tint = NexusRoyalPurple,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // CENTER SECTION CONTROLS (Previous, Rewind 10s, Play/Pause, Forward 10s, Next)
                    Row(
                        modifier = Modifier.align(Alignment.Center),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        // Previous Video
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(NexusDeepSurface.copy(alpha = 0.75f))
                                .border(1.dp, NexusBorder, CircleShape)
                                .clickable(
                                    enabled = playerManager.hasPrevious(),
                                    onClick = { playerManager.playPrevious() }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SkipPrevious,
                                contentDescription = "Previous",
                                tint = if (playerManager.hasPrevious()) NexusPrimaryText else NexusSecondaryText.copy(alpha = 0.35f),
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        // Rewind 10s
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(NexusDeepSurface.copy(alpha = 0.75f))
                                .border(1.dp, NexusBorder, CircleShape)
                                .clickable { playerManager.seekBy(-10_000L) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Replay10,
                                contentDescription = "Rewind 10s",
                                tint = NexusSoftLavender,
                                modifier = Modifier.size(26.dp)
                            )
                        }

                        // Main Hero Play / Pause or Buffering Spinner
                        if (playbackState == Player.STATE_BUFFERING) {
                            Box(
                                modifier = Modifier
                                    .size(70.dp)
                                    .clip(CircleShape)
                                    .background(NexusElevatedSurface)
                                    .border(1.2.dp, NexusRoyalPurple.copy(alpha = 0.6f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    color = NexusRoyalPurple,
                                    strokeWidth = 3.5.dp,
                                    modifier = Modifier.size(38.dp)
                                )
                            }
                        } else {
                            val playInteraction = remember { MutableInteractionSource() }
                            val isPlayPressed by playInteraction.collectIsPressedAsState()
                            val playScale by animateFloatAsState(
                                targetValue = if (isPlayPressed) 0.94f else 1.0f,
                                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                label = "nexus_play_btn_scale"
                            )

                            Box(
                                modifier = Modifier
                                    .size(70.dp)
                                    .graphicsLayer {
                                        scaleX = playScale
                                        scaleY = playScale
                                    }
                                    .clip(CircleShape)
                                    .background(NexusRoyalPurple)
                                    .clickable(
                                        interactionSource = playInteraction,
                                        indication = null,
                                        onClick = { playerManager.togglePlayPause() }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (isPlaying) "Pause" else "Play",
                                    tint = Color.White,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                        }

                        // Fast Forward 10s
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(NexusDeepSurface.copy(alpha = 0.75f))
                                .border(1.dp, NexusBorder, CircleShape)
                                .clickable { playerManager.seekBy(10_000L) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Forward10,
                                contentDescription = "Forward 10s",
                                tint = NexusSoftLavender,
                                modifier = Modifier.size(26.dp)
                            )
                        }

                        // Next Video
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(NexusDeepSurface.copy(alpha = 0.75f))
                                .border(1.dp, NexusBorder, CircleShape)
                                .clickable(
                                    enabled = playerManager.hasNext(),
                                    onClick = { playerManager.playNext() }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SkipNext,
                                contentDescription = "Next",
                                tint = if (playerManager.hasNext()) NexusPrimaryText else NexusSecondaryText.copy(alpha = 0.35f),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    // BOTTOM SECTION: Progress Slider, Timeline Text & Action Shortcuts
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        NexusAmoledBlack.copy(alpha = 0.65f),
                                        NexusAmoledBlack.copy(alpha = 0.96f)
                                    )
                                )
                            )
                            .padding(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 14.dp)
                    ) {
                        // Premium Timeline Progress Slider with Layered Buffered Track
                        val totalDuration = durationMs.toFloat().coerceAtLeast(1f)
                        val sliderValue = if (isScrubbing) scrubPositionMs else currentPositionMs.toFloat().coerceIn(0f, totalDuration)
                        val bufferedFraction = if (totalDuration > 0f) {
                            (bufferedPositionMs.toFloat() / totalDuration).coerceIn(0f, 1f)
                        } else 0f

                        Slider(
                            value = sliderValue,
                            onValueChange = { newVal ->
                                isScrubbing = true
                                scrubPositionMs = newVal
                            },
                            onValueChangeFinished = {
                                playerManager.seekTo(scrubPositionMs.toLong())
                                isScrubbing = false
                            },
                            valueRange = 0f..totalDuration,
                            colors = SliderDefaults.colors(
                                thumbColor = NexusRoyalPurple,
                                activeTrackColor = NexusRoyalPurple,
                                inactiveTrackColor = Color.Transparent
                            ),
                            thumb = {
                                val thumbScale by animateFloatAsState(
                                    targetValue = if (isScrubbing) 1.25f else 1.0f,
                                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                    label = "nexus_thumb_scale"
                                )
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .graphicsLayer {
                                            scaleX = thumbScale
                                            scaleY = thumbScale
                                        }
                                        .clip(CircleShape)
                                        .background(NexusRoyalPurple)
                                        .border(1.5.dp, Color.White, CircleShape)
                                )
                            },
                            track = { sliderState ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(4.dp),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    // Inactive base track
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(3.5.dp)
                                            .clip(RoundedCornerShape(2.dp))
                                            .background(NexusElevatedSurface)
                                    )

                                    // Buffered progress track
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(fraction = bufferedFraction)
                                            .height(3.5.dp)
                                            .clip(RoundedCornerShape(2.dp))
                                            .background(NexusSoftLavender.copy(alpha = 0.38f))
                                    )

                                    // Active played track
                                    val activeFraction = if (totalDuration > 0f) {
                                        (sliderState.value / totalDuration).coerceIn(0f, 1f)
                                    } else 0f
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(fraction = activeFraction)
                                            .height(3.5.dp)
                                            .clip(RoundedCornerShape(2.dp))
                                            .background(NexusRoyalPurple)
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Timeline and Shortcut Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            val displayCurrent = if (isScrubbing) scrubPositionMs.toLong() else currentPositionMs

                            // Compact Duration Text on One Line (13-14sp)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(top = 2.dp)
                            ) {
                                Text(
                                    text = VideoItem.formatDuration(displayCurrent),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = NexusPrimaryText,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp
                                    )
                                )
                                Text(
                                    text = " / ${VideoItem.formatDuration(durationMs)}",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = NexusSecondaryText,
                                        fontWeight = FontWeight.Normal,
                                        fontSize = 13.5.sp
                                    )
                                )

                                if (playbackSpeed != 1.0f) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(NexusElevatedSurface)
                                            .border(0.6.dp, NexusBorder, RoundedCornerShape(6.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = "${playbackSpeed}x",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = NexusRoyalPurple,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 10.5.sp
                                            )
                                        )
                                    }
                                }

                                if (isSleepTimerActive) {
                                    val timerLabel = if (sleepTimerEndOfVideo) "Sleep: End" else {
                                        val mins = (sleepTimerRemainingSeconds ?: 0L) / 60
                                        "Sleep: ${mins}m"
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(NexusElevatedSurface)
                                            .border(0.6.dp, NexusBorder, RoundedCornerShape(6.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = timerLabel,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = NexusSoftLavender,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 10.5.sp
                                            )
                                        )
                                    }
                                }
                            }

                            // Quick Shortcuts: Audio Settings, Subtitles, Speed, Fullscreen/Rotate
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                // Audio Track Shortcut
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(NexusDeepSurface)
                                        .border(0.8.dp, NexusBorder, CircleShape)
                                        .clickable { showAudioTrackDialog = true },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Audiotrack,
                                        contentDescription = "Audio Track",
                                        tint = if (availableAudioTracks.size > 1) NexusRoyalPurple else NexusMetallicSilver,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }

                                // Subtitle Shortcut
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(NexusDeepSurface)
                                        .border(0.8.dp, NexusBorder, CircleShape)
                                        .clickable { showSubtitleDialog = true },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ClosedCaption,
                                        contentDescription = "Subtitles",
                                        tint = if (isSubtitleEnabled && (activeSubtitleName != null || availableSubtitleTracks.any { it.isSelected })) NexusRoyalPurple else NexusMetallicSilver,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }

                                // Playback Speed Shortcut
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(NexusDeepSurface)
                                        .border(0.8.dp, NexusBorder, CircleShape)
                                        .clickable { showSpeedDialog = true },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Speed,
                                        contentDescription = "Playback Speed",
                                        tint = if (playbackSpeed != 1.0f) NexusRoyalPurple else NexusMetallicSilver,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }

                                // Dedicated Display Mode Shortcut (High Priority)
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(if (aspectRatioMode != com.akroo.play.player.AspectRatioMode.FIT) NexusElevatedSurface else NexusDeepSurface)
                                        .border(
                                            0.8.dp,
                                            if (aspectRatioMode != com.akroo.play.player.AspectRatioMode.FIT) NexusRoyalPurple else NexusBorder,
                                            CircleShape
                                        )
                                        .clickable { showAspectRatioDialog = true },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AspectRatio,
                                        contentDescription = "Display Mode",
                                        tint = if (aspectRatioMode != com.akroo.play.player.AspectRatioMode.FIT) NexusRoyalPurple else NexusMetallicSilver,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }

                                // Fullscreen / Orientation Toggle
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(NexusDeepSurface)
                                        .border(0.8.dp, NexusBorder, CircleShape)
                                        .clickable {
                                            if (activity != null) {
                                                val isLandscape = activity.resources.configuration.orientation ==
                                                        Configuration.ORIENTATION_LANDSCAPE
                                                manualOrientationOverride = if (isLandscape) {
                                                    ActivityInfo.SCREEN_ORIENTATION_USER_PORTRAIT
                                                } else {
                                                    ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                                                }
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ScreenRotation,
                                        contentDescription = "Rotate Screen",
                                        tint = NexusMetallicSilver,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Unsupported Video Codec / Audio-Only Notification Banner
            if (isVideoTrackUnsupported && !hasRenderedFirstFrame && !isAudioOnlyBannerDismissed) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(NexusDeepSurface.copy(alpha = 0.95f))
                        .border(1.dp, NexusBorder, RoundedCornerShape(22.dp))
                        .padding(24.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth(0.9f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(NexusElevatedSurface)
                                .border(1.dp, NexusRoyalPurple.copy(alpha = 0.6f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Headphones,
                                contentDescription = null,
                                tint = NexusSoftLavender,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Audio Only Playback",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = NexusPrimaryText,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "This video's visual stream (${unsupportedTrackDetails ?: "codec"}) is not supported by your device decoders. Audio playback is active.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = NexusSecondaryText,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                lineHeight = 18.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                onClick = { isAudioOnlyBannerDismissed = true },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Listen", color = NexusPrimaryText)
                            }
                            if (!useTextureView) {
                                Button(
                                    onClick = {
                                        prefs.useTextureView = true
                                        playerManager.retryCurrentVideo()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = NexusRoyalPurple),
                                    modifier = Modifier.weight(1.3f)
                                ) {
                                    Text("Try TextureView", maxLines = 1)
                                }
                            }
                            Button(
                                onClick = handleBack,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White.copy(alpha = 0.12f)
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Back", color = NexusPrimaryText)
                            }
                        }
                    }
                }
            } else if (errorMessage != null && (!isVideoTrackUnsupported || !isPlaying)) {
                // Fatal Playback Error
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(NexusDeepSurface.copy(alpha = 0.95f))
                        .border(1.dp, NexusBorder, RoundedCornerShape(22.dp))
                        .padding(24.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth(0.9f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Warning,
                            contentDescription = null,
                            tint = StatusError,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Playback Error",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = NexusPrimaryText,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = errorMessage ?: "",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = NexusSecondaryText,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                lineHeight = 18.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (!useTextureView) {
                                Button(
                                    onClick = {
                                        prefs.useTextureView = true
                                        playerManager.retryCurrentVideo()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = NexusRoyalPurple),
                                    modifier = Modifier.weight(1.3f)
                                ) {
                                    Text("Try TextureView", maxLines = 1)
                                }
                            }
                            Button(
                                onClick = handleBack,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (useTextureView) NexusRoyalPurple else Color.White.copy(alpha = 0.15f)
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Go Back", color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }

    // More Options Modal Sheet
    if (showMoreOptionsSheet) {
        val sleepText = if (sleepTimerEndOfVideo) "End of Video" else {
            val mins = (sleepTimerRemainingSeconds ?: 0L) / 60
            if (mins > 0) "${mins}m left" else null
        }
        val isPipSupported = activity != null && PictureInPictureHelper.isPipSupported(activity)

        PlayerMoreOptionsSheet(
            isSleepTimerActive = isSleepTimerActive,
            sleepTimerText = sleepText,
            isPipSupported = isPipSupported,
            momentsCount = videoMoments.size,
            useTextureView = useTextureView,
            isAudioBoostActive = (amplificationFraction > 1.01f) || prefs.isEqualizerEnabledFlow.collectAsState().value || (prefs.bassBoostStrengthFlow.collectAsState().value > 0),
            onOpenAudioEffects = { showAudioEffectsDialog = true },
            onSelectSleepTimer = { showSleepTimerDialog = true },
            onEnterPip = {
                if (activity != null) {
                    val w = currentVideo?.width ?: 16
                    val h = currentVideo?.height ?: 9
                    PictureInPictureHelper.enterPictureInPicture(activity, isPlaying, w, h)
                }
            },
            onOpenMoments = { showVideoMomentsSheet = true },
            onToggleRenderer = {
                prefs.useTextureView = !useTextureView
            },
            onLockScreen = {
                activateScreenLock()
            },
            onDismiss = { showMoreOptionsSheet = false }
        )
    }

    // Playback Speed Selection Modal Sheet
    if (showSpeedDialog) {
        SpeedSelectionDialog(
            currentSpeed = playbackSpeed,
            onSpeedSelected = { newSpeed ->
                playerManager.setPlaybackSpeed(newSpeed)
            },
            onDismiss = { showSpeedDialog = false }
        )
    }

    // Display Mode Selection Modal Sheet
    if (showAspectRatioDialog) {
        AspectRatioSelectionDialog(
            currentMode = aspectRatioMode,
            onSelectMode = { newMode ->
                playerManager.setAspectRatio(newMode)
                aspectRatioFeedbackText = newMode.displayName
                scope.launch {
                    delay(1800)
                    if (aspectRatioFeedbackText == newMode.displayName) {
                        aspectRatioFeedbackText = null
                    }
                }
            },
            onDismiss = { showAspectRatioDialog = false }
        )
    }

    // Audio Track Selection Modal Sheet
    if (showAudioTrackDialog) {
        AudioTrackSelectionDialog(
            availableTracks = availableAudioTracks,
            onSelectTrack = { track ->
                playerManager.selectAudioTrack(track)
            },
            onOpenAudioEffects = { showAudioEffectsDialog = true },
            onDismiss = { showAudioTrackDialog = false }
        )
    }

    // In-Player Audio Studio (Boost, EQ & Bass Boost) Sheet
    if (showAudioEffectsDialog) {
        val eqEnabled by prefs.isEqualizerEnabledFlow.collectAsState()
        val eqPreset by prefs.equalizerPresetFlow.collectAsState()
        val bassStrength by prefs.bassBoostStrengthFlow.collectAsState()
        val presets = remember { playerManager.audioEffectManager.getPresets() }

        PlayerAudioEffectsSheet(
            amplificationFraction = amplificationFraction,
            isEqualizerEnabled = eqEnabled,
            equalizerPreset = eqPreset,
            presets = presets,
            bassBoostStrength = bassStrength,
            onAmplificationChange = { frac ->
                playerManager.setVolumeAmplification(frac)
            },
            onEqualizerToggle = { enabled ->
                prefs.setEqualizerEnabled(enabled)
                playerManager.audioEffectManager.setEqualizerEnabled(enabled)
            },
            onSelectPreset = { idx ->
                prefs.setEqualizerPreset(idx)
                playerManager.audioEffectManager.usePreset(idx.toShort())
            },
            onBassBoostChange = { strength ->
                prefs.setBassBoostStrength(strength)
                playerManager.audioEffectManager.setBassBoost(strength)
            },
            onDismiss = { showAudioEffectsDialog = false }
        )
    }

    // Sleep Timer Modal Sheet
    if (showSleepTimerDialog) {
        SleepTimerDialog(
            isActive = isSleepTimerActive,
            remainingSeconds = sleepTimerRemainingSeconds,
            isEndOfVideo = sleepTimerEndOfVideo,
            onStartTimer = { mins ->
                playerManager.startSleepTimer(mins)
            },
            onStartEndOfVideo = {
                playerManager.startSleepTimerEndOfVideo()
            },
            onCancelTimer = {
                playerManager.cancelSleepTimer()
            },
            onDismiss = { showSleepTimerDialog = false }
        )
    }

    // Subtitle Selection & Sync Modal Sheet
    if (showSubtitleDialog) {
        SubtitleSelectionDialog(
            availableTracks = availableSubtitleTracks,
            activeSubtitleName = activeSubtitleName,
            isSubtitleEnabled = isSubtitleEnabled,
            subtitleOffsetMs = subtitleOffsetMs,
            onSelectTrack = { track ->
                playerManager.selectSubtitleTrack(track)
            },
            onDisableSubtitle = { playerManager.disableSubtitles() },
            onOffsetChanged = { newOffset ->
                playerManager.setSubtitleOffset(newOffset)
            },
            onPickExternalSubtitle = {
                subtitlePickerLauncher.launch(
                    arrayOf(
                        "application/x-subrip",
                        "text/vtt",
                        "text/plain",
                        "*/*"
                    )
                )
            },
            onDismiss = { showSubtitleDialog = false }
        )
    }

    // Moment Edit Dialog within Player
    momentToEditInPlayer?.let { moment ->
        EditMomentDialog(
            moment = moment,
            onDismiss = { momentToEditInPlayer = null },
            onSave = { newName, newCategory ->
                scope.launch {
                    AkrooPlayApplication.instance.momentsRepository.updateMoment(moment.id, newName, newCategory)
                    momentToEditInPlayer = null
                    momentSavedFeedbackText = "✦ Moment Updated!"
                    delay(2000)
                    if (momentSavedFeedbackText == "✦ Moment Updated!") {
                        momentSavedFeedbackText = null
                    }
                }
            }
        )
    }

    // Video Moments Sheet for current video (Smart Play & AKROO MOMENTS)
    if (showVideoMomentsSheet && currentVideo != null) {
        VideoMomentsSheet(
            video = currentVideo!!,
            moments = videoMoments,
            currentPositionMs = currentPositionMs,
            onMomentClick = { moment ->
                playerManager.seekTo(moment.positionMs)
                showVideoMomentsSheet = false
            },
            onSaveCurrentMoment = {
                val video = currentVideo
                if (video != null) {
                    val pos = currentPositionMs
                    val dur = durationMs
                    scope.launch {
                        val moment = AkrooPlayApplication.instance.momentsRepository.saveMoment(
                            video = video,
                            positionMs = pos,
                            durationMs = dur
                        )
                        lastSavedMoment = moment
                        momentSavedFeedbackText = "✦ Moment Saved! • ${VideoItem.formatDuration(pos)}"
                    }
                }
            },
            onDeleteMoment = { moment ->
                scope.launch {
                    AkrooPlayApplication.instance.momentsRepository.deleteMoment(moment.id)
                }
            },
            onDismiss = { showVideoMomentsSheet = false }
        )
    }
}
