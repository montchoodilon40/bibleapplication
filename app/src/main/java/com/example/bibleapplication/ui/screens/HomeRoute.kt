package com.example.bibleapplication.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bibleapplication.BibleApplication
import com.example.bibleapplication.model.Verse
import com.example.bibleapplication.ui.components.BibleDrawerContent
import com.example.bibleapplication.ui.navigation.DrawerDestination
import com.example.bibleapplication.ui.navigation.NavLatency
import com.example.bibleapplication.ui.viewmodel.HomeViewModel
import kotlinx.coroutines.launch

@Composable
fun HomeRoute(
    onMenuDestinationClick: (DrawerDestination) -> Unit,
    onSearchClick: () -> Unit,
    onDailyVerseClick: (Verse) -> Unit,
    onContinueClick: (Int, Int) -> Unit,
    onStartReadingClick: () -> Unit,
    onBooksClick: () -> Unit,
    onFavoritesClick: () -> Unit,
    onShareClick: (Verse) -> Unit,
    onCopyClick: (Verse) -> Unit,
    modifier: Modifier = Modifier
) {
    val application = LocalContext.current.applicationContext as BibleApplication
    val viewModel: HomeViewModel = viewModel(
        factory = application.appContainer.homeViewModelFactory
    )
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                NavLatency.log("Home first active composition after navigation")
                viewModel.refresh()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    BackHandler(enabled = drawerState.isOpen) {
        scope.launch { drawerState.close() }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                BibleDrawerContent(
                    active = DrawerDestination.Home,
                    onDestinationClick = { destination ->
                        scope.launch {
                            drawerState.close()
                            onMenuDestinationClick(destination)
                        }
                    }
                )
            }
        },
        modifier = modifier
    ) {
        HomeScreen(
            state = state,
            onMenuClick = { scope.launch { drawerState.open() } },
            onSearchClick = onSearchClick,
            onDailyVerseClick = onDailyVerseClick,
            onBookmarkClick = viewModel::toggleBookmark,
            onShareClick = onShareClick,
            onCopyClick = onCopyClick,
            onContinueClick = onContinueClick,
            onStartReadingClick = onStartReadingClick,
            onBooksClick = onBooksClick,
            onFavoritesClick = onFavoritesClick
        )
    }
}
