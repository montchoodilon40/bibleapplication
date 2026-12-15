package com.example.bibleapplication.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.bibleapplication.data.repository.BibleRepository
import com.example.bibleapplication.data.repository.UserDataRepository

class HistoryViewModelFactory(
    private val bibleRepository: BibleRepository,
    private val userDataRepository: UserDataRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (!modelClass.isAssignableFrom(HistoryViewModel::class.java)) {
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
        @Suppress("UNCHECKED_CAST")
        return HistoryViewModel(bibleRepository, userDataRepository) as T
    }
}
