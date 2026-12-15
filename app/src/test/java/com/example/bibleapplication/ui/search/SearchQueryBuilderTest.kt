package com.example.bibleapplication.ui.search

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SearchQueryBuilderTest {
    @Test
    fun emptyAndSingleUsefulCharacterReturnNoQuery() {
        assertNull(SearchQueryBuilder.build(""))
        assertNull(SearchQueryBuilder.build("   "))
        assertNull(SearchQueryBuilder.build("a"))
        assertNull(SearchQueryBuilder.build("- * ("))
    }

    @Test
    fun buildsSingleAndMultiplePrefixTerms() {
        assertEquals("dieu*", SearchQueryBuilder.build(" Dieu "))
        assertEquals("fils* unique*", SearchQueryBuilder.build("Fils unique"))
    }

    @Test
    fun operatorsAndQuotesAreOnlySeparatorsAndWordsAreLowercase() {
        assertEquals("abc*", SearchQueryBuilder.build("\"abc"))
        assertEquals("or*", SearchQueryBuilder.build("OR"))
        assertEquals("near*", SearchQueryBuilder.build("NEAR"))
        assertEquals("and*", SearchQueryBuilder.build("AND"))
        assertEquals("not*", SearchQueryBuilder.build("NOT"))
        assertNull(SearchQueryBuilder.build("-"))
        assertNull(SearchQueryBuilder.build("*"))
        assertNull(SearchQueryBuilder.build("("))
        assertEquals("fils* unique*", SearchQueryBuilder.build("\"Fils\" unique"))
    }

    @Test
    fun apostrophesAccentsAndDigitsArePreservedAsWordCharacters() {
        assertEquals("l* éternel*", SearchQueryBuilder.build("l'Éternel"))
        assertEquals("l* éternel*", SearchQueryBuilder.build("l’éternel"))
        assertEquals("jean* 3* 16*", SearchQueryBuilder.build("Jean 3:16"))
    }
}
