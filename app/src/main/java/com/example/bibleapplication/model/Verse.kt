package com.example.bibleapplication.model

data class Verse(
    val id: Int,
    val bookName: String,
    val reference: String,
    val text: String,
    val translation: String
)
