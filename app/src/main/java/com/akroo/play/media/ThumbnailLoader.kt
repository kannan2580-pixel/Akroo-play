package com.akroo.play.media

import android.content.ContentResolver
import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.util.LruCache
import android.util.Size
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object ThumbnailLoader {

    // 20% of available memory for thumbnail cache
    private val maxMemory = (Runtime.getRuntime().maxMemory() / 1024).toInt()
    private val cacheSize = maxMemory / 8

    private val memoryCache = object : LruCache<String, Bitmap>(cacheSize) {
        override fun sizeOf(key: String, bitmap: Bitmap): Int {
            return bitmap.byteCount / 1024
        }
    }

    suspend fun loadThumbnail(
        context: Context,
        uri: Uri,
        width: Int = 320,
        height: Int = 180
    ): Bitmap? = withContext(Dispatchers.IO) {
        val cacheKey = "${uri}_${width}x${height}"
        memoryCache.get(cacheKey)?.let { return@withContext it }

        val bitmap = try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                context.contentResolver.loadThumbnail(
                    uri,
                    Size(width, height),
                    null
                )
            } else {
                loadThumbnailFallback(context, uri)
            }
        } catch (_: Exception) {
            loadThumbnailFallback(context, uri)
        }

        if (bitmap != null) {
            memoryCache.put(cacheKey, bitmap)
        }
        bitmap
    }

    suspend fun loadMomentThumbnail(
        context: Context,
        thumbnailPath: String?,
        fallbackUri: Uri?,
        width: Int = 320,
        height: Int = 180
    ): Bitmap? = withContext(Dispatchers.IO) {
        if (!thumbnailPath.isNullOrBlank()) {
            val cacheKey = "moment_file_$thumbnailPath"
            memoryCache.get(cacheKey)?.let { return@withContext it }
            val file = java.io.File(thumbnailPath)
            if (file.exists() && file.length() > 0) {
                val bitmap = try {
                    val opts = android.graphics.BitmapFactory.Options().apply {
                        inPreferredConfig = Bitmap.Config.RGB_565
                    }
                    android.graphics.BitmapFactory.decodeFile(file.absolutePath, opts)
                } catch (_: Exception) {
                    null
                }
                if (bitmap != null) {
                    memoryCache.put(cacheKey, bitmap)
                    return@withContext bitmap
                }
            }
        }

        // Fallback to video uri thumbnail if cached moment frame file is missing
        if (fallbackUri != null) {
            loadThumbnail(context, fallbackUri, width, height)
        } else {
            null
        }
    }

    private fun loadThumbnailFallback(context: Context, uri: Uri): Bitmap? {
        var retriever: MediaMetadataRetriever? = null
        return try {
            retriever = MediaMetadataRetriever()
            retriever.setDataSource(context, uri)
            retriever.getFrameAtTime(
                1_000_000L, // 1 second in microseconds
                MediaMetadataRetriever.OPTION_CLOSEST_SYNC
            ) ?: retriever.getFrameAtTime(
                0L,
                MediaMetadataRetriever.OPTION_CLOSEST_SYNC
            ) ?: retriever.frameAtTime
        } catch (_: Exception) {
            null
        } finally {
            try {
                retriever?.release()
            } catch (_: Exception) {}
        }
    }

    fun clearCache() {
        memoryCache.evictAll()
    }
}
