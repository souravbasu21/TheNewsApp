package com.example.thenewsapp.presentation.screen

import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.thenewsapp.presentation.theme.NewsRed
import com.example.thenewsapp.presentation.viewmodel.NewsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArticleScreen(
    newsViewModel: NewsViewModel,
    onBackClick: () -> Unit
) {
    val article by newsViewModel.selectedArticle.collectAsStateWithLifecycle()
    val favorites by newsViewModel.favoriteNews.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var showUnsaveConfirmation by remember { mutableStateOf(false) }
    val isSaved = article?.articleUrl?.let { articleUrl ->
        favorites.any { it.articleUrl == articleUrl }
    } ?: false

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = article?.sourceName ?: "Article") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            article?.let {
                FloatingActionButton(
                    containerColor = NewsRed,
                    contentColor = Color.White,
                    onClick = {
                        if (isSaved) {
                            showUnsaveConfirmation = true
                        } else {
                            newsViewModel.addToFavorites(it)
                            Toast.makeText(
                                context,
                                "Article saved to favorites",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                ) {
                    Icon(
                        imageVector = if (isSaved) {
                            Icons.Filled.Favorite
                        } else {
                            Icons.Outlined.FavoriteBorder
                        },
                        contentDescription = if (isSaved) {
                            "Remove from favorites"
                        } else {
                            "Add to favorites"
                        }
                    )
                }
            }
        }
    ) { paddingValues ->
        val url = article?.articleUrl
        if (url.isNullOrBlank()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "Article URL is unavailable")
            }
        } else {
            AndroidView(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                factory = { context ->
                    WebView(context).apply {
                        webViewClient = WebViewClient()
                        loadUrl(url)
                    }
                },
                update = { webView ->
                    if (webView.url != url) {
                        webView.loadUrl(url)
                    }
                }
            )
        }
    }

    if (showUnsaveConfirmation) {
        val selectedArticle = article
        AlertDialog(
            onDismissRequest = { showUnsaveConfirmation = false },
            title = { Text(text = "Remove favorite?") },
            text = { Text(text = "This article will be removed from your favorites.") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = NewsRed),
                    onClick = {
                        selectedArticle?.let { newsViewModel.deleteArticle(it) }
                        showUnsaveConfirmation = false
                        Toast.makeText(
                            context,
                            "Article removed from favorites",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                ) {
                    Text(text = "Remove")
                }
            },
            dismissButton = {
                TextButton(onClick = { showUnsaveConfirmation = false }) {
                    Text(text = "Cancel")
                }
            }
        )
    }
}
