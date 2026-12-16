package com.example.bibleapplication.di

import android.content.Context
import com.example.bibleapplication.R
import com.example.bibleapplication.data.local.BibleDatabase
import com.example.bibleapplication.data.user.UserDatabase
import com.example.bibleapplication.data.repository.BibleRepository
import com.example.bibleapplication.data.repository.BibleRepositoryImpl
import com.example.bibleapplication.data.repository.UserDataRepository
import com.example.bibleapplication.data.repository.UserDataRepositoryImpl
import com.example.bibleapplication.ui.viewmodel.BooksViewModelFactory
import com.example.bibleapplication.ui.viewmodel.ChaptersViewModelFactory
import com.example.bibleapplication.ui.viewmodel.ReadingViewModelFactory
import com.example.bibleapplication.ui.viewmodel.SearchViewModelFactory
import com.example.bibleapplication.ui.viewmodel.FavoritesViewModelFactory
import com.example.bibleapplication.ui.viewmodel.HistoryViewModelFactory
import com.example.bibleapplication.ui.viewmodel.SettingsViewModelFactory
import com.example.bibleapplication.ui.viewmodel.HomeViewModelFactory
import com.example.bibleapplication.data.settings.SettingsRepository
import com.example.bibleapplication.data.settings.SettingsRepositoryImpl

class AppContainer(context: Context) {
    val settingsRepository: SettingsRepository =
        SettingsRepositoryImpl(context.applicationContext)
    val settingsViewModelFactory: SettingsViewModelFactory by lazy {
        SettingsViewModelFactory(settingsRepository)
    }
    val homeViewModelFactory: HomeViewModelFactory by lazy {
        HomeViewModelFactory(bibleRepository, userDataRepository)
    }
    val database: BibleDatabase = BibleDatabase.create(context.applicationContext)
    val userDatabase: UserDatabase = UserDatabase.create(context.applicationContext)
    val bibleRepository: BibleRepository = BibleRepositoryImpl(
        bibleDao = database.bibleDao(),
        translationName = context.applicationContext.getString(R.string.translation_lsg_1910)
    )
    val userDataRepository: UserDataRepository = UserDataRepositoryImpl(
        bookmarkDao = userDatabase.bookmarkDao(),
        historyDao = userDatabase.historyDao()
    )
    val readingViewModelFactory: ReadingViewModelFactory by lazy {
        ReadingViewModelFactory(bibleRepository, userDataRepository)
    }
    val booksViewModelFactory: BooksViewModelFactory by lazy {
        BooksViewModelFactory(bibleRepository)
    }
    val chaptersViewModelFactory: ChaptersViewModelFactory by lazy {
        ChaptersViewModelFactory(bibleRepository)
    }
    val searchViewModelFactory: SearchViewModelFactory by lazy {
        SearchViewModelFactory(bibleRepository)
    }
    val favoritesViewModelFactory: FavoritesViewModelFactory by lazy {
        FavoritesViewModelFactory(bibleRepository, userDataRepository)
    }
    val historyViewModelFactory: HistoryViewModelFactory by lazy {
        HistoryViewModelFactory(bibleRepository, userDataRepository)
    }
}
