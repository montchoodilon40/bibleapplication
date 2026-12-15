package com.example.bibleapplication

import android.util.Log
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.bibleapplication.data.local.BibleDatabase
import com.example.bibleapplication.ui.search.SearchQueryBuilder
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BibleDatabaseIntegrityTest {
    @Test
    fun safeSearchFindsFilsUniqueAndHandlesAccentAndOperatorInput() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val databaseName = "bible-search-test.db"
        context.deleteDatabase(databaseName)
        val database = BibleDatabase.create(context, databaseName)
        try {
            val dao = database.bibleDao()
            val filsUnique = dao.searchVerses(
                checkNotNull(SearchQueryBuilder.build("Fils unique")),
                200
            ).first()
            assertTrue(filsUnique.any {
                it.bookId == "JHN" && it.chapter == 3 && it.verse == 16
            })

            val eternCount = dao.countSearch(checkNotNull(SearchQueryBuilder.build("etern")))
            val eternelCount = dao.countSearch(checkNotNull(SearchQueryBuilder.build("eternel")))
            assertTrue("A prefix must include all full-word matches", eternCount >= eternelCount)
            assertTrue(dao.countSearch(checkNotNull(SearchQueryBuilder.build("éternell"))) > 0)
            assertTrue(dao.countSearch(checkNotNull(SearchQueryBuilder.build("eter"))) > 0)

            val accentedCount = dao.countSearch(
                checkNotNull(SearchQueryBuilder.build("éternelle"))
            )
            val unaccentedCount = dao.countSearch(
                checkNotNull(SearchQueryBuilder.build("eternelle"))
            )
            assertEquals(accentedCount, unaccentedCount)

            listOf("\"abc", "OR", "NEAR").forEach { input ->
                val query = SearchQueryBuilder.build(input)
                if (query != null) {
                    dao.searchVerses(query, 200).first()
                    dao.countSearch(query)
                }
            }
        } finally {
            database.close()
            context.deleteDatabase(databaseName)
        }
    }

    @Test
    fun accentSearchDiagnosticComparesFtsMatchCounts() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val databaseName = "bible-search-diagnostic.db"
        context.deleteDatabase(databaseName)
        val database = BibleDatabase.create(context, databaseName)
        try {
            val sqlDatabase = database.openHelper.readableDatabase
            fun matchCount(term: String): Int =
                sqlDatabase.query(
                    "SELECT COUNT(*) FROM verse_fts WHERE verse_fts MATCH ?",
                    arrayOf(term)
                ).use { cursor ->
                    assertTrue(cursor.moveToFirst())
                    cursor.getInt(0)
                }

            val unaccentedEternal = matchCount("eternel")
            val accentedEternal = matchCount("Éternel")
            val unaccentedEternalFeminine = matchCount("eternelle")
            val accentedEternalFeminine = matchCount("éternelle")
            val prefixForms = listOf(
                "etern" to listOf("\"etern\"*", "\"etern*\"", "etern*"),
                "eter" to listOf("\"eter\"*", "\"eter*\"", "eter*"),
                "éternell" to listOf("\"éternell\"*", "\"éternell*\"", "éternell*"),
                "fils unique" to listOf(
                    "\"fils unique\"*",
                    "\"fils unique*\"",
                    "fils unique*",
                    "fils* unique*"
                )
            ).map { (term, forms) ->
                term to forms.map { form -> form to matchCount(form) }
            }
            Log.i(
                "BibleSearchDiagnostic",
                "FTS4 tokenizer=unicode61 remove_diacritics=1; eternel=$unaccentedEternal, " +
                    "Éternel=$accentedEternal; eternelle=$unaccentedEternalFeminine, " +
                    "éternelle=$accentedEternalFeminine; prefixForms=$prefixForms"
            )
            assertEquals(unaccentedEternal, accentedEternal)
            assertEquals(unaccentedEternalFeminine, accentedEternalFeminine)
            assertTrue(prefixForms.first { it.first == "etern" }.second.last().second > 0)
        } finally {
            database.close()
            context.deleteDatabase(databaseName)
        }
    }

    @Test
    fun bundledBibleHasExpectedIntegrity() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val databaseName = "bible-integrity-test.db"
        context.deleteDatabase(databaseName)
        val database = BibleDatabase.create(context, databaseName)

        try {
            val dao = database.bibleDao()
            val books = dao.getBooks().first()
            val bookPositions = books.associate { it.id to it.position }
            val readableDatabase = database.openHelper.readableDatabase
            val verseCount = readableDatabase.query(
                "SELECT COUNT(*) FROM verses"
            ).use { cursor ->
                assertTrue(cursor.moveToFirst())
                cursor.getInt(0)
            }
            val uniqueVerseIdCount = readableDatabase.query(
                "SELECT COUNT(DISTINCT id) FROM verses"
            ).use { cursor ->
                assertTrue(cursor.moveToFirst())
                cursor.getInt(0)
            }
            val emptyVerseCount = readableDatabase.query(
                "SELECT COUNT(*) FROM verses WHERE length(trim(text)) = 0"
            ).use { cursor ->
                assertTrue(cursor.moveToFirst())
                cursor.getInt(0)
            }
            val actualVerseCounts = readableDatabase.query(
                "SELECT bookId, COUNT(*) FROM verses GROUP BY bookId"
            ).use { cursor ->
                buildMap {
                    while (cursor.moveToNext()) {
                        put(cursor.getString(0), cursor.getInt(1))
                    }
                }
            }
            val verseNumbersByChapter = readableDatabase.query(
                "SELECT bookId, chapter, verse FROM verses ORDER BY bookId, chapter, verse"
            ).use { cursor ->
                buildMap<Pair<String, Int>, MutableList<Int>> {
                    while (cursor.moveToNext()) {
                        val key = cursor.getString(0) to cursor.getInt(1)
                        getOrPut(key) { mutableListOf() }.add(cursor.getInt(2))
                    }
                }
            }
            val duplicateVerses = verseNumbersByChapter.flatMap { (chapter, verseNumbers) ->
                verseNumbers.groupingBy { it }.eachCount()
                    .filterValues { it > 1 }
                    .keys
                    .map { verse -> "${chapter.first} ${chapter.second}:$verse" }
            }
            val verseGaps = verseNumbersByChapter.flatMap { (chapter, verseNumbers) ->
                val distinctVerses = verseNumbers.distinct().sorted()
                val missingVerses = (1..(distinctVerses.lastOrNull() ?: 0))
                    .filterNot(distinctVerses.toSet()::contains)
                missingVerses.map { verse -> "${chapter.first} ${chapter.second}:$verse" }
            }
            val chapterNumbersByBook = verseNumbersByChapter.keys
                .groupBy({ it.first }, { it.second })
                .mapValues { (_, chapters) -> chapters.distinct().sorted() }
            val chapterCountMismatches = books.mapNotNull { book ->
                val chapters = chapterNumbersByBook[book.id].orEmpty()
                val missingChapters = (1..book.chapterCount).filterNot(chapters.toSet()::contains)
                if (chapters.size != book.chapterCount || missingChapters.isNotEmpty()) {
                    "${book.id}: déclaré=${book.chapterCount}, réel=${chapters.size}, manquants=$missingChapters"
                } else {
                    null
                }
            }
            val chapterSequenceIssues = books.mapNotNull { book ->
                val chapters = chapterNumbersByBook[book.id].orEmpty()
                val expectedChapters = (1..book.chapterCount).toList()
                if (chapters == expectedChapters) null else
                    "${book.id}: obtenu=$chapters, attendu=$expectedChapters"
            }
            val chapterCount = books.sumOf { it.chapterCount }
            val oldTestamentCount = books.count { it.testament == "AT" }
            val newTestamentCount = books.count { it.testament == "NT" }
            val expectedVerseCounts = expectedReferenceVerseCounts
            val differences = expectedVerseCounts.mapNotNull { (bookId, expected) ->
                val actual = actualVerseCounts[bookId] ?: 0
                if (actual == expected) null else Triple(bookId, actual, actual - expected)
            }
            val totalDelta = verseCount - 31_102
            val totalDeltaLabel = if (totalDelta > 0) "+$totalDelta" else "$totalDelta"

            val jeremiah = dao.getVerse("JER", 7, 7)
            val john = dao.getVerse("JHN", 3, 16)
            val searchResults = dao.searchVerses("\"commencement\"*", 200).first()
            val psalmVerseCounts = listOf(3, 23, 51).associateWith { chapter ->
                verseNumbersByChapter["PSA" to chapter].orEmpty().size
            }
            val markSixteenVerses = verseNumbersByChapter["MRK" to 16].orEmpty()
                .distinct()
                .sorted()
                .filter { it in 1..3 }
                .mapNotNull { verse -> dao.getVerse("MRK", 16, verse)?.let { verse to it.text.take(60) } }
            val summary = buildString {
                appendLine("Contrôle d'intégrité de la Bible (LSG 1910)")
                appendLine("| Contrôle | Attendu | Obtenu | Résultat |")
                appendLine("|---|---:|---:|---|")
                appendLine("| Livres | 66 (39 AT + 27 NT) | ${books.size} ($oldTestamentCount AT + $newTestamentCount NT) | ${if (books.size == 66 && oldTestamentCount == 39 && newTestamentCount == 27) "OK" else "ÉCHEC"} |")
                appendLine("| Chapitres | 1 189 | $chapterCount | ${if (chapterCount == 1_189) "OK" else "ÉCHEC"} |")
                appendLine("| Versets (référence) | 31 102 | $verseCount | ${if (verseCount == 31_102) "OK" else "ÉCART ($totalDeltaLabel)"} |")
                appendLine("| Identifiants de verset distincts | $verseCount | $uniqueVerseIdCount | ${if (uniqueVerseIdCount == verseCount) "OK" else "ÉCHEC"} |")
                appendLine("| Doublons (livre, chapitre, verset) | 0 | ${duplicateVerses.size} | ${if (duplicateVerses.isEmpty()) "OK" else duplicateVerses.joinToString()} |")
                appendLine("| Trous dans les chapitres | 0 | ${verseGaps.size} | ${if (verseGaps.isEmpty()) "OK" else verseGaps.joinToString()} |")
                appendLine("| Séquences de chapitres | continues | ${chapterSequenceIssues.size} anomalie(s) | ${if (chapterSequenceIssues.isEmpty()) "OK" else chapterSequenceIssues.joinToString("; ")} |")
                appendLine("| chapterCount vs chapitres réels | identiques | ${chapterCountMismatches.size} anomalie(s) | ${if (chapterCountMismatches.isEmpty()) "OK" else chapterCountMismatches.joinToString("; ")} |")
                appendLine("| Psaumes 3 / 23 / 51 | versets présents | ${psalmVerseCounts.entries.joinToString { "${it.key}: ${it.value}" }} |")
                appendLine("| Marc 16:1-3 | texte (60 caractères max.) | ${markSixteenVerses.joinToString { "${it.first}: ${it.second}" }} |")
                appendLine("| Versets vides | 0 | $emptyVerseCount | ${if (emptyVerseCount == 0) "OK" else "ÉCHEC"} |")
                appendLine("| Jérémie 7:7 | présent, texte non vide | ${if (jeremiah?.text?.isNotBlank() == true) "présent" else "absent/vide"} | ${if (jeremiah?.text?.isNotBlank() == true) "OK" else "ÉCHEC"} |")
                appendLine("| Jean 3:16 | présent, texte non vide | ${if (john?.text?.isNotBlank() == true) "présent" else "absent/vide"} | ${if (john?.text?.isNotBlank() == true) "OK" else "ÉCHEC"} |")
                appendLine("| Recherche FTS | « commencement » | ${searchResults.size} résultat(s) | ${if (searchResults.isNotEmpty()) "OK" else "ÉCHEC"} |")
                appendLine("Écarts par livre par rapport au décompte de référence de 31 102 versets :")
                differences.forEach { (bookId, actual, delta) ->
                    val name = books.firstOrNull { it.id == bookId }?.name ?: bookId
                    val deltaLabel = if (delta > 0) "+$delta" else "$delta"
                    appendLine("| $name ($bookId) | ${expectedVerseCounts.getValue(bookId)} | $actual | $deltaLabel |")
                }
            }
            Log.i(TAG, summary)

            assertEquals(66, books.size)
            assertEquals((1..66).toList(), books.map { it.position }.sorted())
            assertEquals(66, books.map { it.position }.distinct().size)
            assertEquals(
                mapOf("GEN" to 1, "PSA" to 19, "MAL" to 39, "MAT" to 40, "REV" to 66),
                mapOf("GEN" to bookPositions["GEN"], "PSA" to bookPositions["PSA"],
                    "MAL" to bookPositions["MAL"], "MAT" to bookPositions["MAT"],
                    "REV" to bookPositions["REV"])
            )
            assertEquals(39, oldTestamentCount)
            assertEquals(27, newTestamentCount)
            assertTrue(books.all { it.testament == "AT" || it.testament == "NT" })
            assertEquals(1_189, chapterCount)
            assertEquals(31_170, verseCount)
            assertEquals(verseCount, uniqueVerseIdCount)
            assertEquals(31_102, expectedVerseCounts.values.sum())
            assertEquals(
                listOf(
                    Triple("1SA", 811, 1),
                    Triple("1KI", 817, 1),
                    Triple("JOB", 1_069, -1),
                    Triple("PSA", 2_527, 66),
                    Triple("ISA", 1_291, -1),
                    Triple("MRK", 680, 2),
                    Triple("ACT", 1_006, -1),
                    Triple("2CO", 256, -1),
                    Triple("3JN", 15, 1),
                    Triple("REV", 405, 1)
                ),
                differences
            )
            assertEquals(0, emptyVerseCount)
            assertTrue("Doublons de versets: $duplicateVerses", duplicateVerses.isEmpty())
            assertTrue("Trous dans les versets: $verseGaps", verseGaps.isEmpty())
            assertTrue("Séquences de chapitres incorrectes: $chapterSequenceIssues", chapterSequenceIssues.isEmpty())
            assertTrue("chapterCount incorrect: $chapterCountMismatches", chapterCountMismatches.isEmpty())
            assertNotNull(jeremiah)
            assertFalse(jeremiah?.text.isNullOrBlank())
            assertNotNull(john)
            assertFalse(john?.text.isNullOrBlank())
            assertTrue(searchResults.isNotEmpty())
        } finally {
            database.close()
            context.deleteDatabase(databaseName)
        }
    }

    private companion object {
        const val TAG = "BibleIntegrity"

        val expectedReferenceVerseCounts = mapOf(
            "GEN" to 1_533,
            "EXO" to 1_213,
            "LEV" to 859,
            "NUM" to 1_288,
            "DEU" to 959,
            "JOS" to 658,
            "JDG" to 618,
            "RUT" to 85,
            "1SA" to 810,
            "2SA" to 695,
            "1KI" to 816,
            "2KI" to 719,
            "1CH" to 942,
            "2CH" to 822,
            "EZR" to 280,
            "NEH" to 406,
            "EST" to 167,
            "JOB" to 1_070,
            "PSA" to 2_461,
            "PRO" to 915,
            "ECC" to 222,
            "SNG" to 117,
            "ISA" to 1_292,
            "JER" to 1_364,
            "LAM" to 154,
            "EZK" to 1_273,
            "DAN" to 357,
            "HOS" to 197,
            "JOL" to 73,
            "AMO" to 146,
            "OBA" to 21,
            "JON" to 48,
            "MIC" to 105,
            "NAM" to 47,
            "HAB" to 56,
            "ZEP" to 53,
            "HAG" to 38,
            "ZEC" to 211,
            "MAL" to 55,
            "MAT" to 1_071,
            "MRK" to 678,
            "LUK" to 1_151,
            "JHN" to 879,
            "ACT" to 1_007,
            "ROM" to 433,
            "1CO" to 437,
            "2CO" to 257,
            "GAL" to 149,
            "EPH" to 155,
            "PHP" to 104,
            "COL" to 95,
            "1TH" to 89,
            "2TH" to 47,
            "1TI" to 113,
            "2TI" to 83,
            "TIT" to 46,
            "PHM" to 25,
            "HEB" to 303,
            "JAS" to 108,
            "1PE" to 105,
            "2PE" to 61,
            "1JN" to 105,
            "2JN" to 13,
            "3JN" to 14,
            "JUD" to 25,
            "REV" to 404
        )
    }
}
