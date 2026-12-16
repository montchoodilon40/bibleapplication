package com.example.bibleapplication.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import org.junit.Assert.assertTrue
import org.junit.Test

class ContrastTest {
    @Test
    fun completeTerracottaPaletteMeetsContrastRequirements() {
        val lightPairs = mapOf(
            "onPrimary" to (0xFFFFFF to 0x9A4A2B),
            "onPrimaryContainer" to (0x3B1707 to 0xFFDBCB),
            "onSecondary" to (0xFFFFFF to 0x3F6A8C),
            "onSecondaryContainer" to (0x0C2A42 to 0xD7E6F4),
            "onSurface" to (0x231A15 to 0xFFF9F5),
            "onSurfaceVariant" to (0x52443C to 0xF3DFD5),
            "primaryOnBackground" to (0x9A4A2B to 0xFFF9F5),
            "secondaryOnBackground" to (0x3F6A8C to 0xFFF9F5)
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
            "onSecondary" to (0x0A2F4D to 0xA9C8E8),
            "onSecondaryContainer" to (0xD7E6F4 to 0x284B69),
            "onSurface" to (0xEDE0DA to 0x1B1715),
            "onSurfaceVariant" to (0xD8C2B8 to 0x52443C),
            "primaryOnBackground" to (0xFFB59B to 0x1B1715),
            "secondaryOnBackground" to (0xA9C8E8 to 0x1B1715)
        )
        darkPairs.forEach { (name, pair) ->
            assertTrue(
                "$name dark contrast",
                Contrast.contrastRatio(pair.first, pair.second) >= 4.5
            )
        }

        assertTrue(
            "light secondary container/background contrast",
            Contrast.contrastRatio(0xD7E6F4, 0xFFF9F5) >= 1.15
        )
        assertTrue(
            "dark secondary container/background contrast",
            Contrast.contrastRatio(0x284B69, 0x1B1715) >= 1.15
        )
    }

    @Test
    fun neitherColorSchemeContainsPurpleHues() {
        val schemes = mapOf(
            "light" to LightColorScheme,
            "dark" to DarkColorScheme
        )
        val violetRoles = schemes.flatMap { (schemeName, scheme) ->
            schemeColors(scheme).mapNotNull { (role, color) ->
                val (hue, saturation) = hueAndSaturation(color)
                if (saturation > 0.15f && hue in 250f..330f) {
                    "$schemeName $role has purple hue $hue"
                } else null
            }
        }
        assertTrue(violetRoles.joinToString(), violetRoles.isEmpty())
    }

    private fun schemeColors(
        scheme: androidx.compose.material3.ColorScheme
    ): List<Pair<String, Color>> = listOf(
        "primary" to scheme.primary,
        "onPrimary" to scheme.onPrimary,
        "primaryContainer" to scheme.primaryContainer,
        "onPrimaryContainer" to scheme.onPrimaryContainer,
        "secondary" to scheme.secondary,
        "onSecondary" to scheme.onSecondary,
        "secondaryContainer" to scheme.secondaryContainer,
        "onSecondaryContainer" to scheme.onSecondaryContainer,
        "tertiary" to scheme.tertiary,
        "onTertiary" to scheme.onTertiary,
        "tertiaryContainer" to scheme.tertiaryContainer,
        "onTertiaryContainer" to scheme.onTertiaryContainer,
        "background" to scheme.background,
        "onBackground" to scheme.onBackground,
        "surface" to scheme.surface,
        "onSurface" to scheme.onSurface,
        "surfaceVariant" to scheme.surfaceVariant,
        "onSurfaceVariant" to scheme.onSurfaceVariant,
        "surfaceTint" to scheme.surfaceTint,
        "inverseSurface" to scheme.inverseSurface,
        "inverseOnSurface" to scheme.inverseOnSurface,
        "inversePrimary" to scheme.inversePrimary,
        "error" to scheme.error,
        "onError" to scheme.onError,
        "errorContainer" to scheme.errorContainer,
        "onErrorContainer" to scheme.onErrorContainer,
        "outline" to scheme.outline,
        "outlineVariant" to scheme.outlineVariant,
        "scrim" to scheme.scrim,
        "surfaceBright" to scheme.surfaceBright,
        "surfaceDim" to scheme.surfaceDim,
        "surfaceContainer" to scheme.surfaceContainer,
        "surfaceContainerHigh" to scheme.surfaceContainerHigh,
        "surfaceContainerHighest" to scheme.surfaceContainerHighest,
        "surfaceContainerLow" to scheme.surfaceContainerLow,
        "surfaceContainerLowest" to scheme.surfaceContainerLowest
    )

    private fun hueAndSaturation(color: Color): Pair<Float, Float> {
        val argb = color.toArgb()
        val red = ((argb shr 16) and 0xFF) / 255f
        val green = ((argb shr 8) and 0xFF) / 255f
        val blue = (argb and 0xFF) / 255f
        val maximum = maxOf(red, green, blue)
        val minimum = minOf(red, green, blue)
        val delta = maximum - minimum
        val hue = when {
            delta == 0f -> 0f
            maximum == red -> (60f * ((green - blue) / delta) + 360f) % 360f
            maximum == green -> 60f * ((blue - red) / delta + 2f)
            else -> 60f * ((red - green) / delta + 4f)
        }
        val saturation = if (maximum == 0f) 0f else delta / maximum
        return hue to saturation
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
