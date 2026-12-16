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
import com.example.bibleapplication.ui.screens.SettingsRoute
import com.example.bibleapplication.ui.screens.AboutRoute
import com.example.bibleapplication.ui.navigation.DrawerDestination
import com.example.bibleapplication.ui.screens.HomeRoute

@Composable
fun BibleNavHost(
    onShareClick: (Verse) -> Unit,
    onCopyClick: (Verse) -> Unit,
    textScale: Float = 1.0f
) {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = Destination.Home.route
    ) {
        composable(Destination.Home.route) {
            HomeRoute(
                onMenuDestinationClick = { destination ->
                    val route = when (destination) {
                        DrawerDestination.Home -> Destination.Home.route
                        DrawerDestination.Books -> Destination.Books.route
                        DrawerDestination.Search -> Destination.Search.route
                        DrawerDestination.Favorites -> Destination.Favorites.route
                        DrawerDestination.History -> Destination.History.route
                        DrawerDestination.Settings -> Destination.Settings.route
                        DrawerDestination.About -> Destination.About.route
                    }
                    navController.navigate(route) {
                        launchSingleTop = true
                        popUpTo(Destination.Home.route) { saveState = true }
                        restoreState = true
                    }
                },
                onSearchClick = {
                    navController.navigate(Destination.Search.route) {
                        launchSingleTop = true
                    }
                },
                onDailyVerseClick = { verse ->
                    navController.navigate(
                        Destination.Reading.createRoute(
                            verse.bookPosition,
                            verse.chapter,
                            verse.verse
                        )
                    )
                },
                onContinueClick = { bookPosition, chapter ->
                    navController.navigate(
                        Destination.Reading.createRoute(bookPosition, chapter)
                    )
                },
                onStartReadingClick = {
                    navController.navigate(Destination.Reading.createRoute(1, 1))
                },
                onBooksClick = {
                    navController.navigate(Destination.Books.route)
                },
                onFavoritesClick = {
                    navController.navigate(Destination.Favorites.route)
                },
                onShareClick = onShareClick,
                onCopyClick = onCopyClick
            )
        }
        composable(Destination.Books.route) {
            BooksRoute(
                onBookClick = { bookId ->
                    navController.navigate(Destination.Chapters.createRoute(bookId))
                },
                onSearchClick = { navController.navigate(Destination.Search.route) },
                onFavoritesClick = { navController.navigate(Destination.Favorites.route) },
                onHistoryClick = { navController.navigate(Destination.History.route) },
                onMenuDestinationClick = { destination ->
                    val route = when (destination) {
                        DrawerDestination.Home -> Destination.Home.route
                        DrawerDestination.Books -> Destination.Books.route
                        DrawerDestination.Search -> Destination.Search.route
                        DrawerDestination.Favorites -> Destination.Favorites.route
                        DrawerDestination.History -> Destination.History.route
                        DrawerDestination.Settings -> Destination.Settings.route
                        DrawerDestination.About -> Destination.About.route
                    }
                    navController.navigate(route)
                }
            )
        }
        composable(Destination.Settings.route) {
            SettingsRoute(onBackClick = { navController.popBackStack() })
        }
        composable(Destination.About.route) {
            AboutRoute(onBackClick = { navController.popBackStack() })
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
                },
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
                onCopyClick = onCopyClick,
                textScale = textScale
            )
        }
    }
}

private const val BOOK_ID_ARGUMENT = "bookId"
