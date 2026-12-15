package com.example.bibleapplication.model

data class Verse(
    val id: Int,
    val bookName: String,
    val reference: String,
    val text: String,
    val translation: String,
    val bookPosition: Int = 0,
    val chapter: Int = reference.substringBefore(':').toIntOrNull() ?: 0,
    val verse: Int = reference.substringAfter(':').toIntOrNull() ?: 0
)
