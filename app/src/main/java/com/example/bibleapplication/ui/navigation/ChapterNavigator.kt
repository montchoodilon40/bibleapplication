package com.example.bibleapplication.ui.navigation

data class ChapterNavigation(
    val previous: ChapterRef?,
    val next: ChapterRef?
)

object ChapterNavigator {
    fun neighbors(
        current: ChapterRef,
        chapterCountsByPosition: Map<Int, Int>
    ): ChapterNavigation {
        val currentChapterCount = chapterCountsByPosition[current.bookPosition]
            ?.takeIf { it > 0 && current.chapter in 1..it }
            ?: return ChapterNavigation(previous = null, next = null)

        val previous = when {
            current.chapter > 1 ->
                ChapterRef(current.bookPosition, current.chapter - 1)
            current.bookPosition > 1 -> chapterCountsByPosition[current.bookPosition - 1]
                ?.takeIf { it > 0 }
                ?.let { ChapterRef(current.bookPosition - 1, it) }
            else -> null
        }

        val next = when {
            current.chapter < currentChapterCount ->
                ChapterRef(current.bookPosition, current.chapter + 1)
            else -> chapterCountsByPosition[current.bookPosition + 1]
                ?.takeIf { it > 0 }
                ?.let { ChapterRef(current.bookPosition + 1, 1) }
        }

        return ChapterNavigation(previous = previous, next = next)
    }
}
