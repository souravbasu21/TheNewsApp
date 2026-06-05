package com.example.thenewsapp.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.thenewsapp.domain.usecase.NewsUseCases

class NewsViewModelProviderFactory(
    private val app: Application,
    private val newsUseCases: NewsUseCases
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (!modelClass.isAssignableFrom(NewsViewModel::class.java)) {
            throw IllegalArgumentException("Unknown ViewModel class")
        }
        return NewsViewModel(app, newsUseCases) as T
    }
}
