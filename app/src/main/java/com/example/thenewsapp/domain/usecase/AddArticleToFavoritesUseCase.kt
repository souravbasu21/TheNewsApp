package com.example.thenewsapp.domain.usecase

import com.example.thenewsapp.domain.model.Article
import com.example.thenewsapp.domain.repository.NewsRepository

class AddArticleToFavoritesUseCase(
    private val repository: NewsRepository
) {
    suspend operator fun invoke(article: Article) {
        repository.saveArticle(article)
    }
}
