package com.example.thenewsapp.data.remote.dto

import com.example.thenewsapp.domain.model.NewsResponse

data class NewsResponseDto(
    val articles: List<ArticleDto>?,
    val status: String?,
    val totalResults: Int?
) {
    fun toDomain(): NewsResponse {
        return NewsResponse(
            articles = articles.orEmpty().map { it.toDomain() }.toMutableList(),
            status = status.orEmpty(),
            totalResults = totalResults ?: 0
        )
    }
}
