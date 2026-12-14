package com.example.bibleapplication.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.bibleapplication.model.Verse
import com.example.bibleapplication.ui.screens.BooksRoute
import com.example.bibleapplication.ui.screens.ChaptersRoute
import com.example.bibleapplication.ui.screens.ReadingRoute

@Composable
fun BibleNavHost(
    onShareClick: (Verse) -> Unit,
    onCopyClick: (Verse) -> Unit
) {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = Destination.Books.route
    ) {
        composable(Destination.Books.route) {
            BooksRoute(
                onBookClick = { bookId ->
                    navController.navigate(Destination.Chapters.createRoute(bookId))
                }
            )
        }
        composable(
            route = Destination.Chapters.route,
            arguments = Destination.Chapters.arguments
        ) { backStackEntry ->
            ChaptersRoute(
                backStackEntry = backStackEntry,
                onBackClick = { navController.popBackStack() },
                onChapterClick = { chapter ->
                    val bookId = checkNotNull(
                        backStackEntry.arguments?.getInt(BOOK_ID_ARGUMENT)
                    )
                    navController.navigate(
                        Destination.Reading.createRoute(bookId, chapter)
                    )
                }
            )
        }
        composable(
            route = Destination.Reading.route,
            arguments = Destination.Reading.arguments
        ) { backStackEntry ->
            ReadingRoute(
                backStackEntry = backStackEntry,
                onBackClick = { navController.popBackStack() },
                onShareClick = onShareClick,
                onCopyClick = onCopyClick
            )
        }
    }
}

private const val BOOK_ID_ARGUMENT = "bookId"
