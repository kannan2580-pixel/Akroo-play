package com.akroo.play.media

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import com.akroo.play.data.model.VideoItem

object VideoActionHelper {

    fun shareVideo(context: Context, video: VideoItem) {
        try {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "video/*"
                putExtra(Intent.EXTRA_STREAM, video.uri)
                putExtra(Intent.EXTRA_TITLE, video.title)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Share ${video.title}"))
        } catch (e: Exception) {
            Toast.makeText(context, "Could not share video: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }

    fun requestDeleteVideo(
        context: Context,
        video: VideoItem,
        systemDeleteLauncher: ActivityResultLauncher<IntentSenderRequest>,
        onFallbackConfirmRequired: (VideoItem) -> Unit
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            try {
                val pendingIntent = MediaStore.createDeleteRequest(
                    context.contentResolver,
                    listOf(video.uri)
                )
                val request = IntentSenderRequest.Builder(pendingIntent.intentSender).build()
                systemDeleteLauncher.launch(request)
            } catch (e: Exception) {
                // Fallback to legacy dialog if createDeleteRequest throws
                onFallbackConfirmRequired(video)
            }
        } else {
            // Android 10 and below: require explicit confirmation dialog before calling contentResolver.delete
            onFallbackConfirmRequired(video)
        }
    }

    fun executeDirectDelete(context: Context, video: VideoItem): Boolean {
        return try {
            val deleted = context.contentResolver.delete(video.uri, null, null)
            deleted > 0
        } catch (e: Exception) {
            Toast.makeText(context, "Could not delete video: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            false
        }
    }
}
