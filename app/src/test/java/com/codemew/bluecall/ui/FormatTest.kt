package com.codemew.bluecall.ui

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

class FormatTest {
    private val zone = TimeZone.getTimeZone("UTC")
    private val locale = Locale.UK

    private fun at(year: Int, month: Int, day: Int, hour: Int, minute: Int = 0): Long =
        Calendar.getInstance(zone, locale).apply {
            clear()
            set(year, month - 1, day, hour, minute)
        }.timeInMillis

    private fun ago(now: Long, then: Long) = formatAgo(now, then, zone, locale)

    @Test
    fun recentTimes() {
        val now = at(2026, 12, 25, 18, 30)
        assertEquals("Just now", ago(now, now - 20_000))
        assertEquals("Just now", ago(now, now + 5_000))
        assertEquals("5 min ago", ago(now, now - 5 * 60_000))
        assertEquals("59 min ago", ago(now, now - 59 * 60_000))
        assertEquals("3 h ago", ago(now, at(2026, 12, 25, 15, 10)))
    }

    @Test
    fun olderTimes() {
        val now = at(2026, 12, 25, 9, 0)
        assertEquals("Yesterday", ago(now, at(2026, 12, 24, 23, 0)))
        assertEquals("Monday", ago(now, at(2026, 12, 21, 12, 0)))
        assertEquals("10 Dec", ago(now, at(2026, 12, 10, 12, 0)))
        assertEquals("3 Mar 2025", ago(now, at(2025, 3, 3, 12, 0)))
    }

    @Test
    fun durations() {
        assertEquals("00:00", formatDuration(0))
        assertEquals("04:12", formatDuration(252_000))
        assertEquals("1:01:01", formatDuration(3_661_000))
    }
}
