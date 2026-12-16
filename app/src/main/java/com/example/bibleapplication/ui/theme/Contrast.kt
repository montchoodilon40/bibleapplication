package com.example.bibleapplication.ui.theme

object Contrast {
    fun luminance(rgb: Int): Double {
        val red = ((rgb shr 16) and 0xff) / 255.0
        val green = ((rgb shr 8) and 0xff) / 255.0
        val blue = (rgb and 0xff) / 255.0
        fun channel(value: Double): Double =
            if (value <= 0.04045) value / 12.92
            else Math.pow((value + 0.055) / 1.055, 2.4)
        return 0.2126 * channel(red) +
            0.7152 * channel(green) +
            0.0722 * channel(blue)
    }

    fun contrastRatio(foregroundRgb: Int, backgroundRgb: Int): Double {
        val foreground = luminance(foregroundRgb)
        val background = luminance(backgroundRgb)
        return (maxOf(foreground, background) + 0.05) /
            (minOf(foreground, background) + 0.05)
    }
}
