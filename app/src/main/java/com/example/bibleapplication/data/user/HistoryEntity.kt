package com.example.bibleapplication.data.user

import androidx.room.Entity

@Entity(
    tableName = "history",
    primaryKeys = ["bookPosition", "chapter"]
)
data class HistoryEntity(
    val bookPosition: Int,
    val chapter: Int,
    val openedAt: Long
)
