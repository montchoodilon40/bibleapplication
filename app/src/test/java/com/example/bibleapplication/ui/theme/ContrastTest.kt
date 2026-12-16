package com.example.bibleapplication.ui.theme

import org.junit.Assert.assertTrue
import org.junit.Test

class ContrastTest {
    @Test
    fun completeTerracottaPaletteMeetsContrastRequirements() {
        val lightPairs = mapOf(
            "onPrimary" to (0xFFFFFF to 0x9A4A2B),
            "onPrimaryContainer" to (0x3B1707 to 0xFFDBCB),
            "onSecondaryContainer" to (0x2C1710 to 0xF3DDD3),
            "onSurface" to (0x231A15 to 0xFFF9F5),
            "onSurfaceVariant" to (0x52443C to 0xF3DFD5),
            "primaryOnBackground" to (0x9A4A2B to 0xFFF9F5)
        )
        lightPairs.forEach { (name, pair) ->
            assertTrue(
                "$name light contrast",
                Contrast.contrastRatio(pair.first, pair.second) >= 4.5
            )
        }

        val darkPairs = mapOf(
            "onPrimary" to (0x5B1F06 to 0xFFB59B),
            "onPrimaryContainer" to (0xFFDBCB to 0x7A3416),
            "onSecondaryContainer" to (0xFFDBCF to 0x5D4034),
            "onSurface" to (0xEDE0DA to 0x1B1715),
            "onSurfaceVariant" to (0xD8C2B8 to 0x52443C),
            "primaryOnBackground" to (0xFFB59B to 0x1B1715)
        )
        darkPairs.forEach { (name, pair) ->
            assertTrue(
                "$name dark contrast",
                Contrast.contrastRatio(pair.first, pair.second) >= 4.5
            )
        }
    }
    @Test
    fun lightHeaderAndTextMeetContrastRequirements() {
        val header = 0xF6DCCB
        val page = 0xFFF9F5
        val text = 0x3B2418
        assertTrue(
            "Header/page ratio",
            Contrast.contrastRatio(header, page) >= 1.15
        )
        assertTrue(
            "Text/header ratio",
            Contrast.contrastRatio(text, header) >= 4.5
        )
    }

    @Test
    fun darkHeaderAndTextMeetContrastRequirements() {
        val header = 0x4A3329
        val page = 0x1B1715
        val text = 0xFFE8DD
        assertTrue(
            "Header/page ratio",
            Contrast.contrastRatio(header, page) >= 1.15
        )
        assertTrue(
            "Text/header ratio",
            Contrast.contrastRatio(text, header) >= 4.5
        )
    }
}
