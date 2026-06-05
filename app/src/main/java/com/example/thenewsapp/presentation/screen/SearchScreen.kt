package com.example.thenewsapp.presentation.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.thenewsapp.domain.model.Article
import com.example.thenewsapp.presentation.common.Constants
import com.example.thenewsapp.presentation.viewmodel.NewsViewModel
import kotlinx.coroutines.delay

@Composable
fun SearchScreen(
    paddingValues: PaddingValues,
    newsViewModel: NewsViewModel,
    onArticleClick: (Article) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val searchNews = newsViewModel.searchNews.collectAsStateWithLifecycle()

    LaunchedEffect(query) {
        if (query.isNotBlank()) {
            delay(Constants.SEARCH_NEWS_TIME_DELAY)
            newsViewModel.searchNews(query)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            leadingIcon = {
                Icon(imageVector = Icons.Filled.Search, contentDescription = "Search")
            },
            singleLine = true,
            placeholder = { Text(text = "Search news") }
        )

        NewsListContent(
            resource = searchNews.value,
            hasMoreArticles = newsViewModel.hasMoreSearchResults,
            paddingValues = PaddingValues(),
            onArticleClick = onArticleClick,
            onLoadMore = {
                if (query.isNotBlank()) {
                    newsViewModel.searchNews(query)
                }
            },
            onRetry = {
                if (query.isNotBlank()) {
                    newsViewModel.searchNews(query)
                }
            },
            modifier = Modifier.weight(1f)
        )
    }
}
