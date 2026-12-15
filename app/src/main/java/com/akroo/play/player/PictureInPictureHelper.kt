package com.akroo.play.player

import android.app.Activity
import android.app.PendingIntent
import android.app.PictureInPictureParams
import android.app.RemoteAction
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.drawable.Icon
import android.os.Build
import android.util.Rational
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import com.akroo.play.R

object PictureInPictureHelper {

    const val ACTION_PIP_CONTROL = "com.akroo.play.PIP_CONTROL"
    const val EXTRA_CONTROL_TYPE = "control_type"
    const val CONTROL_PLAY_PAUSE = 1
    const val CONTROL_FORWARD = 2
    const val CONTROL_REWIND = 3

    fun isPipSupported(context: Context): Boolean {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                context.packageManager.hasSystemFeature(PackageManager.FEATURE_PICTURE_IN_PICTURE)
    }

    fun enterPictureInPicture(
        activity: Activity,
        isPlaying: Boolean,
        videoWidth: Int = 16,
        videoHeight: Int = 9
    ): Boolean {
        if (!isPipSupported(activity)) return false

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val params = buildPipParams(activity, isPlaying, videoWidth, videoHeight)
            return try {
                activity.enterPictureInPictureMode(params)
            } catch (_: Exception) {
                false
            }
        }
        return false
    }

    fun updatePictureInPictureActions(
        activity: Activity,
        isPlaying: Boolean,
        videoWidth: Int = 16,
        videoHeight: Int = 9,
        autoEnterEnabled: Boolean = true
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && isPipSupported(activity)) {
            try {
                val params = buildPipParams(activity, isPlaying, videoWidth, videoHeight, autoEnterEnabled)
                activity.setPictureInPictureParams(params)
            } catch (_: Exception) {}
        }
    }

    fun updateAutoEnterEnabled(
        activity: Activity,
        autoEnterEnabled: Boolean,
        videoWidth: Int = 16,
        videoHeight: Int = 9
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && isPipSupported(activity)) {
            try {
                val params = buildPipParams(activity, true, videoWidth, videoHeight, autoEnterEnabled)
                activity.setPictureInPictureParams(params)
            } catch (_: Exception) {}
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun buildPipParams(
        activity: Activity,
        isPlaying: Boolean,
        videoWidth: Int,
        videoHeight: Int,
        autoEnterEnabled: Boolean = true
    ): PictureInPictureParams {
        val builder = PictureInPictureParams.Builder()

        // Calculate aspect ratio clamped to Android limits (1:2.39 to 2.39:1)
        val w = if (videoWidth > 0) videoWidth else 16
        val h = if (videoHeight > 0) videoHeight else 9
        val ratio = (w.toFloat() / h.toFloat()).coerceIn(0.4184f, 2.39f)
        val num = (ratio * 1000).toInt()
        val den = 1000
        builder.setAspectRatio(Rational(num, den))

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            builder.setAutoEnterEnabled(autoEnterEnabled)
            builder.setSeamlessResizeEnabled(true)
        }

        // Build PiP actions
        val actions = mutableListOf<RemoteAction>()

        // Rewind 10s
        val rewindIntent = Intent(ACTION_PIP_CONTROL).apply {
            setPackage(activity.packageName)
            putExtra(EXTRA_CONTROL_TYPE, CONTROL_REWIND)
        }
        val rewindPending = PendingIntent.getBroadcast(
            activity,
            CONTROL_REWIND,
            rewindIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val rewindIcon = Icon.createWithResource(activity, android.R.drawable.ic_media_rew)
        actions.add(RemoteAction(rewindIcon, activity.getString(R.string.pip_replay), "", rewindPending))

        // Play/Pause
        val playPauseIntent = Intent(ACTION_PIP_CONTROL).apply {
            setPackage(activity.packageName)
            putExtra(EXTRA_CONTROL_TYPE, CONTROL_PLAY_PAUSE)
        }
        val playPausePending = PendingIntent.getBroadcast(
            activity,
            CONTROL_PLAY_PAUSE,
            playPauseIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val playPauseIcon = if (isPlaying) {
            Icon.createWithResource(activity, android.R.drawable.ic_media_pause)
        } else {
            Icon.createWithResource(activity, android.R.drawable.ic_media_play)
        }
        val playPauseTitle = if (isPlaying) {
            activity.getString(R.string.pip_pause)
        } else {
            activity.getString(R.string.pip_play)
        }
        actions.add(RemoteAction(playPauseIcon, playPauseTitle, "", playPausePending))

        // Forward 10s
        val forwardIntent = Intent(ACTION_PIP_CONTROL).apply {
            setPackage(activity.packageName)
            putExtra(EXTRA_CONTROL_TYPE, CONTROL_FORWARD)
        }
        val forwardPending = PendingIntent.getBroadcast(
            activity,
            CONTROL_FORWARD,
            forwardIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val forwardIcon = Icon.createWithResource(activity, android.R.drawable.ic_media_ff)
        actions.add(RemoteAction(forwardIcon, activity.getString(R.string.pip_forward), "", forwardPending))

        builder.setActions(actions)

        return builder.build()
    }
}
