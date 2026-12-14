package com.example.bibleapplication.data.local

import androidx.room.ColumnInfo

data class BookChapterCount(
    @ColumnInfo(name = "position") val bookPosition: Int,
    @ColumnInfo(name = "chapterCount") val chapterCount: Int
)
