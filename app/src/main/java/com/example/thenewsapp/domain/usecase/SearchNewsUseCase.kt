package com.example.thenewsapp.domain.usecase

import com.example.thenewsapp.domain.model.Article
import com.example.thenewsapp.domain.repository.NewsRepository

class SearchNewsUseCase(
    private val repository: NewsRepository
) {
    suspend operator fun invoke(searchQuery: String, pageNumber: Int): List<Article> {
        return repository.searchNews(searchQuery, pageNumber)
    }
}
