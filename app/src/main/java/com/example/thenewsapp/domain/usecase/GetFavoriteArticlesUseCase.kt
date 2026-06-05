package com.example.thenewsapp.domain.usecase

import com.example.thenewsapp.domain.model.Article
import com.example.thenewsapp.domain.repository.NewsRepository
import kotlinx.coroutines.flow.Flow

class GetFavoriteArticlesUseCase(
    private val repository: NewsRepository
) {
    operator fun invoke(): Flow<List<Article>> {
        return repository.getFavoriteArticles()
    }
}
