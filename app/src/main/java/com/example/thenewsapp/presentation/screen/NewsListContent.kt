package com.example.thenewsapp.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.thenewsapp.domain.model.Article
import com.example.thenewsapp.domain.model.NewsResponse
import com.example.thenewsapp.presentation.common.Constants
import com.example.thenewsapp.presentation.common.Resource

@Composable
fun NewsListContent(
    resource: Resource<NewsResponse>?,
    page: Int,
    paddingValues: PaddingValues,
    onArticleClick: (Article) -> Unit,
    onLoadMore: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val articles = resource?.data?.articles.orEmpty()
    val isLoading = resource is Resource.Loading
    val isError = resource is Resource.Error
    val listState = rememberLazyListState()
    val shouldLoadMore by rememberShouldLoadMore(listState, articles.size, isLoading, isError)

    LaunchedEffect(shouldLoadMore) {
        val totalResults = resource?.data?.totalResults ?: 0
        val totalPages = totalResults / Constants.QUERY_PAGE_SIZE + 2
        if (shouldLoadMore && page < totalPages) {
            onLoadMore()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(paddingValues)
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(
                items = articles,
                key = { article -> article.url ?: article.hashCode() }
            ) { article ->
                ArticleListItem(article = article, onClick = onArticleClick)
            }

            if (isLoading && articles.isNotEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillParentMaxWidth()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }
        }

        if (isLoading && articles.isEmpty()) {
            CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        }

        if (isError && articles.isEmpty()) {
            ErrorState(
                message = resource?.message ?: "Something went wrong",
                onRetry = onRetry,
                modifier = Modifier.align(Alignment.Center)
            )
        }
    }
}

@Composable
fun ErrorState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    androidx.compose.foundation.layout.Column(
        modifier = modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.error
        )
        Button(onClick = onRetry) {
            Text(text = "Retry")
        }
    }
}

@Composable
private fun rememberShouldLoadMore(
    listState: LazyListState,
    itemCount: Int,
    isLoading: Boolean,
    isError: Boolean
) = remember(listState, itemCount, isLoading, isError) {
    derivedStateOf {
        val lastVisibleItemIndex = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
        itemCount >= Constants.QUERY_PAGE_SIZE &&
            lastVisibleItemIndex >= itemCount - 4 &&
            !isLoading &&
            !isError
    }
}
