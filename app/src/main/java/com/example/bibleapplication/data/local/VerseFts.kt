package com.example.bibleapplication.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Fts4

@Fts4(contentEntity = VerseEntity::class)
@Entity(tableName = "verse_fts")
data class VerseFts(
    @ColumnInfo(name = "text") val text: String
)
