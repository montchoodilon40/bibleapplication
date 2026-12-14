package com.example.bibleapplication.ui.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ChapterNavigatorTest {
    @Test
    fun genesisOneHasNoPrevious() {
        assertNull(ChapterNavigator.neighbors(ChapterRef(1, 1), CHAPTER_COUNTS).previous)
    }

    @Test
    fun genesisFiftyNextIsExodusOne() {
        assertEquals(
            ChapterRef(2, 1),
            ChapterNavigator.neighbors(ChapterRef(1, 50), CHAPTER_COUNTS).next
        )
    }

    @Test
    fun exodusOnePreviousIsGenesisFifty() {
        assertEquals(
            ChapterRef(1, 50),
            ChapterNavigator.neighbors(ChapterRef(2, 1), CHAPTER_COUNTS).previous
        )
    }

    @Test
    fun psalmsOneHundredFiftyNextIsProverbsOne() {
        assertEquals(
            ChapterRef(20, 1),
            ChapterNavigator.neighbors(ChapterRef(19, 150), CHAPTER_COUNTS).next
        )
    }

    @Test
    fun malachiFourNextIsMatthewOne() {
        assertEquals(
            ChapterRef(40, 1),
            ChapterNavigator.neighbors(ChapterRef(39, 4), CHAPTER_COUNTS).next
        )
    }

    @Test
    fun matthewOnePreviousIsMalachiFour() {
        assertEquals(
            ChapterRef(39, 4),
            ChapterNavigator.neighbors(ChapterRef(40, 1), CHAPTER_COUNTS).previous
        )
    }

    @Test
    fun revelationTwentyTwoHasNoNext() {
        assertNull(ChapterNavigator.neighbors(ChapterRef(66, 22), CHAPTER_COUNTS).next)
    }

    @Test
    fun middleOfBookMovesWithinSameBook() {
        val navigation = ChapterNavigator.neighbors(ChapterRef(19, 23), CHAPTER_COUNTS)
        assertEquals(ChapterRef(19, 22), navigation.previous)
        assertEquals(ChapterRef(19, 24), navigation.next)
    }

    private companion object {
        val CHAPTER_COUNTS = mapOf(
            1 to 50,
            2 to 40,
            19 to 150,
            20 to 31,
            39 to 4,
            40 to 28,
            66 to 22
        )
    }
}
