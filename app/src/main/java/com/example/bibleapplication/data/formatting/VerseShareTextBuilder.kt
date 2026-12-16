package com.example.bibleapplication.data.formatting

import java.util.Locale

data class ShareVerse(
    val number: Int,
    val text: String
)

object VerseShareTextBuilder {
    fun build(
        bookName: String,
        chapter: Int,
        translation: String,
        selectedVerses: List<ShareVerse>,
        referenceFormat: String
    ): String {
        require(selectedVerses.isNotEmpty()) { "At least one verse must be selected" }
        val verses = selectedVerses.distinctBy { it.number }.sortedBy { it.number }
        val content = if (verses.size == 1) {
            verses.single().text
        } else {
            verses.joinToString("\n") { "${it.number} ${it.text}" }
        }
        val range = VerseRangeFormatter.format(verses.map { it.number })
        val reference = String.format(
            Locale.ROOT,
            referenceFormat,
            bookName,
            chapter,
            range,
            translation
        )
        return "$content\n$reference"
    }
}
