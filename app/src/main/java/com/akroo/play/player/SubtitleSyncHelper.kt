package com.akroo.play.player

import android.content.Context
import android.net.Uri
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import java.util.Locale
import java.util.regex.Pattern

object SubtitleSyncHelper {

    private const val TAG = "SubtitleSyncHelper"

    // Matches SRT/VTT timestamps:
    // e.g. "00:01:23,456 --> 00:01:25,789" or "01:23.456 --> 01:25.789"
    private val TIMESTAMP_PATTERN = Pattern.compile(
        """(?:(\d{1,2}):)?(\d{2}):(\d{2})[,.](\d{3})\s*-->\s*(?:(\d{1,2}):)?(\d{2}):(\d{2})[,.](\d{3})"""
    )

    fun formatOffset(offsetMs: Long): String {
        val seconds = offsetMs / 1000.0
        val sign = if (offsetMs > 0) "+" else ""
        return String.format(Locale.US, "%s%.1fs", sign, seconds)
    }

    suspend fun applyOffset(
        context: Context,
        sourceUri: Uri,
        offsetMs: Long,
        originalFileName: String = "subtitle"
    ): Uri = withContext(Dispatchers.IO) {
        if (offsetMs == 0L) {
            return@withContext sourceUri
        }

        val cacheDir = File(context.cacheDir, "subtitles").apply { mkdirs() }
        val ext = if (originalFileName.endsWith(".vtt", ignoreCase = true) || sourceUri.toString().contains("vtt", ignoreCase = true)) {
            "vtt"
        } else {
            "srt"
        }
        val outputFile = File(cacheDir, "synced_${System.currentTimeMillis()}.$ext")

        try {
            context.contentResolver.openInputStream(sourceUri)?.use { inputStream ->
                BufferedReader(InputStreamReader(inputStream)).use { reader ->
                    outputFile.bufferedWriter().use { writer ->
                        var line: String? = reader.readLine()
                        while (line != null) {
                            val matcher = TIMESTAMP_PATTERN.matcher(line)
                            if (matcher.find()) {
                                val startMs = parseTimestampToMs(
                                    hours = matcher.group(1),
                                    minutes = matcher.group(2) ?: "0",
                                    seconds = matcher.group(3) ?: "0",
                                    millis = matcher.group(4) ?: "0"
                                )
                                val endMs = parseTimestampToMs(
                                    hours = matcher.group(5),
                                    minutes = matcher.group(6) ?: "0",
                                    seconds = matcher.group(7) ?: "0",
                                    millis = matcher.group(8) ?: "0"
                                )

                                val shiftedStart = (startMs + offsetMs).coerceAtLeast(0L)
                                val shiftedEnd = (endMs + offsetMs).coerceAtLeast(0L)

                                val isVtt = ext == "vtt"
                                val newTimestampLine = formatTimestamp(shiftedStart, isVtt) + " --> " + formatTimestamp(shiftedEnd, isVtt)
                                writer.write(newTimestampLine)
                            } else {
                                writer.write(line)
                            }
                            writer.newLine()
                            line = reader.readLine()
                        }
                    }
                }
            }
            // Clean up old cached files if more than 5
            cleanupOldSubtitles(cacheDir, outputFile)
            Uri.fromFile(outputFile)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to apply subtitle offset: ${e.message}", e)
            sourceUri
        }
    }

    private fun parseTimestampToMs(hours: String?, minutes: String, seconds: String, millis: String): Long {
        val h = hours?.toLongOrNull() ?: 0L
        val m = minutes.toLongOrNull() ?: 0L
        val s = seconds.toLongOrNull() ?: 0L
        val ms = millis.toLongOrNull() ?: 0L
        return (h * 3600_000L) + (m * 60_000L) + (s * 1000L) + ms
    }

    private fun formatTimestamp(totalMs: Long, isVtt: Boolean): String {
        val h = totalMs / 3600_000L
        val m = (totalMs % 3600_000L) / 60_000L
        val s = (totalMs % 60_000L) / 1000L
        val ms = totalMs % 1000L
        val sep = if (isVtt) "." else ","
        return String.format(Locale.US, "%02d:%02d:%02d%s%03d", h, m, s, sep, ms)
    }

    private fun cleanupOldSubtitles(dir: File, currentFile: File) {
        try {
            val files = dir.listFiles() ?: return
            if (files.size > 8) {
                files.filter { it != currentFile }
                    .sortedBy { it.lastModified() }
                    .take(files.size - 4)
                    .forEach { it.delete() }
            }
        } catch (_: Exception) {}
    }
}
