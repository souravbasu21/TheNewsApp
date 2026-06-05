package com.example.thenewsapp.data.remote.dto

data class ArticleDto(
    val description: String?,
    val publishedAt: String?,
    val source: SourceDto?,
    val title: String?,
    val url: String?,
    val urlToImage: String?
)
