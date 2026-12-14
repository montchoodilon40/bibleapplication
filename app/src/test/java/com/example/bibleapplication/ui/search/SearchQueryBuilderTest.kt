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
        assertEquals("\"Dieu\"*", SearchQueryBuilder.build(" Dieu "))
        assertEquals("\"Fils\"* \"unique\"*", SearchQueryBuilder.build("Fils unique"))
    }

    @Test
    fun operatorsAndQuotesAreOnlySeparators() {
        assertEquals("\"abc\"*", SearchQueryBuilder.build("\"abc"))
        assertEquals("\"OR\"*", SearchQueryBuilder.build("OR"))
        assertEquals("\"NEAR\"*", SearchQueryBuilder.build("NEAR"))
        assertNull(SearchQueryBuilder.build("-"))
        assertNull(SearchQueryBuilder.build("*"))
        assertNull(SearchQueryBuilder.build("("))
        assertEquals("\"Fils\"* \"unique\"*", SearchQueryBuilder.build("\"Fils\" unique"))
    }

    @Test
    fun apostrophesAccentsAndDigitsArePreservedAsWordCharacters() {
        assertEquals("\"l\"* \"Éternel\"*", SearchQueryBuilder.build("l'Éternel"))
        assertEquals("\"l\"* \"éternel\"*", SearchQueryBuilder.build("l’éternel"))
        assertEquals("\"Jean\"* \"3\"* \"16\"*", SearchQueryBuilder.build("Jean 3:16"))
    }
}
