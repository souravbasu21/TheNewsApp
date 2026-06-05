package com.example.thenewsapp.domain.usecase

import com.example.thenewsapp.domain.model.NewsResponse
import com.example.thenewsapp.domain.repository.NewsRepository

class SearchNewsUseCase(
    private val repository: NewsRepository
) {
    suspend operator fun invoke(searchQuery: String, pageNumber: Int): NewsResponse {
        return repository.searchNews(searchQuery, pageNumber)
    }
}
