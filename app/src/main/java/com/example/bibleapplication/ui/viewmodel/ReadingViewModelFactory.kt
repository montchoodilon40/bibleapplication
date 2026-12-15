package com.example.bibleapplication.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import com.example.bibleapplication.data.repository.BibleRepository
import com.example.bibleapplication.data.repository.UserDataRepository

class ReadingViewModelFactory(
    private val repository: BibleRepository,
    private val userDataRepository: UserDataRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(
        modelClass: Class<T>,
        extras: CreationExtras
    ): T {
        if (!modelClass.isAssignableFrom(ReadingViewModel::class.java)) {
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
        @Suppress("UNCHECKED_CAST")
        return ReadingViewModel(
            savedStateHandle = extras.createSavedStateHandle(),
            repository = repository,
            userDataRepository = userDataRepository
        ) as T
    }
}
