package com.example.thenewsapp.data.repository

import com.example.thenewsapp.data.local.ArticleDao
import com.example.thenewsapp.data.mapper.toDomain
import com.example.thenewsapp.data.mapper.toEntity
import com.example.thenewsapp.data.remote.NewsApi
import com.example.thenewsapp.domain.model.Article
import com.example.thenewsapp.domain.model.NewsResponse
import com.example.thenewsapp.domain.repository.NewsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class NewsRepositoryImpl(
    private val api: NewsApi,
    private val articleDao: ArticleDao
) : NewsRepository {

    override suspend fun getHeadlines(countryCode: String, pageNumber: Int): NewsResponse {
        val response = api.getHeadlines(countryCode, pageNumber)
        if (response.isSuccessful) {
            return response.body()?.toDomain() ?: NewsResponse(mutableListOf(), "", 0)
        }
        throw IllegalStateException(response.message())
    }

    override suspend fun searchNews(searchQuery: String, pageNumber: Int): NewsResponse {
        val response = api.searchForNews(searchQuery, pageNumber)
        if (response.isSuccessful) {
            return response.body()?.toDomain() ?: NewsResponse(mutableListOf(), "", 0)
        }
        throw IllegalStateException(response.message())
    }

    override suspend fun saveArticle(article: Article) {
        articleDao.upsert(article.toEntity())
    }

    override fun getFavoriteArticles(): Flow<List<Article>> {
        return articleDao.getAllArticles().map { articles ->
            articles.map { it.toDomain() }
        }
    }

    override suspend fun deleteArticle(article: Article) {
        articleDao.deleteArticle(article.toEntity())
    }
}
