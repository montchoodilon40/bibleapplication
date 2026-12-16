package com.example.bibleapplication.data.formatting

object VerseRangeFormatter {
    fun format(verseNumbers: List<Int>): String {
        val numbers = verseNumbers.distinct().sorted()
        if (numbers.isEmpty()) return ""

        val ranges = mutableListOf<String>()
        var start = numbers.first()
        var end = start
        for (number in numbers.drop(1)) {
            if (number.toLong() == end.toLong() + 1L) {
                end = number
            } else {
                ranges += formatRange(start, end)
                start = number
                end = number
            }
        }
        ranges += formatRange(start, end)
        return ranges.joinToString(", ")
    }

    private fun formatRange(start: Int, end: Int): String =
        if (start == end) start.toString() else "$start-$end"
}
