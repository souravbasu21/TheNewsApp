package com.example.thenewsapp.data.mapper

import com.example.thenewsapp.data.local.ArticleEntity
import com.example.thenewsapp.data.remote.dto.ArticleDto
import com.example.thenewsapp.data.remote.dto.NewsResponseDto
import com.example.thenewsapp.domain.model.Article

fun NewsResponseDto.toDomain(): List<Article> {
    return articles.orEmpty().map { it.toDomain() }
}

fun ArticleDto.toDomain(): Article {
    return Article(
        title = title,
        description = description,
        sourceName = source?.name,
        publishedAt = publishedAt,
        articleUrl = url,
        imageUrl = urlToImage
    )
}

fun ArticleEntity.toDomain(): Article {
    return Article(
        title = title,
        description = description,
        sourceName = sourceName,
        publishedAt = publishedAt,
        articleUrl = url,
        imageUrl = urlToImage
    )
}

fun Article.toEntity(): ArticleEntity {
    return ArticleEntity(
        url = requireNotNull(articleUrl),
        description = description,
        publishedAt = publishedAt,
        sourceName = sourceName,
        title = title,
        urlToImage = imageUrl,
        savedAt = System.currentTimeMillis()
    )
}
