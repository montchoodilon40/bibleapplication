package com.example.bibleapplication

import android.app.Application
import com.example.bibleapplication.di.AppContainer

class BibleApplication : Application() {
    val appContainer: AppContainer by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        AppContainer(this)
    }
}
