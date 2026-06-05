package com.example.thenewsapp.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.ViewModelProvider
import com.example.thenewsapp.data.local.ArticleDatabase
import com.example.thenewsapp.data.remote.RetrofitInstance
import com.example.thenewsapp.data.repository.NewsRepositoryImpl
import com.example.thenewsapp.domain.usecase.AddArticleToFavoritesUseCase
import com.example.thenewsapp.domain.usecase.DeleteArticleFromFavoritesUseCase
import com.example.thenewsapp.domain.usecase.GetFavoriteArticlesUseCase
import com.example.thenewsapp.domain.usecase.GetHeadlinesUseCase
import com.example.thenewsapp.domain.usecase.NewsUseCases
import com.example.thenewsapp.domain.usecase.SearchNewsUseCase
import com.example.thenewsapp.presentation.navigation.NewsNavHost
import com.example.thenewsapp.presentation.theme.TheNewsAppTheme
import com.example.thenewsapp.presentation.viewmodel.NewsViewModel
import com.example.thenewsapp.presentation.viewmodel.NewsViewModelProviderFactory

class NewsActivity : ComponentActivity() {

    private lateinit var newsViewModel: NewsViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val articleDao = ArticleDatabase(this).getArticleDao()
        val newsRepository = NewsRepositoryImpl(RetrofitInstance.api, articleDao)
        val newsUseCases = NewsUseCases(
            getHeadlines = GetHeadlinesUseCase(newsRepository),
            searchNews = SearchNewsUseCase(newsRepository),
            addArticleToFavorites = AddArticleToFavoritesUseCase(newsRepository),
            getFavoriteArticles = GetFavoriteArticlesUseCase(newsRepository),
            deleteArticleFromFavorites = DeleteArticleFromFavoritesUseCase(newsRepository)
        )
        val viewModelProviderFactory = NewsViewModelProviderFactory(application, newsUseCases)
        newsViewModel = ViewModelProvider(this, viewModelProviderFactory)[NewsViewModel::class.java]

        setContent {
            TheNewsAppTheme {
                NewsNavHost(newsViewModel = newsViewModel)
            }
        }
    }
}
