package com.example.bibleapplication.model

import android.content.Context
import androidx.annotation.StringRes
import com.example.bibleapplication.R

fun Context.verseFromResources(
    id: Int,
    @StringRes bookNameResId: Int,
    @StringRes referenceResId: Int,
    @StringRes textResId: Int,
    @StringRes translationResId: Int
): Verse = Verse(
    id = id,
    bookName = getString(bookNameResId),
    reference = getString(referenceResId),
    text = getString(textResId),
    translation = getString(translationResId)
)

fun Context.sampleVerses(): List<Verse> = listOf(
    verseFromResources(
        id = 1,
        bookNameResId = R.string.verse_jer_7_7_book,
        referenceResId = R.string.verse_jer_7_7_reference,
        textResId = R.string.verse_jer_7_7_text,
        translationResId = R.string.verse_jer_7_7_translation
    ),
    verseFromResources(
        id = 2,
        bookNameResId = R.string.verse_jhn_3_16_book,
        referenceResId = R.string.verse_jhn_3_16_reference,
        textResId = R.string.verse_jhn_3_16_text,
        translationResId = R.string.verse_jhn_3_16_translation
    ),
    verseFromResources(
        id = 3,
        bookNameResId = R.string.verse_psa_23_1_book,
        referenceResId = R.string.verse_psa_23_1_reference,
        textResId = R.string.verse_psa_23_1_text,
        translationResId = R.string.verse_psa_23_1_translation
    ),
    verseFromResources(
        id = 4,
        bookNameResId = R.string.verse_php_4_13_book,
        referenceResId = R.string.verse_php_4_13_reference,
        textResId = R.string.verse_php_4_13_text,
        translationResId = R.string.verse_php_4_13_translation
    ),
    verseFromResources(
        id = 5,
        bookNameResId = R.string.verse_pro_3_5_book,
        referenceResId = R.string.verse_pro_3_5_reference,
        textResId = R.string.verse_pro_3_5_text,
        translationResId = R.string.verse_pro_3_5_translation
    )
)
