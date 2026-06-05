package com.example.thenewsapp.presentation.screen

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.thenewsapp.domain.model.Article
import com.example.thenewsapp.presentation.viewmodel.NewsViewModel

@Composable
fun HeadlinesScreen(
    paddingValues: PaddingValues,
    newsViewModel: NewsViewModel,
    onArticleClick: (Article) -> Unit
) {
    val headlines = newsViewModel.headlines.collectAsStateWithLifecycle()

    NewsListContent(
        resource = headlines.value,
        hasMoreArticles = newsViewModel.hasMoreHeadlines,
        paddingValues = paddingValues,
        onArticleClick = onArticleClick,
        onLoadMore = { newsViewModel.getHeadlines("us") },
        onRetry = { newsViewModel.getHeadlines("us") }
    )
}
