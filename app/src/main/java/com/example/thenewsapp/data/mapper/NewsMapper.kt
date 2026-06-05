package com.example.thenewsapp.data.mapper

import com.example.thenewsapp.data.local.ArticleEntity
import com.example.thenewsapp.data.local.SourceEntity
import com.example.thenewsapp.data.remote.dto.ArticleDto
import com.example.thenewsapp.data.remote.dto.NewsResponseDto
import com.example.thenewsapp.data.remote.dto.SourceDto
import com.example.thenewsapp.domain.model.Article
import com.example.thenewsapp.domain.model.NewsResponse
import com.example.thenewsapp.domain.model.Source

fun NewsResponseDto.toDomain(): NewsResponse {
    return NewsResponse(
        articles = articles.orEmpty().map { it.toDomain() }.toMutableList(),
        status = status.orEmpty(),
        totalResults = totalResults ?: 0
    )
}

fun ArticleDto.toDomain(): Article {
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

fun SourceDto.toDomain(): Source {
    return Source(id = id, name = name)
}

fun ArticleEntity.toDomain(): Article {
    return Article(
        id = id,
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

fun Article.toEntity(): ArticleEntity {
    return ArticleEntity(
        id = id,
        author = author,
        content = content,
        description = description,
        publishedAt = publishedAt,
        source = source?.toEntity(),
        title = title,
        url = url,
        urlToImage = urlToImage
    )
}

private fun SourceEntity.toDomain(): Source {
    return Source(id = id, name = name)
}

private fun Source.toEntity(): SourceEntity {
    return SourceEntity(id = id, name = name)
}
