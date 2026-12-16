package com.example.bibleapplication.ui.time

import org.junit.Assert.assertEquals
import org.junit.Test

class RelativeTimeFormatterTest {
    @Test
    fun formatsBoundaries() {
        assertEquals(RelativeTimeLabel.JustNow, RelativeTimeFormatter.format(0).label)
        assertEquals(RelativeTimeLabel.JustNow, RelativeTimeFormatter.format(59_999).label)
        assertEquals(RelativeTime(RelativeTimeLabel.Minutes, 1), RelativeTimeFormatter.format(60_000))
        assertEquals(RelativeTime(RelativeTimeLabel.Minutes, 59), RelativeTimeFormatter.format(59 * 60_000))
        assertEquals(RelativeTime(RelativeTimeLabel.Hours, 1), RelativeTimeFormatter.format(60 * 60_000))
        assertEquals(RelativeTime(RelativeTimeLabel.Days, 1), RelativeTimeFormatter.format(24 * 60 * 60_000))
        assertEquals(RelativeTime(RelativeTimeLabel.Days, 7), RelativeTimeFormatter.format(7 * 24 * 60 * 60_000))
    }
}
