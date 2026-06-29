package com.example.thenewsapp.domain.model

import java.io.Serializable

data class Article(
    val title: String? = null,
    val description: String? = null,
    val sourceName: String? = null,
    val publishedAt: String? = null,
    val articleUrl: String? = null,
    val imageUrl: String? = null
) : Serializable
