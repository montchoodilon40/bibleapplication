package com.example.bibleapplication.model

import androidx.annotation.StringRes

data class Verse(
    val id: Int,
    @StringRes val bookResId: Int,
    @StringRes val referenceResId: Int,
    @StringRes val textResId: Int,
    @StringRes val translationResId: Int
)
