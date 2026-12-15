package com.example.bibleapplication.data.user

import androidx.room.Entity

@Entity(
    tableName = "bookmarks",
    primaryKeys = ["bookPosition", "chapter", "verse"]
)
data class BookmarkEntity(
    val bookPosition: Int,
    val chapter: Int,
    val verse: Int,
    val createdAt: Long
)
