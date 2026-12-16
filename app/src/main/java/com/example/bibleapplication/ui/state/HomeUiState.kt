package com.example.bibleapplication.ui.state

import androidx.annotation.StringRes
import com.example.bibleapplication.model.Verse

sealed interface DailyVerseSection {
    data object Loading : DailyVerseSection
    data class Success(val verse: Verse, val isBookmarked: Boolean) : DailyVerseSection
    data class Error(@param:StringRes val messageResId: Int) : DailyVerseSection
}

sealed interface LastReadSection {
    data object Loading : LastReadSection
    data class Success(
        val bookPosition: Int,
        val bookName: String,
        val chapter: Int,
        val openedAt: Long
    ) : LastReadSection
    data object None : LastReadSection
}

data class HomeUiState(
    val dailyVerse: DailyVerseSection = DailyVerseSection.Loading,
    val lastRead: LastReadSection = LastReadSection.Loading
)
