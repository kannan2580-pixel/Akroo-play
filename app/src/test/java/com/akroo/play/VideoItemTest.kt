package com.akroo.play

import com.akroo.play.data.model.AppTheme
import com.akroo.play.data.model.SortOption
import com.akroo.play.data.model.VideoItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VideoItemTest {

    @Test
    fun testFormatDurationZero() {
        assertEquals("00:00", VideoItem.formatDuration(0))
        assertEquals("00:00", VideoItem.formatDuration(-500))
    }

    @Test
    fun testFormatDurationMinutesSeconds() {
        // 65 seconds = 01:05
        assertEquals("01:05", VideoItem.formatDuration(65_000L))
        // 599 seconds = 09:59
        assertEquals("09:59", VideoItem.formatDuration(599_000L))
    }

    @Test
    fun testFormatDurationHours() {
        // 1 hour, 2 minutes, 3 seconds = 1:02:03
        val ms = (1 * 3600 + 2 * 60 + 3) * 1000L
        assertEquals("1:02:03", VideoItem.formatDuration(ms))
    }

    @Test
    fun testFormatFileSize() {
        assertEquals("0 B", VideoItem.formatFileSize(0))
        assertEquals("0 B", VideoItem.formatFileSize(-100))
        assertEquals("500 B", VideoItem.formatFileSize(500))
        assertEquals("1.5 KB", VideoItem.formatFileSize(1536))
        assertEquals("10.0 MB", VideoItem.formatFileSize(10 * 1024 * 1024))
        assertEquals("2.5 GB", VideoItem.formatFileSize((2.5 * 1024 * 1024 * 1024).toLong()))
    }

    @Test
    fun testAppThemeProperties() {
        val themes = AppTheme.values()
        assertEquals(3, themes.size)

        val amoled = AppTheme.AMOLED_BLACK
        assertEquals("amoled_black", amoled.id)
        assertEquals("AMOLED Black", amoled.title)
        assertNotNull(amoled.description)

        val purple = AppTheme.DARK_PURPLE
        assertEquals("dark_purple", purple.id)

        val silver = AppTheme.BLACK_AND_SILVER
        assertEquals("black_silver", silver.id)
    }

    @Test
    fun testSortOptionsCount() {
        val options = SortOption.values()
        assertEquals(8, options.size)
        assertTrue(options.contains(SortOption.DATE_DESC))
        assertTrue(options.contains(SortOption.NAME_ASC))
        assertTrue(options.contains(SortOption.DURATION_DESC))
        assertTrue(options.contains(SortOption.SIZE_DESC))
    }
}
