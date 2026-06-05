package com.example.thenewsapp.domain.usecase

import com.example.thenewsapp.domain.model.Article
import com.example.thenewsapp.domain.repository.NewsRepository

class GetHeadlinesUseCase(
    private val repository: NewsRepository
) {
    suspend operator fun invoke(countryCode: String, pageNumber: Int): List<Article> {
        return repository.getHeadlines(countryCode, pageNumber)
    }
}
