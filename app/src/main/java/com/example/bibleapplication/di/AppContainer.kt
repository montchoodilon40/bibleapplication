package com.example.bibleapplication.di

import android.content.Context
import com.example.bibleapplication.R
import com.example.bibleapplication.data.local.BibleDatabase
import com.example.bibleapplication.data.repository.BibleRepository
import com.example.bibleapplication.data.repository.BibleRepositoryImpl
import com.example.bibleapplication.ui.viewmodel.ReadingViewModelFactory

class AppContainer(context: Context) {
    val database: BibleDatabase = BibleDatabase.create(context.applicationContext)
    val bibleRepository: BibleRepository = BibleRepositoryImpl(
        bibleDao = database.bibleDao(),
        translationName = context.applicationContext.getString(R.string.translation_lsg_1910)
    )
    val readingViewModelFactory: ReadingViewModelFactory by lazy {
        ReadingViewModelFactory(bibleRepository)
    }
}
