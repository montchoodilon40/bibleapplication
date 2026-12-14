package com.example.bibleapplication.model

data class SearchResult(
    val id: Int,
    val bookId: String,
    val bookName: String,
    val bookPosition: Int,
    val chapter: Int,
    val verse: Int,
    val text: String
) {
    val reference: String
        get() = "$bookName $chapter:$verse"
}
