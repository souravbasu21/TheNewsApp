package com.example.thenewsapp.data.di

import android.content.Context
import com.example.thenewsapp.data.local.ArticleDatabase
import com.example.thenewsapp.data.remote.RetrofitInstance
import com.example.thenewsapp.data.repository.NewsRepositoryImpl
import com.example.thenewsapp.domain.repository.NewsRepository

object NewsRepositoryFactory {
    fun create(context: Context): NewsRepository {
        val articleDao = ArticleDatabase(context).getArticleDao()
        return NewsRepositoryImpl(RetrofitInstance.api, articleDao)
    }
}
