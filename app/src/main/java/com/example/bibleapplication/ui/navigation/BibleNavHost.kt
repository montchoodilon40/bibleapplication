package com.example.bibleapplication.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.bibleapplication.model.Verse
import com.example.bibleapplication.ui.screens.BooksRoute
import com.example.bibleapplication.ui.screens.ChaptersRoute
import com.example.bibleapplication.ui.screens.ReadingRoute
import com.example.bibleapplication.ui.screens.SearchRoute
import com.example.bibleapplication.ui.screens.FavoritesRoute
import com.example.bibleapplication.ui.screens.HistoryRoute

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
                },
                onSearchClick = { navController.navigate(Destination.Search.route) },
                onFavoritesClick = { navController.navigate(Destination.Favorites.route) },
                onHistoryClick = { navController.navigate(Destination.History.route) }
            )
        }
        composable(Destination.Favorites.route) {
            FavoritesRoute(
                onBackClick = { navController.popBackStack() },
                onFavoriteClick = { item ->
                    navController.navigate(
                        Destination.Reading.createRoute(
                            item.bookPosition,
                            item.chapter,
                            item.verse
                        )
                    )
                }
            )
        }
        composable(Destination.History.route) {
            HistoryRoute(
                onBackClick = { navController.popBackStack() },
                onHistoryClick = { item ->
                    navController.navigate(
                        Destination.Reading.createRoute(item.bookPosition, item.chapter)
                    )
                }
            )
        }
        composable(Destination.Search.route) { backStackEntry ->
            SearchRoute(
                backStackEntry = backStackEntry,
                onBackClick = { navController.popBackStack() },
                onResultClick = { result ->
                    navController.navigate(
                        Destination.Reading.createRoute(
                            result.bookPosition,
                            result.chapter,
                            result.verse
                        )
                    )
                },
                onReferenceClick = { reference ->
                    val route = if (reference.verse == null) {
                        Destination.Reading.createRoute(
                            reference.bookPosition,
                            reference.chapter
                        )
                    } else {
                        Destination.Reading.createRoute(
                            reference.bookPosition,
                            reference.chapter,
                            reference.verse
                        )
                    }
                    navController.navigate(route)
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
