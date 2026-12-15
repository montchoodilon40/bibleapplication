package com.example.bibleapplication.model

data class FavoriteItem(
    val bookPosition: Int,
    val chapter: Int,
    val verse: Int,
    val reference: String,
    val text: String
)
