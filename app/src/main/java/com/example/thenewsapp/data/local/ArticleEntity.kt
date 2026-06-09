package com.example.thenewsapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "articles")
data class ArticleEntity(
    @PrimaryKey
    val url: String,
    val description: String?,
    val publishedAt: String?,
    val sourceName: String?,
    val title: String?,
    val urlToImage: String?,
    val savedAt: Long
)
