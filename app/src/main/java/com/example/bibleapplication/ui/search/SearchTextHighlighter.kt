package com.example.bibleapplication.ui.search

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import java.text.Normalizer
import java.util.Locale

object SearchTextHighlighter {
    fun highlight(text: String, query: String): AnnotatedString {
        val terms = tokenize(query).map(::normalize).filter { it.isNotEmpty() }
        if (terms.isEmpty() || text.isEmpty()) return AnnotatedString(text)

        val normalized = StringBuilder()
        val originalStartByIndex = mutableListOf<Int>()
        val originalEndByIndex = mutableListOf<Int>()
        var index = 0
        while (index < text.length) {
            val codePoint = text.codePointAt(index)
            val end = index + Character.charCount(codePoint)
            val folded = normalize(String(Character.toChars(codePoint)))
            folded.forEach { character ->
                normalized.append(character)
                originalStartByIndex += index
                originalEndByIndex += end
            }
            index = end
        }

        val spans = mutableListOf<IntRange>()
        terms.forEach { term ->
            var searchFrom = 0
            while (searchFrom <= normalized.length - term.length) {
                val foundAt = normalized.indexOf(term, searchFrom)
                if (foundAt < 0) break
                spans += originalStartByIndex[foundAt] until originalEndByIndex[foundAt + term.lastIndex]
                searchFrom = foundAt + term.length
            }
        }
        if (spans.isEmpty()) return AnnotatedString(text)

        return AnnotatedString.Builder(text).apply {
            spans.distinct().forEach { span ->
                addStyle(
                    style = SpanStyle(fontWeight = FontWeight.Bold),
                    start = span.first,
                    end = span.last + 1
                )
            }
        }.toAnnotatedString()
    }

    private fun tokenize(value: String): List<String> =
        value.split(Regex("[^\\p{L}\\p{N}]+")).filter(String::isNotEmpty)

    private fun normalize(value: String): String =
        Normalizer.normalize(value, Normalizer.Form.NFD)
            .filterNot { Character.getType(it) == Character.NON_SPACING_MARK.toInt() }
            .lowercase(Locale.ROOT)
}
