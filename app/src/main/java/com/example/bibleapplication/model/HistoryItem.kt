package com.example.bibleapplication.model

data class HistoryItem(
    val bookPosition: Int,
    val chapter: Int,
    val bookName: String,
    val openedAt: Long
)
