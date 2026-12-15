package com.example.bibleapplication.ui.search

import java.util.Locale

object SearchQueryBuilder {
    fun build(input: String): String? {
        val words = input.trim()
            .split(WORD_SEPARATOR)
            .filter(String::isNotEmpty)
        val usefulCharacters = words.sumOf { it.codePointCount(0, it.length) }
        if (usefulCharacters < MIN_QUERY_CHARACTERS) return null
        return words.joinToString(" ") { word -> "${word.lowercase(Locale.ROOT)}*" }
    }

    private val WORD_SEPARATOR = Regex("[^\\p{L}\\p{N}]+")
    private const val MIN_QUERY_CHARACTERS = 2
}
