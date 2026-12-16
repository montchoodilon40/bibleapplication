package com.example.bibleapplication.ui.home

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DailyVersePickerTest {
    @Test
    fun deterministicAndConsecutiveDaysDiffer() {
        assertEquals(DailyVersePicker.pick(20_000, 70), DailyVersePicker.pick(20_000, 70))
        assertNotEquals(DailyVersePicker.pick(20_000, 70), DailyVersePicker.pick(20_001, 70))
    }

    @Test
    fun midnightYearAndCycleWrap() {
        assertNotEquals(DailyVersePicker.pick(366, 70), DailyVersePicker.pick(367, 70))
        assertTrue(DailyVersePicker.pick(-1, 70) in 0 until 70)
        assertTrue(DailyVersePicker.pick(70, 70) == 0)
        assertTrue(DailyVersePicker.pick(139, 70) == 69)
    }

    @Test
    fun refsHaveMinimumCountAndNoDuplicates() {
        assertTrue(DailyVerseRefs.refs.size >= 50)
        assertEquals(DailyVerseRefs.refs.size, DailyVerseRefs.refs.distinct().size)
    }
}
