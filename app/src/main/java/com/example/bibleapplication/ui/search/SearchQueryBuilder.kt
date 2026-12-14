package com.example.bibleapplication.ui.search

object SearchQueryBuilder {
    fun build(input: String): String? {
        val words = input.trim()
            .split(WORD_SEPARATOR)
            .filter(String::isNotEmpty)
        val usefulCharacters = words.sumOf { it.codePointCount(0, it.length) }
        if (usefulCharacters < MIN_QUERY_CHARACTERS) return null
        return words.joinToString(" ") { word -> "\"$word\"*" }
    }

    private val WORD_SEPARATOR = Regex("[^\\p{L}\\p{N}]+")
    private const val MIN_QUERY_CHARACTERS = 2
}
