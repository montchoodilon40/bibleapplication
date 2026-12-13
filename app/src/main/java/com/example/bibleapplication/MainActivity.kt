package com.example.bibleapplication

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.example.bibleapplication.model.Verse
import com.example.bibleapplication.model.sampleVerses
import com.example.bibleapplication.ui.screens.BibleReadingScreen
import com.example.bibleapplication.ui.theme.BibleapplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BibleapplicationTheme {
                var bookmarkedIds by rememberSaveable { mutableStateOf(setOf<Int>()) }

                BibleReadingScreen(
                    verses = sampleVerses,
                    bookmarkedIds = bookmarkedIds,
                    onBookmarkClick = { verse ->
                        bookmarkedIds = bookmarkedIds.toggle(verse.id)
                    },
                    onShareClick = ::shareVerse,
                    onCopyClick = ::copyVerse
                )
            }
        }
    }

    private fun shareVerse(verse: Verse) {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, verseContent(verse))
        }
        startActivity(Intent.createChooser(sendIntent, getString(R.string.share_title)))
    }

    private fun copyVerse(verse: Verse) {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(
            ClipData.newPlainText(getString(verse.referenceResId), verseContent(verse))
        )
        Toast.makeText(this, R.string.copy_confirmation, Toast.LENGTH_SHORT).show()
    }

    private fun verseContent(verse: Verse): String =
        "${getString(verse.bookResId)} ${getString(verse.referenceResId)} : ${getString(verse.textResId)}"
}

private fun Set<Int>.toggle(id: Int): Set<Int> =
    if (id in this) this - id else this + id
