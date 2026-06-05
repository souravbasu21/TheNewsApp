package com.example.thenewsapp.data.remote.dto

import com.example.thenewsapp.domain.model.Article

data class ArticleDto(
    val author: String?,
    val content: String?,
    val description: String?,
    val publishedAt: String?,
    val source: SourceDto?,
    val title: String?,
    val url: String?,
    val urlToImage: String?
) {
    fun toDomain(): Article {
        return Article(
            author = author,
            content = content,
            description = description,
            publishedAt = publishedAt,
            source = source?.toDomain(),
            title = title,
            url = url,
            urlToImage = urlToImage
        )
    }
}
