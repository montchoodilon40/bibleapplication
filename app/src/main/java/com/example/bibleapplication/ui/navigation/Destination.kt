package com.example.bibleapplication.ui.navigation

import androidx.navigation.NavType
import androidx.navigation.navArgument

sealed class Destination(val route: String) {
    data object Books : Destination("books")

    data object Chapters : Destination("chapters/{bookId}") {
        fun createRoute(bookId: Int): String = "chapters/$bookId"

        val arguments = listOf(
            navArgument("bookId") { type = NavType.IntType }
        )
    }

    data object Reading : Destination("reading/{bookId}/{chapter}") {
        fun createRoute(bookId: Int, chapter: Int): String = "reading/$bookId/$chapter"

        val arguments = listOf(
            navArgument("bookId") { type = NavType.IntType },
            navArgument("chapter") { type = NavType.IntType }
        )
    }
}
