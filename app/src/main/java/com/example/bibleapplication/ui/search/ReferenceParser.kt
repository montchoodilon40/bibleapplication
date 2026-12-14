package com.example.bibleapplication.ui.search

import java.text.Normalizer
import java.util.Locale

data class ReferenceBook(
    val id: String,
    val name: String,
    val position: Int,
    val chapterCount: Int
)

data class ParsedReference(
    val bookId: String,
    val bookName: String,
    val bookPosition: Int,
    val chapter: Int,
    val verse: Int?
)

object ReferenceParser {
    fun parse(input: String, books: List<ReferenceBook>): ParsedReference? {
        val normalizedInput = normalize(input)
        if (normalizedInput.isEmpty()) return null

        val candidates = books.mapNotNull { book ->
            matchingRemainder(normalizedInput, book)?.let { remainder -> book to remainder }
        }
        if (candidates.map { it.first.position }.distinct().size != 1) return null

        val (book, remainder) = candidates.first()
        val location = LOCATION.matchEntire(remainder) ?: return null
        val chapter = location.groupValues[1].toIntOrNull() ?: return null
        val verse = location.groupValues[2].takeIf(String::isNotEmpty)?.toIntOrNull()
        if (chapter !in 1..book.chapterCount || (location.groupValues[2].isNotEmpty() && (verse ?: 0) < 1)) {
            return null
        }
        return ParsedReference(
            bookId = book.id,
            bookName = book.name,
            bookPosition = book.position,
            chapter = chapter,
            verse = verse
        )
    }

    private fun matchingRemainder(input: String, book: ReferenceBook): String? {
        val normalizedName = normalize(book.name)
        val aliases = buildList {
            add(normalizedName)
            val numberedName = NUMBERED_NAME.matchEntire(normalizedName)
            if (numberedName != null) {
                add(numberedName.groupValues[1] + numberedName.groupValues[2])
            }
        }.distinct()

        return aliases.asSequence()
            .flatMap { alias ->
                (3..alias.length).asSequence()
                    .filter { length -> !alias[length - 1].isWhitespace() }
                    .map { length -> alias.substring(0, length) }
            }
            .filter { prefix -> prefix.count(Char::isLetter) >= MIN_BOOK_PREFIX_LETTERS }
            .firstNotNullOfOrNull { prefix ->
                if (!input.startsWith(prefix)) return@firstNotNullOfOrNull null
                val remainderStart = prefix.length
                if (remainderStart < input.length && !input[remainderStart].isWhitespace()) {
                    return@firstNotNullOfOrNull null
                }
                input.substring(remainderStart).trim()
            }
    }

    private fun normalize(value: String): String =
        Normalizer.normalize(value, Normalizer.Form.NFD)
            .filterNot { Character.getType(it) == Character.NON_SPACING_MARK.toInt() }
            .lowercase(Locale.ROOT)
            .replace(NON_ALPHANUMERIC, " ")
            .trim()
            .replace(MULTIPLE_SPACES, " ")

    private val LOCATION = Regex("(\\d+)(?:\\s+(\\d+))?")
    private val NUMBERED_NAME = Regex("^(\\d+)\\s+(.+)$")
    private val NON_ALPHANUMERIC = Regex("[^\\p{L}\\p{N}]+")
    private val MULTIPLE_SPACES = Regex("\\s+")
    private const val MIN_BOOK_PREFIX_LETTERS = 3
}
