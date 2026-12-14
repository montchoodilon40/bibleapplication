package com.example.bibleapplication.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "books")
data class BookEntity(
    @PrimaryKey val id: String,
    val name: String,
    val testament: String,
    val position: Int,
    val chapterCount: Int
)
