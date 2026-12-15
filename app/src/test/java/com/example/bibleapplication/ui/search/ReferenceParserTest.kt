package com.example.bibleapplication.ui.search

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReferenceParserTest {
    @Test fun isaiahVariants() {
        assertEquals(23, ReferenceParser.parse("Ésaïe 1", FULL_BOOKS)?.bookPosition)
        assertEquals(23, ReferenceParser.parse("Esaie 1", FULL_BOOKS)?.bookPosition)
        assertEquals(23, ReferenceParser.parse("Isaïe 1", FULL_BOOKS)?.bookPosition)
        assertEquals(23, ReferenceParser.parse("esaie 1", FULL_BOOKS)?.bookPosition)
    }

    @Test fun bookAliasesWork() {
        assertEquals(26, ReferenceParser.parse("Ez 1", BOOKS)?.bookPosition)
        assertEquals(37, ReferenceParser.parse("Ag 1", FULL_BOOKS)?.bookPosition)
        assertEquals(33, ReferenceParser.parse("Mi 1", FULL_BOOKS)?.bookPosition)
        assertEquals(28, ReferenceParser.parse("Os 1", FULL_BOOKS)?.bookPosition)
        assertEquals(29, ReferenceParser.parse("Jl 1", FULL_BOOKS)?.bookPosition)
        assertEquals(22, ReferenceParser.parse("Cantique 1", FULL_BOOKS)?.bookPosition)
        assertEquals(44, ReferenceParser.parse("Actes des Apotres 1", FULL_BOOKS)?.bookPosition)
        assertEquals(66, ReferenceParser.parse("Revelation 1", FULL_BOOKS)?.bookPosition)
    }

    @Test fun frenchAbbreviationsParse() {
        val cases = mapOf(
            "Gn" to 1, "Ex" to 2, "Lv" to 3, "Nb" to 4, "Dt" to 5,
            "Jos" to 6, "Jg" to 7, "Rt" to 8, "1S" to 9, "2S" to 10,
            "1R" to 11, "2R" to 12, "1Ch" to 13, "2Ch" to 14,
            "Esd" to 15, "Ne" to 16, "Est" to 17, "Ps" to 19,
            "Pr" to 20, "Ec" to 21, "Ct" to 22, "Es" to 23,
            "Jr" to 24, "Lm" to 25, "Ez" to 26, "Dn" to 27,
            "Os" to 28, "Jl" to 29, "Am" to 30, "Ab" to 31,
            "Jon" to 32, "Mi" to 33, "Na" to 34, "Ha" to 35,
            "So" to 36, "Ag" to 37, "Za" to 38, "Ml" to 39,
            "Mt" to 40, "Mc" to 41, "Lc" to 42, "Jn" to 43,
            "Ac" to 44, "Rm" to 45, "1Co" to 46, "2Co" to 47,
            "Ga" to 48, "Ep" to 49, "Ph" to 50, "Col" to 51,
            "1Th" to 52, "2Th" to 53, "1Ti" to 54, "2Ti" to 55,
            "Tt" to 56, "Phm" to 57, "He" to 58, "Ja" to 59,
            "1P" to 60, "2P" to 61, "1Jn" to 62, "2Jn" to 63,
            "3Jn" to 64, "Jud" to 65, "Ap" to 66
        )
        cases.forEach { (abbreviation, position) ->
            val result = ReferenceParser.parse("$abbreviation 1", FULL_BOOKS)
            assertEquals("Failed abbreviation $abbreviation", position, result?.bookPosition)
        }
    }

    @Test fun bookOnlyUniqueNameAliasAndPrefix() {
        assertEquals(43, ReferenceParser.parseBook("Jean", FULL_BOOKS)?.position)
        assertEquals(43, ReferenceParser.parseBook("Jn", FULL_BOOKS)?.position)
        assertEquals(23, ReferenceParser.parseBook("esaie", FULL_BOOKS)?.position)
        assertNull(ReferenceParser.parseBook("a", FULL_BOOKS))
        assertNull(ReferenceParser.parseBook("sa", FULL_BOOKS))
    }

    @Test
    fun parsesFullNamesAndChapterVerseSeparators() {
        assertEquals(
            ParsedReference("JHN", "Jean", 43, 3, 16),
            ReferenceParser.parse("Jean 3:16", BOOKS)
        )
        assertEquals(
            ParsedReference("JHN", "Jean", 43, 3, 16),
            ReferenceParser.parse("jean 3 16", BOOKS)
        )
        assertEquals(
            ParsedReference("PSA", "Psaumes", 19, 23, null),
            ReferenceParser.parse("Psaumes 23", BOOKS)
        )
    }

    @Test
    fun matchesAccentsCaseAndUniquePrefixes() {
        assertEquals(
            ParsedReference("EZK", "Ézéchiel", 26, 1, null),
            ReferenceParser.parse("eZeChIeL 1", BOOKS)
        )
        assertEquals(
            ParsedReference("GEN", "Genèse", 1, 1, null),
            ReferenceParser.parse("gen 1", BOOKS)
        )
        assertEquals(
            ParsedReference("REV", "Apocalypse", 66, 22, null),
            ReferenceParser.parse("apo 22", BOOKS)
        )
        assertNull(ReferenceParser.parse("ge 1", BOOKS))
    }

    @Test
    fun parsesNumberedBookNamesWithAndWithoutSpace() {
        assertEquals(
            ParsedReference("1JN", "1 Jean", 62, 2, null),
            ReferenceParser.parse("1 Jean 2", BOOKS)
        )
        assertEquals(
            ParsedReference("1JN", "1 Jean", 62, 2, 5),
            ReferenceParser.parse("1jean 2:5", BOOKS)
        )
        assertEquals(
            ParsedReference("2CO", "2 Corinthiens", 47, 3, null),
            ReferenceParser.parse("2 corinthiens 3", BOOKS)
        )
    }

    @Test
    fun rejectsAmbiguousAndOutOfRangeReferences() {
        val ambiguousBooks = listOf(
            ReferenceBook("A", "Test", 1, 10),
            ReferenceBook("B", "Testament", 2, 10)
        )
        assertNull(ReferenceParser.parse("tes 1", ambiguousBooks))
        assertNull(ReferenceParser.parse("1 ch 2", BOOKS))
        assertNull(ReferenceParser.parse("Jean 0", BOOKS))
        assertNull(ReferenceParser.parse("Jean 22", BOOKS))
        assertNull(ReferenceParser.parse("Jean 3:0", BOOKS))
        assertNull(ReferenceParser.parse("Jean 3:16 extra", BOOKS))
    }

    @Test
    fun ordinaryTextDoesNotParseAsAReference() {
        assertNull(ReferenceParser.parse("Dieu", BOOKS))
        assertNull(ReferenceParser.parse("Dieu 1", BOOKS))
        assertNull(ReferenceParser.parse("", BOOKS))
    }

    private companion object {
        val FULL_BOOKS = listOf(
            ReferenceBook("GEN","Genèse",1,50), ReferenceBook("EXO","Exode",2,40),
            ReferenceBook("LEV","Lévitique",3,27), ReferenceBook("NUM","Nombres",4,36),
            ReferenceBook("DEU","Deutéronome",5,34), ReferenceBook("JOS","Josué",6,24),
            ReferenceBook("JDG","Juges",7,21), ReferenceBook("RUT","Ruth",8,4),
            ReferenceBook("1SA","1 Samuel",9,31), ReferenceBook("2SA","2 Samuel",10,24),
            ReferenceBook("1KI","1 Rois",11,22), ReferenceBook("2KI","2 Rois",12,25),
            ReferenceBook("1CH","1 Chroniques",13,29), ReferenceBook("2CH","2 Chroniques",14,36),
            ReferenceBook("EZR","Esdras",15,10), ReferenceBook("NEH","Néhémie",16,13),
            ReferenceBook("EST","Esther",17,10), ReferenceBook("JOB","Job",18,42),
            ReferenceBook("PSA","Psaumes",19,150), ReferenceBook("PRO","Proverbes",20,31),
            ReferenceBook("ECC","Ecclésiaste",21,12),
            ReferenceBook("SNG","Cantique des Cantiques",22,8),
            ReferenceBook("ISA","Ésaïe",23,66), ReferenceBook("JER","Jérémie",24,52),
            ReferenceBook("LAM","Lamentations",25,5), ReferenceBook("EZK","Ézéchiel",26,48),
            ReferenceBook("DAN","Daniel",27,12), ReferenceBook("HOS","Osée",28,14),
            ReferenceBook("JOE","Joël",29,3), ReferenceBook("AMO","Amos",30,9),
            ReferenceBook("OBA","Abdias",31,1), ReferenceBook("JON","Jonas",32,4),
            ReferenceBook("MIC","Michée",33,7), ReferenceBook("NAM","Nahum",34,3),
            ReferenceBook("HAB","Habacuc",35,3), ReferenceBook("ZEP","Sophonie",36,3),
            ReferenceBook("HAG","Aggée",37,2), ReferenceBook("ZEC","Zacharie",38,14),
            ReferenceBook("MAL","Malachie",39,4), ReferenceBook("MAT","Matthieu",40,28),
            ReferenceBook("MRK","Marc",41,16), ReferenceBook("LUK","Luc",42,24),
            ReferenceBook("JHN","Jean",43,21), ReferenceBook("ACT","Actes",44,28),
            ReferenceBook("ROM","Romains",45,16),
            ReferenceBook("1CO","1 Corinthiens",46,16), ReferenceBook("2CO","2 Corinthiens",47,13),
            ReferenceBook("GAL","Galates",48,6), ReferenceBook("EPH","Éphésiens",49,6),
            ReferenceBook("PHP","Philippiens",50,4), ReferenceBook("COL","Colossiens",51,4),
            ReferenceBook("1TH","1 Thessaloniciens",52,5), ReferenceBook("2TH","2 Thessaloniciens",53,3),
            ReferenceBook("1TI","1 Timothée",54,6), ReferenceBook("2TI","2 Timothée",55,4),
            ReferenceBook("TIT","Tite",56,3), ReferenceBook("PHM","Philémon",57,1),
            ReferenceBook("HEB","Hébreux",58,13), ReferenceBook("JAS","Jacques",59,5),
            ReferenceBook("1PE","1 Pierre",60,5), ReferenceBook("2PE","2 Pierre",61,3),
            ReferenceBook("1JN","1 Jean",62,5), ReferenceBook("2JN","2 Jean",63,1),
            ReferenceBook("3JN","3 Jean",64,1), ReferenceBook("JUD","Jude",65,1),
            ReferenceBook("REV","Apocalypse",66,22)
        )
        val BOOKS = listOf(
            ReferenceBook("GEN", "Genèse", 1, 50),
            ReferenceBook("PSA", "Psaumes", 19, 150),
            ReferenceBook("JHN", "Jean", 43, 21),
            ReferenceBook("REV", "Apocalypse", 66, 22),
            ReferenceBook("EZK", "Ézéchiel", 26, 48),
            ReferenceBook("1JN", "1 Jean", 62, 5),
            ReferenceBook("2CO", "2 Corinthiens", 47, 13)
        )
    }
}
