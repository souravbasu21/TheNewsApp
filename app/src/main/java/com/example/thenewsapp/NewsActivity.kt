package com.example.thenewsapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.ViewModelProvider
import com.example.thenewsapp.data.di.NewsRepositoryFactory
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

        val newsRepository = NewsRepositoryFactory.create(this)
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
