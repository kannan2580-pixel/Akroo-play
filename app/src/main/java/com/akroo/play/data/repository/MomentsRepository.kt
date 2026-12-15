package com.akroo.play.data.repository

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.util.Log
import com.akroo.play.data.model.AkrooMoment
import com.akroo.play.data.model.VideoItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class MomentsRepository(private val context: Context) {

    companion object {
        private const val TAG = "MomentsRepository"
        private const val PREFS_NAME = "akroo_moments_prefs"
        private const val KEY_MOMENTS_JSON = "key_moments_json"
        private const val THUMBNAILS_DIR = "moments_thumbnails"
    }

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val repositoryScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    private val _momentsFlow = MutableStateFlow<List<AkrooMoment>>(loadMoments())
    val momentsFlow: StateFlow<List<AkrooMoment>> = _momentsFlow.asStateFlow()

    private val thumbnailsDirectory: File by lazy {
        File(context.filesDir, THUMBNAILS_DIR).apply {
            if (!exists()) {
                mkdirs()
            }
        }
    }

    suspend fun saveMoment(
        video: VideoItem,
        positionMs: Long,
        durationMs: Long,
        customName: String? = null,
        category: String? = null
    ): AkrooMoment = withContext(Dispatchers.IO) {
        val momentId = UUID.randomUUID().toString()
        val defaultName = "Scene at ${VideoItem.formatDuration(positionMs)}"
        val finalName = if (!customName.isNullOrBlank()) customName.trim() else defaultName

        // Extract frame thumbnail in background
        val thumbPath = extractAndCacheThumbnail(video.uri, positionMs, momentId)

        val moment = AkrooMoment(
            id = momentId,
            videoId = video.id,
            videoUri = video.uri.toString(),
            videoTitle = video.title,
            momentName = finalName,
            positionMs = positionMs,
            durationMs = if (durationMs > 0) durationMs else video.durationMs,
            createdAt = System.currentTimeMillis(),
            category = category,
            thumbnailPath = thumbPath
        )

        val updated = listOf(moment) + _momentsFlow.value
        persistMoments(updated)
        _momentsFlow.value = updated
        moment
    }

    suspend fun updateMoment(
        momentId: String,
        newName: String,
        newCategory: String?
    ) = withContext(Dispatchers.IO) {
        val current = _momentsFlow.value
        val updated = current.map { moment ->
            if (moment.id == momentId) {
                moment.copy(
                    momentName = newName.trim().ifEmpty { moment.momentName },
                    category = newCategory
                )
            } else {
                moment
            }
        }
        persistMoments(updated)
        _momentsFlow.value = updated
    }

    suspend fun deleteMoment(momentId: String) = withContext(Dispatchers.IO) {
        val current = _momentsFlow.value
        val target = current.firstOrNull { it.id == momentId }
        val updated = current.filterNot { it.id == momentId }

        // Clean up cached thumbnail file
        target?.thumbnailPath?.let { path ->
            try {
                val file = File(path)
                if (file.exists()) {
                    file.delete()
                }
            } catch (e: Exception) {
                Log.w(TAG, "Error deleting thumbnail: ${e.message}")
            }
        }

        persistMoments(updated)
        _momentsFlow.value = updated
    }

    suspend fun clearAllMoments() = withContext(Dispatchers.IO) {
        try {
            thumbnailsDirectory.listFiles()?.forEach { it.delete() }
        } catch (e: Exception) {
            Log.w(TAG, "Error clearing moments thumbnails: ${e.message}")
        }
        persistMoments(emptyList())
        _momentsFlow.value = emptyList()
    }

    fun getMomentsForVideo(videoId: Long, uriString: String? = null): List<AkrooMoment> {
        return _momentsFlow.value.filter {
            (videoId != 0L && it.videoId == videoId) || (!uriString.isNullOrBlank() && it.videoUri == uriString)
        }
    }

    private fun extractAndCacheThumbnail(
        uri: Uri,
        positionMs: Long,
        momentId: String
    ): String? {
        var retriever: MediaMetadataRetriever? = null
        return try {
            retriever = MediaMetadataRetriever()
            retriever.setDataSource(context, uri)
            // positionMs to microseconds
            val timeUs = positionMs * 1000L
            val bitmap = retriever.getFrameAtTime(timeUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                ?: retriever.getFrameAtTime(timeUs, MediaMetadataRetriever.OPTION_CLOSEST)

            if (bitmap != null) {
                val thumbFile = File(thumbnailsDirectory, "moment_$momentId.jpg")
                FileOutputStream(thumbFile).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out)
                }
                bitmap.recycle()
                thumbFile.absolutePath
            } else {
                null
            }
        } catch (e: Exception) {
            Log.w(TAG, "Could not extract video frame for moment: ${e.message}")
            null
        } finally {
            try {
                retriever?.release()
            } catch (_: Exception) {}
        }
    }

    private fun loadMoments(): List<AkrooMoment> {
        val jsonString = prefs.getString(KEY_MOMENTS_JSON, null) ?: return emptyList()
        return try {
            val array = JSONArray(jsonString)
            val list = mutableListOf<AkrooMoment>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    AkrooMoment(
                        id = obj.optString("id", UUID.randomUUID().toString()),
                        videoId = obj.optLong("videoId", 0L),
                        videoUri = obj.optString("videoUri", ""),
                        videoTitle = obj.optString("videoTitle", ""),
                        momentName = obj.optString("momentName", "Saved Moment"),
                        positionMs = obj.optLong("positionMs", 0L),
                        durationMs = obj.optLong("durationMs", 0L),
                        createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                        category = obj.optString("category").takeIf { !it.isNullOrBlank() && it != "null" },
                        thumbnailPath = obj.optString("thumbnailPath").takeIf { !it.isNullOrBlank() && it != "null" }
                    )
                )
            }
            list
        } catch (e: Exception) {
            Log.e(TAG, "Error loading moments: ${e.message}")
            emptyList()
        }
    }

    private fun persistMoments(list: List<AkrooMoment>) {
        try {
            val array = JSONArray()
            list.forEach { item ->
                val obj = JSONObject().apply {
                    put("id", item.id)
                    put("videoId", item.videoId)
                    put("videoUri", item.videoUri)
                    put("videoTitle", item.videoTitle)
                    put("momentName", item.momentName)
                    put("positionMs", item.positionMs)
                    put("durationMs", item.durationMs)
                    put("createdAt", item.createdAt)
                    put("category", item.category)
                    put("thumbnailPath", item.thumbnailPath)
                }
                array.put(obj)
            }
            prefs.edit().putString(KEY_MOMENTS_JSON, array.toString()).apply()
        } catch (e: Exception) {
            Log.e(TAG, "Error saving moments: ${e.message}")
        }
    }
}
