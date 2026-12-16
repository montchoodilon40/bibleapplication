package com.example.bibleapplication.ui.time

enum class RelativeTimeLabel {
    JustNow,
    Minutes,
    Hours,
    Days
}

data class RelativeTime(
    val label: RelativeTimeLabel,
    val amount: Long = 0
)

object RelativeTimeFormatter {
    fun format(elapsedMillis: Long): RelativeTime {
        if (elapsedMillis < 60_000L) return RelativeTime(RelativeTimeLabel.JustNow)
        val elapsedMinutes = elapsedMillis / 60_000L
        if (elapsedMinutes < 60L) {
            return RelativeTime(RelativeTimeLabel.Minutes, elapsedMinutes)
        }
        val elapsedHours = elapsedMillis / 3_600_000L
        if (elapsedHours < 24L) {
            return RelativeTime(RelativeTimeLabel.Hours, elapsedHours)
        }
        val elapsedDays = elapsedMillis / 86_400_000L
        return RelativeTime(RelativeTimeLabel.Days, elapsedDays)
    }

    fun format(openedAtMillis: Long, nowMillis: Long): RelativeTime =
        format((nowMillis - openedAtMillis).coerceAtLeast(0L))
}
