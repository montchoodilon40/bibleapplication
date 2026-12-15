package com.example.bibleapplication.ui.search

import org.junit.Assert.assertEquals
import org.junit.Test

class SearchTextHighlighterTest {
    @Test
    fun highlightsCaseAndAccentInsensitiveMatches() {
        val highlighted = SearchTextHighlighter.highlight(
            text = "L’ÉTERNEL est éternel.",
            query = "eternel"
        )

        assertEquals(2, highlighted.spanStyles.size)
        assertEquals("L’ÉTERNEL est éternel.", highlighted.text)
        assertEquals("ÉTERNEL", highlighted.subSequence(2, 9).text)
        assertEquals("éternel", highlighted.subSequence(14, 21).text)
    }

    @Test
    fun highlightsTheTypedWordPrefixAtTheStartOfAnAccentedWord() {
        val highlighted = SearchTextHighlighter.highlight("Éternel est bon.", "etern")
        val span = highlighted.spanStyles.single()

        assertEquals("Étern", highlighted.subSequence(span.start, span.end).text)
        assertEquals(androidx.compose.ui.text.font.FontWeight.Bold, span.item.fontWeight)
    }

    @Test
    fun emptyOrUnmatchedQueryLeavesTextUnstyled() {
        assertEquals(
            0,
            SearchTextHighlighter.highlight("Dieu est bon", "").spanStyles.size
        )
        assertEquals(
            0,
            SearchTextHighlighter.highlight("Dieu est bon", "absent").spanStyles.size
        )
    }
}
