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
    fun parseBook(input: String, books: List<ReferenceBook>): ReferenceBook? {
        val normalizedInput = normalize(input)
        if (normalizedInput.isEmpty()) return null
        val matches = books.filter { book ->
            val candidates = bookAliases(book).map(::normalize)
            candidates.any { alias ->
                alias == normalizedInput ||
                    (normalizedInput.length >= 3 && alias.startsWith(normalizedInput))
            } || (normalizedInput.length >= 3 &&
                normalize(book.name).startsWith(normalizedInput))
        }.distinctBy { it.position }
        return matches.singleOrNull()
    }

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
            addAll(bookAliases(book).map(::normalize))
            val numberedName = NUMBERED_NAME.matchEntire(normalizedName)
            if (numberedName != null) {
                add(numberedName.groupValues[1] + numberedName.groupValues[2])
            }
        }.distinct()

        return aliases.asSequence()
            .sortedByDescending { it.length }
            .filter { alias ->
                val normalizedInput = input
                normalizedInput == alias ||
                    (normalizedInput.startsWith(alias) &&
                        (normalizedInput.length == alias.length ||
                            normalizedInput[alias.length].isWhitespace()))
            }
            .mapNotNull { alias ->
                val remainder = input.substring(alias.length).trim()
                remainder.takeIf(String::isNotEmpty)
            }
            .firstOrNull()
            ?: aliases.asSequence()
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

    private fun bookAliases(book: ReferenceBook): Set<String> =
        mapOf(
            1 to setOf("gn", "genese", "genesis"),
            2 to setOf("ex", "exode"),
            3 to setOf("lv", "levitique"),
            4 to setOf("nb", "nombres"),
            5 to setOf("dt", "deuteronome"),
            6 to setOf("jos", "josue"),
            7 to setOf("jg", "juges"),
            8 to setOf("rt", "ruth"),
            9 to setOf("1s", "1 samuel"),
            10 to setOf("2s", "2 samuel"),
            11 to setOf("1r", "1 rois"),
            12 to setOf("2r", "2 rois"),
            13 to setOf("1ch", "1 chroniques"),
            14 to setOf("2ch", "2 chroniques"),
            15 to setOf("esd", "esdras"),
            16 to setOf("ne", "nehemie"),
            17 to setOf("est", "esther"),
            18 to setOf("jb", "job"),
            19 to setOf("ps", "psaumes", "psaume"),
            20 to setOf("pr", "proverbes"),
            21 to setOf("ec", "ecclesiaste"),
            22 to setOf("ct", "cantique", "cantiques", "cantique des cantiques"),
            23 to setOf("es", "esaie", "esaïe", "isaie", "isaïe"),
            24 to setOf("jr", "jeremie"),
            25 to setOf("lm", "lamentations"),
            26 to setOf("ez", "ezechiel"),
            27 to setOf("dn", "daniel"),
            28 to setOf("os", "osee"),
            29 to setOf("jl", "joel"),
            30 to setOf("am", "amos"),
            31 to setOf("ab", "abdias"),
            32 to setOf("jon", "jonas"),
            33 to setOf("mi", "michee"),
            34 to setOf("na", "nahum"),
            35 to setOf("ha", "habacuc"),
            36 to setOf("so", "sophonie"),
            37 to setOf("ag", "agee"),
            38 to setOf("za", "zacharie"),
            39 to setOf("ml", "malachie"),
            40 to setOf("mt", "matthieu"),
            41 to setOf("mc", "marc"),
            42 to setOf("lc", "luc"),
            43 to setOf("jn", "jean"),
            44 to setOf("ac", "actes", "actes des apotres"),
            45 to setOf("rm", "romains"),
            46 to setOf("1co", "1 corinthiens"),
            47 to setOf("2co", "2 corinthiens"),
            48 to setOf("ga", "galates"),
            49 to setOf("ep", "éphésiens", "ephesiens"),
            50 to setOf("ph", "philippiens"),
            51 to setOf("col", "colossiens"),
            52 to setOf("1th", "1 thessaloniciens"),
            53 to setOf("2th", "2 thessaloniciens"),
            54 to setOf("1ti", "1 timothee"),
            55 to setOf("2ti", "2 timothee"),
            56 to setOf("tt", "tite"),
            57 to setOf("phm", "philemon"),
            58 to setOf("he", "hebreux"),
            59 to setOf("ja", "jacques"),
            60 to setOf("1p", "1 pierre"),
            61 to setOf("2p", "2 pierre"),
            62 to setOf("1jn", "1 jean"),
            63 to setOf("2jn", "2 jean"),
            64 to setOf("3jn", "3 jean"),
            65 to setOf("jud", "jude"),
            66 to setOf("ap", "apocalypse", "revelation")
        )[book.position].orEmpty()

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
