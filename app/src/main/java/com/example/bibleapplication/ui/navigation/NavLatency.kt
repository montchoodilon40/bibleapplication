package com.example.bibleapplication.ui.navigation

import android.util.Log
import com.example.bibleapplication.BuildConfig

internal object NavLatency {
    private const val TAG = "NavLatency"

    fun log(message: String) {
        if (BuildConfig.DEBUG) {
            Log.d(TAG, "$message atNanos=${System.nanoTime()}")
        }
    }
}
