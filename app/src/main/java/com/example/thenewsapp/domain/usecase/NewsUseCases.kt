package com.example.thenewsapp.domain.usecase

data class NewsUseCases(
    val getHeadlines: GetHeadlinesUseCase,
    val searchNews: SearchNewsUseCase,
    val addArticleToFavorites: AddArticleToFavoritesUseCase,
    val getFavoriteArticles: GetFavoriteArticlesUseCase,
    val deleteArticleFromFavorites: DeleteArticleFromFavoritesUseCase
)
