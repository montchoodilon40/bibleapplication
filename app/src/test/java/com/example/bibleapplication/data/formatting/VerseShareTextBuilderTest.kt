package com.example.bibleapplication.data.formatting

import org.junit.Assert.assertEquals
import org.junit.Test

class VerseShareTextBuilderTest {
    @Test
    fun singleVerseOmitsVerseNumberFromBody() {
        assertEquals(
            "Texte A\n— Jean 3:16 (Louis Segond 1910)",
            build(listOf(ShareVerse(16, "Texte A")))
        )
    }

    @Test
    fun consecutiveVersesHaveNumberedLines() {
        assertEquals(
            "16 Texte A\n17 Texte B\n18 Texte C\n— Jean 3:16-18 (Louis Segond 1910)",
            build(listOf(ShareVerse(16, "Texte A"), ShareVerse(17, "Texte B"), ShareVerse(18, "Texte C")))
        )
    }

    @Test
    fun disjointVersesUseCompactReferenceRanges() {
        assertEquals(
            "16 Texte A\n18 Texte B\n20 Texte C\n— Jean 3:16, 18, 20 (Louis Segond 1910)",
            build(listOf(ShareVerse(16, "Texte A"), ShareVerse(18, "Texte B"), ShareVerse(20, "Texte C")))
        )
    }

    @Test
    fun unorderedVersesAreSortedInBodyAndReference() {
        assertEquals(
            "16 Texte A\n17 Texte B\n— Jean 3:16-17 (Louis Segond 1910)",
            build(listOf(ShareVerse(17, "Texte B"), ShareVerse(16, "Texte A")))
        )
    }

    @Test
    fun duplicateVersesAreRemoved() {
        assertEquals(
            "16 Texte A\n17 Texte B\n— Jean 3:16-17 (Louis Segond 1910)",
            build(listOf(ShareVerse(17, "Texte B"), ShareVerse(16, "Texte A"), ShareVerse(16, "Autre texte")))
        )
    }

    @Test
    fun oneVerseInSingleVerseChapterFormatsNormally() {
        assertEquals(
            "Texte A\n— Jude 1:1 (Louis Segond 1910)",
            VerseShareTextBuilder.build("Jude", 1, "Louis Segond 1910", listOf(ShareVerse(1, "Texte A")), FORMAT)
        )
    }

    @Test
    fun longSelectionFormatsRangeAndNumberedLines() {
        val verses = (1..500).map { ShareVerse(it, "Texte $it") }
        val result = build(verses)
        assertEquals("1 Texte 1", result.lineSequence().first())
        assertEquals("500 Texte 500", result.lineSequence().drop(499).first())
        assertEquals("— Jean 3:1-500 (Louis Segond 1910)", result.lineSequence().last())
    }

    private fun build(verses: List<ShareVerse>): String =
        VerseShareTextBuilder.build("Jean", 3, "Louis Segond 1910", verses, FORMAT)

    private companion object {
        const val FORMAT = "— %1\$s %2\$d:%3\$s (%4\$s)"
    }
}
