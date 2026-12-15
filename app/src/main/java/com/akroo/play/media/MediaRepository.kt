package com.akroo.play.media

import android.content.ContentUris
import android.content.Context
import android.database.ContentObserver
import android.database.Cursor
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.util.Log
import com.akroo.play.data.model.FolderItem
import com.akroo.play.data.model.SortOption
import com.akroo.play.data.model.VideoItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class MediaRepository(private val context: Context) {

    private val repositoryScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _videosFlow = MutableStateFlow<List<VideoItem>>(emptyList())
    val videosFlow: StateFlow<List<VideoItem>> = _videosFlow.asStateFlow()

    private val contentObserver = object : ContentObserver(Handler(Looper.getMainLooper())) {
        override fun onChange(selfChange: Boolean, uri: Uri?) {
            super.onChange(selfChange, uri)
            Log.d("MediaRepository", "MediaStore library changed ($uri), triggering auto-refresh")
            repositoryScope.launch {
                try {
                    fetchVideos()
                } catch (e: Exception) {
                    Log.e("MediaRepository", "Failed to refresh media library after change", e)
                }
            }
        }
    }

    init {
        try {
            context.applicationContext.contentResolver.registerContentObserver(
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                true,
                contentObserver
            )
        } catch (e: Exception) {
            Log.w("MediaRepository", "Could not register MediaStore ContentObserver: ${e.message}")
        }
    }

    suspend fun fetchVideos(favoriteIds: Set<Long> = emptySet()): List<VideoItem> =
        withContext(Dispatchers.IO) {
            val videoList = mutableListOf<VideoItem>()
            val seenIds = HashSet<Long>()
            val seenPaths = HashSet<String>()

            val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
            } else {
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI
            }

            val projection = mutableListOf(
                MediaStore.Video.Media._ID,
                MediaStore.Video.Media.DISPLAY_NAME,
                MediaStore.Video.Media.TITLE,
                MediaStore.Video.Media.DURATION,
                MediaStore.Video.Media.SIZE,
                MediaStore.Video.Media.DATA,
                MediaStore.Video.Media.DATE_ADDED,
                MediaStore.Video.Media.DATE_MODIFIED,
                MediaStore.Video.Media.BUCKET_DISPLAY_NAME,
                MediaStore.Video.Media.BUCKET_ID,
                MediaStore.Video.Media.WIDTH,
                MediaStore.Video.Media.HEIGHT
            ).apply {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    add(MediaStore.Video.Media.RESOLUTION)
                }
            }.toTypedArray()

            val sortOrder = "${MediaStore.Video.Media.DATE_MODIFIED} DESC"

            try {
                context.contentResolver.query(
                    collection,
                    projection,
                    null,
                    null,
                    sortOrder
                )?.use { cursor ->
                    val idCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
                    val nameCol = cursor.getColumnIndex(MediaStore.Video.Media.DISPLAY_NAME)
                    val titleCol = cursor.getColumnIndex(MediaStore.Video.Media.TITLE)
                    val durCol = cursor.getColumnIndex(MediaStore.Video.Media.DURATION)
                    val sizeCol = cursor.getColumnIndex(MediaStore.Video.Media.SIZE)
                    val dataCol = cursor.getColumnIndex(MediaStore.Video.Media.DATA)
                    val dateAddedCol = cursor.getColumnIndex(MediaStore.Video.Media.DATE_ADDED)
                    val dateModCol = cursor.getColumnIndex(MediaStore.Video.Media.DATE_MODIFIED)
                    val bucketNameCol = cursor.getColumnIndex(MediaStore.Video.Media.BUCKET_DISPLAY_NAME)
                    val bucketIdCol = cursor.getColumnIndex(MediaStore.Video.Media.BUCKET_ID)
                    val widthCol = cursor.getColumnIndex(MediaStore.Video.Media.WIDTH)
                    val heightCol = cursor.getColumnIndex(MediaStore.Video.Media.HEIGHT)
                    val resolutionCol = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        cursor.getColumnIndex(MediaStore.Video.Media.RESOLUTION)
                    } else -1

                    while (cursor.moveToNext()) {
                        val id = cursor.getLong(idCol)
                        if (!seenIds.add(id)) {
                            // Skip duplicate ID
                            continue
                        }

                        val dataPath = if (dataCol != -1) cursor.getString(dataCol) ?: "" else ""
                        if (dataPath.isNotBlank()) {
                            val lowerPath = dataPath.lowercase()
                            if (!seenPaths.add(lowerPath)) {
                                // Skip duplicate file path
                                continue
                            }
                        }

                        val contentUri = ContentUris.withAppendedId(
                            MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                            id
                        )

                        val rawName = if (nameCol != -1) cursor.getString(nameCol) else null
                        val rawTitle = if (titleCol != -1) cursor.getString(titleCol) else null
                        val duration = if (durCol != -1) cursor.getLong(durCol) else 0L
                        val size = if (sizeCol != -1) cursor.getLong(sizeCol) else 0L
                        val dateAdded = if (dateAddedCol != -1) cursor.getLong(dateAddedCol) * 1000L else 0L
                        val dateMod = if (dateModCol != -1) cursor.getLong(dateModCol) * 1000L else 0L
                        val rawBucketName = if (bucketNameCol != -1) cursor.getString(bucketNameCol) ?: "" else ""
                        val rawBucketId = if (bucketIdCol != -1) cursor.getString(bucketIdCol) ?: "" else ""
                        val width = if (widthCol != -1) cursor.getInt(widthCol) else 0
                        val height = if (heightCol != -1) cursor.getInt(heightCol) else 0
                        val res = if (resolutionCol != -1) cursor.getString(resolutionCol) ?: "" else ""

                        // Check if file is a ghost/deleted record
                        if (dataPath.isNotBlank()) {
                            try {
                                val file = File(dataPath)
                                if (!file.exists() || (file.length() == 0L && duration <= 0L)) {
                                    continue
                                }
                            } catch (_: Exception) {}
                        }

                        // Determine real parent folder name and consistent bucket ID
                        val parentFile = if (dataPath.isNotBlank()) {
                            try {
                                File(dataPath).parentFile
                            } catch (_: Exception) {
                                null
                            }
                        } else null

                        val folderName = parentFile?.name?.takeIf { it.isNotBlank() }
                            ?: rawBucketName.takeIf { it.isNotBlank() && it != "0" && it != "Internal" }
                            ?: "Internal"

                        val normalizedBucketId = parentFile?.absolutePath?.lowercase()?.hashCode()?.toString()
                            ?: rawBucketId.takeIf { it.isNotBlank() && it != "0" }
                            ?: folderName.lowercase().hashCode().toString()

                        val title = rawTitle?.takeIf { it.isNotBlank() }
                            ?: rawName?.takeIf { it.isNotBlank() }
                            ?: (if (dataPath.isNotBlank()) File(dataPath).name else "Video_$id")

                        val displayName = rawName?.takeIf { it.isNotBlank() }
                            ?: (if (dataPath.isNotBlank()) File(dataPath).name else title)

                        // Filter out corrupt zero duration AND zero size records
                        if (size > 0 || duration > 0) {
                            videoList.add(
                                VideoItem(
                                    id = id,
                                    uri = contentUri,
                                    title = title,
                                    displayName = displayName,
                                    durationMs = duration,
                                    sizeBytes = size,
                                    path = dataPath,
                                    dateAddedMs = dateAdded,
                                    dateModifiedMs = dateMod,
                                    folderName = folderName,
                                    bucketId = normalizedBucketId,
                                    width = width,
                                    height = height,
                                    resolution = res,
                                    isFavorite = favoriteIds.contains(id)
                                )
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }

            _videosFlow.value = videoList
            videoList
        }

    fun getVideosForFolder(bucketId: String, folderName: String = ""): List<VideoItem> {
        val byBucket = _videosFlow.value.filter { it.bucketId == bucketId }
        if (byBucket.isNotEmpty()) return byBucket
        return if (folderName.isNotBlank()) {
            _videosFlow.value.filter { it.folderName.equals(folderName, ignoreCase = true) }
        } else emptyList()
    }

    fun groupVideosByFolder(videos: List<VideoItem>): List<FolderItem> {
        val groups = videos.groupBy { it.bucketId }
        return groups.map { (bucketId, folderVideos) ->
            val first = folderVideos.first()
            val totalDuration = folderVideos.sumOf { it.durationMs }
            val path = if (first.path.isNotBlank()) {
                try {
                    File(first.path).parent ?: first.folderName
                } catch (_: Exception) {
                    first.folderName
                }
            } else {
                first.folderName
            }
            FolderItem(
                bucketId = bucketId,
                name = first.folderName,
                path = path,
                videoCount = folderVideos.size,
                totalDurationMs = totalDuration,
                firstVideoUri = first.uri
            )
        }.sortedBy { it.name.lowercase() }
    }

    fun sortVideos(videos: List<VideoItem>, sortOption: SortOption): List<VideoItem> {
        return when (sortOption) {
            SortOption.DATE_DESC -> videos.sortedByDescending { if (it.dateModifiedMs > 0) it.dateModifiedMs else it.dateAddedMs }
            SortOption.DATE_ASC -> videos.sortedBy { if (it.dateModifiedMs > 0) it.dateModifiedMs else it.dateAddedMs }
            SortOption.NAME_ASC -> videos.sortedBy { it.title.lowercase() }
            SortOption.NAME_DESC -> videos.sortedByDescending { it.title.lowercase() }
            SortOption.DURATION_DESC -> videos.sortedByDescending { it.durationMs }
            SortOption.DURATION_ASC -> videos.sortedBy { it.durationMs }
            SortOption.SIZE_DESC -> videos.sortedByDescending { it.sizeBytes }
            SortOption.SIZE_ASC -> videos.sortedBy { it.sizeBytes }
        }
    }


    fun searchVideos(videos: List<VideoItem>, query: String): List<VideoItem> {
        if (query.isBlank()) return videos
        val cleanQuery = query.trim().lowercase()
        return videos.filter {
            it.title.lowercase().contains(cleanQuery) ||
                    it.displayName.lowercase().contains(cleanQuery) ||
                    it.folderName.lowercase().contains(cleanQuery)
        }
    }

    suspend fun resolveExternalUri(uri: Uri): VideoItem = withContext(Dispatchers.IO) {
        var displayName = "Video"
        var sizeBytes = 0L

        // Try getting display name and size from content resolver
        try {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (nameIdx != -1) {
                        cursor.getString(nameIdx)?.let { displayName = it }
                    }
                    if (sizeIdx != -1) {
                        sizeBytes = cursor.getLong(sizeIdx)
                    }
                }
            }
        } catch (_: Exception) {}

        // Fallback for file uris or empty name
        if (displayName == "Video" && uri.path != null) {
            val file = File(uri.path ?: "")
            if (file.name.isNotBlank()) {
                displayName = file.name
            }
        }

        // Try getting duration and resolution via MediaMetadataRetriever
        var durationMs = 0L
        var width = 0
        var height = 0
        var retriever: MediaMetadataRetriever? = null
        try {
            retriever = MediaMetadataRetriever()
            retriever.setDataSource(context, uri)
            val durStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
            durationMs = durStr?.toLongOrNull() ?: 0L

            val widthStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)
            val heightStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)
            width = widthStr?.toIntOrNull() ?: 0
            height = heightStr?.toIntOrNull() ?: 0
        } catch (_: Exception) {} finally {
            try {
                retriever?.release()
            } catch (_: Exception) {}
        }

        VideoItem(
            id = uri.hashCode().toLong(),
            uri = uri,
            title = displayName.substringBeforeLast("."),
            displayName = displayName,
            durationMs = durationMs,
            sizeBytes = sizeBytes,
            path = uri.toString(),
            dateAddedMs = System.currentTimeMillis(),
            dateModifiedMs = System.currentTimeMillis(),
            folderName = "External",
            bucketId = "external",
            width = width,
            height = height,
            resolution = if (width > 0 && height > 0) "${width}x${height}" else ""
        )
    }
}
