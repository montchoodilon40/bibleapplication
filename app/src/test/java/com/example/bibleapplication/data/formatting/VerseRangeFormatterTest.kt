package com.example.bibleapplication.data.formatting

import org.junit.Assert.assertEquals
import org.junit.Test

class VerseRangeFormatterTest {
    @Test
    fun emptySelectionFormatsAsEmpty() {
        assertEquals("", VerseRangeFormatter.format(emptyList()))
    }

    @Test
    fun oneVerseFormatsAsOneNumber() {
        assertEquals("16", VerseRangeFormatter.format(listOf(16)))
    }

    @Test
    fun consecutiveVersesFormatAsRange() {
        assertEquals("16-18", VerseRangeFormatter.format(listOf(16, 17, 18)))
    }

    @Test
    fun disjointRangesAreSeparatedWithCommas() {
        assertEquals("16, 18, 20-21", VerseRangeFormatter.format(listOf(16, 18, 20, 21)))
    }

    @Test
    fun unorderedNumbersAreSorted() {
        assertEquals("16-18", VerseRangeFormatter.format(listOf(18, 16, 17)))
    }

    @Test
    fun duplicateNumbersAreRemoved() {
        assertEquals("16-17", VerseRangeFormatter.format(listOf(17, 16, 16, 17)))
    }

    @Test
    fun oneDistinctNumberFromManyFormatsAsOneNumber() {
        assertEquals("16", VerseRangeFormatter.format(listOf(16, 16, 16)))
    }

    @Test
    fun isolatedNumbersStaySeparated() {
        assertEquals("2, 4, 6", VerseRangeFormatter.format(listOf(6, 2, 4)))
    }

    @Test
    fun adjacentLargeIntegersDoNotOverflow() {
        assertEquals("2147483646-2147483647", VerseRangeFormatter.format(listOf(Int.MAX_VALUE, Int.MAX_VALUE - 1)))
    }

    @Test
    fun veryLongSelectionCollapsesToOneRange() {
        assertEquals("1-10000", VerseRangeFormatter.format((1..10_000).toList()))
    }
}
