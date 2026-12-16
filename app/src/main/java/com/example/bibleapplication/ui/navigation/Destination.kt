package com.example.bibleapplication.ui.navigation

import androidx.navigation.NavType
import androidx.navigation.navArgument

sealed class Destination(val route: String) {
    data object Home : Destination("home")
    data object Books : Destination("books")
    data object Search : Destination("search")
    data object Favorites : Destination("favorites")
    data object History : Destination("history")
    data object Settings : Destination("settings")
    data object About : Destination("about")

    data object Chapters : Destination("chapters/{bookId}") {
        fun createRoute(bookId: Int): String = "chapters/$bookId"

        val arguments = listOf(
            navArgument("bookId") { type = NavType.IntType }
        )
    }

    data object Reading : Destination("reading/{bookId}/{chapter}?verse={verse}") {
        fun createRoute(bookId: Int, chapter: Int): String = "reading/$bookId/$chapter"

        fun createRoute(bookId: Int, chapter: Int, verse: Int): String =
            "reading/$bookId/$chapter?verse=$verse"

        val arguments = listOf(
            navArgument("bookId") { type = NavType.IntType },
            navArgument("chapter") { type = NavType.IntType },
            navArgument("verse") {
                type = NavType.IntType
                defaultValue = -1
            }
        )
    }
}
