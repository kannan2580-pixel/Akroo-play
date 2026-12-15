package com.akroo.play

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import com.akroo.play.media.MediaRepository
import com.akroo.play.player.AkrooPlayerManager
import com.akroo.play.player.PictureInPictureHelper
import com.akroo.play.ui.AkrooPlayApp

data class ExternalVideoRequest(
    val id: Long,
    val uri: Uri
)

class MainActivity : ComponentActivity() {

    private lateinit var mediaRepository: MediaRepository
    private lateinit var playerManager: AkrooPlayerManager

    private var isInPipMode by mutableStateOf(false)
    private var isPlayerScreenActive by mutableStateOf(false)
    private var isPipReceiverRegistered = false
    private var pendingExternalVideoRequest by mutableStateOf<ExternalVideoRequest?>(null)
    private var externalRequestCounter = 0L

    private val pipReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == PictureInPictureHelper.ACTION_PIP_CONTROL) {
                when (intent.getIntExtra(PictureInPictureHelper.EXTRA_CONTROL_TYPE, 0)) {
                    PictureInPictureHelper.CONTROL_PLAY_PAUSE -> {
                        playerManager.togglePlayPause()
                    }
                    PictureInPictureHelper.CONTROL_FORWARD -> {
                        playerManager.seekBy(10_000L)
                    }
                    PictureInPictureHelper.CONTROL_REWIND -> {
                        playerManager.seekBy(-10_000L)
                    }
                }
                // Update actions in PiP mode
                val video = playerManager.currentVideo.value
                val w = video?.width ?: 16
                val h = video?.height ?: 9
                PictureInPictureHelper.updatePictureInPictureActions(
                    this@MainActivity,
                    playerManager.exoPlayer.isPlaying,
                    w,
                    h
                )
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)

        mediaRepository = MediaRepository(this)
        playerManager = AkrooPlayerManager(this, lifecycleScope)

        // Register PiP action receiver safely with RECEIVER_NOT_EXPORTED
        val filter = IntentFilter(PictureInPictureHelper.ACTION_PIP_CONTROL)
        ContextCompat.registerReceiver(
            this,
            pipReceiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        isPipReceiverRegistered = true

        handleIncomingIntent(intent)

        setContent {
            AkrooPlayApp(
                playerManager = playerManager,
                mediaRepository = mediaRepository,
                isInPipMode = isInPipMode,
                externalVideoRequest = pendingExternalVideoRequest,
                onExternalVideoHandled = { handledId ->
                    if (pendingExternalVideoRequest?.id == handledId) {
                        pendingExternalVideoRequest = null
                    }
                },
                onPlayerScreenActive = { active ->
                    isPlayerScreenActive = active
                    val prefs = AkrooPlayApplication.instance.preferencesManager
                    val canAutoEnter = active && playerManager.isPlaying.value && prefs.isPipEnabled
                    val video = playerManager.currentVideo.value
                    val w = video?.width ?: 16
                    val h = video?.height ?: 9
                    PictureInPictureHelper.updateAutoEnterEnabled(
                        this@MainActivity,
                        canAutoEnter,
                        w,
                        h
                    )
                }
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        val uri: Uri? = intent?.data
        if (intent?.action == Intent.ACTION_VIEW && uri != null) {
            externalRequestCounter += 1L
            pendingExternalVideoRequest = ExternalVideoRequest(
                id = externalRequestCounter,
                uri = uri
            )
            // Clear intent data so activity recreation does not re-trigger the same request
            intent.data = null
        }
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        val prefs = AkrooPlayApplication.instance.preferencesManager
        // If playing video on the active player screen and PiP is enabled, enter PiP mode
        if (isPlayerScreenActive && playerManager.exoPlayer.isPlaying && prefs.isPipEnabled) {
            val video = playerManager.currentVideo.value
            val w = video?.width ?: 16
            val h = video?.height ?: 9
            PictureInPictureHelper.enterPictureInPicture(this, true, w, h)
        }
    }

    override fun onPictureInPictureModeChanged(
        isInPictureInPictureMode: Boolean,
        newConfig: Configuration
    ) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        isInPipMode = isInPictureInPictureMode
        if (isInPictureInPictureMode) {
            requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        } else if (isPlayerScreenActive) {
            val isAutoRotateOn = try {
                android.provider.Settings.System.getInt(
                    contentResolver,
                    android.provider.Settings.System.ACCELEROMETER_ROTATION,
                    0
                ) == 1
            } catch (_: Exception) {
                false
            }
            requestedOrientation = if (isAutoRotateOn) {
                ActivityInfo.SCREEN_ORIENTATION_FULL_SENSOR
            } else {
                ActivityInfo.SCREEN_ORIENTATION_USER_PORTRAIT
            }
        }
        val video = playerManager.currentVideo.value
        val w = video?.width ?: 16
        val h = video?.height ?: 9
        PictureInPictureHelper.updatePictureInPictureActions(
            this,
            playerManager.exoPlayer.isPlaying,
            w,
            h
        )
    }

    override fun onPause() {
        super.onPause()
        if (!isInPictureInPictureMode) {
            playerManager.pause()
            playerManager.saveCurrentPosition()
        }
    }

    override fun onStop() {
        super.onStop()
        if (!isInPictureInPictureMode) {
            playerManager.pause()
            playerManager.saveCurrentPosition()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (isPipReceiverRegistered) {
            try {
                unregisterReceiver(pipReceiver)
            } catch (_: Exception) {}
            isPipReceiverRegistered = false
        }
        playerManager.release()
    }
}
