package com.example.bibleapplication.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "verses",
    indices = [Index(value = ["bookId", "chapter", "verse"])]
)
data class VerseEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val bookId: String,
    val chapter: Int,
    val verse: Int,
    val text: String
)
