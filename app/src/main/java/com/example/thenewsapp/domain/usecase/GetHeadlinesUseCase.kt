package com.example.thenewsapp.domain.usecase

import com.example.thenewsapp.domain.model.NewsResponse
import com.example.thenewsapp.domain.repository.NewsRepository

class GetHeadlinesUseCase(
    private val repository: NewsRepository
) {
    suspend operator fun invoke(countryCode: String, pageNumber: Int): NewsResponse {
        return repository.getHeadlines(countryCode, pageNumber)
    }
}
