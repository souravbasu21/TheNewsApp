package com.example.thenewsapp.domain.repository

import com.example.thenewsapp.domain.model.Article
import com.example.thenewsapp.domain.model.NewsResponse
import kotlinx.coroutines.flow.Flow

interface NewsRepository {
    suspend fun getHeadlines(countryCode: String, pageNumber: Int): NewsResponse

    suspend fun searchNews(searchQuery: String, pageNumber: Int): NewsResponse

    suspend fun saveArticle(article: Article)

    fun getFavoriteArticles(): Flow<List<Article>>

    suspend fun deleteArticle(article: Article)
}
