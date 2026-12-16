package com.example.bibleapplication.ui.home

object DailyVersePicker {
    fun pick(epochDay: Long, size: Int): Int {
        if (size <= 0) return 0
        val normalized = epochDay.mod(size.toLong()).let {
            if (it < 0) it + size else it
        }.toInt()
        return normalized
    }

    fun fromMillis(epochMillis: Long, size: Int): Int =
        pick(epochMillis / MILLIS_PER_DAY, size)

    private const val MILLIS_PER_DAY = 86_400_000L
}
