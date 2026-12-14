package com.example.bibleapplication.ui.search

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReferenceParserTest {
    @Test
    fun parsesFullNamesAndChapterVerseSeparators() {
        assertEquals(
            ParsedReference("JHN", "Jean", 43, 3, 16),
            ReferenceParser.parse("Jean 3:16", BOOKS)
        )
        assertEquals(
            ParsedReference("JHN", "Jean", 43, 3, 16),
            ReferenceParser.parse("jean 3 16", BOOKS)
        )
        assertEquals(
            ParsedReference("PSA", "Psaumes", 19, 23, null),
            ReferenceParser.parse("Psaumes 23", BOOKS)
        )
    }

    @Test
    fun matchesAccentsCaseAndUniquePrefixes() {
        assertEquals(
            ParsedReference("EZK", "Ézéchiel", 26, 1, null),
            ReferenceParser.parse("eZeChIeL 1", BOOKS)
        )
        assertEquals(
            ParsedReference("GEN", "Genèse", 1, 1, null),
            ReferenceParser.parse("gen 1", BOOKS)
        )
        assertEquals(
            ParsedReference("REV", "Apocalypse", 66, 22, null),
            ReferenceParser.parse("apo 22", BOOKS)
        )
        assertNull(ReferenceParser.parse("ge 1", BOOKS))
    }

    @Test
    fun parsesNumberedBookNamesWithAndWithoutSpace() {
        assertEquals(
            ParsedReference("1JN", "1 Jean", 62, 2, null),
            ReferenceParser.parse("1 Jean 2", BOOKS)
        )
        assertEquals(
            ParsedReference("1JN", "1 Jean", 62, 2, 5),
            ReferenceParser.parse("1jean 2:5", BOOKS)
        )
        assertEquals(
            ParsedReference("2CO", "2 Corinthiens", 47, 3, null),
            ReferenceParser.parse("2 corinthiens 3", BOOKS)
        )
    }

    @Test
    fun rejectsAmbiguousAndOutOfRangeReferences() {
        val ambiguousBooks = listOf(
            ReferenceBook("A", "Test", 1, 10),
            ReferenceBook("B", "Testament", 2, 10)
        )
        assertNull(ReferenceParser.parse("tes 1", ambiguousBooks))
        assertNull(ReferenceParser.parse("1 ch 2", BOOKS))
        assertNull(ReferenceParser.parse("Jean 0", BOOKS))
        assertNull(ReferenceParser.parse("Jean 22", BOOKS))
        assertNull(ReferenceParser.parse("Jean 3:0", BOOKS))
        assertNull(ReferenceParser.parse("Jean 3:16 extra", BOOKS))
    }

    @Test
    fun ordinaryTextDoesNotParseAsAReference() {
        assertNull(ReferenceParser.parse("Dieu", BOOKS))
        assertNull(ReferenceParser.parse("Dieu 1", BOOKS))
        assertNull(ReferenceParser.parse("", BOOKS))
    }

    private companion object {
        val BOOKS = listOf(
            ReferenceBook("GEN", "Genèse", 1, 50),
            ReferenceBook("PSA", "Psaumes", 19, 150),
            ReferenceBook("JHN", "Jean", 43, 21),
            ReferenceBook("REV", "Apocalypse", 66, 22),
            ReferenceBook("EZK", "Ézéchiel", 26, 48),
            ReferenceBook("1JN", "1 Jean", 62, 5),
            ReferenceBook("2CO", "2 Corinthiens", 47, 13)
        )
    }
}
