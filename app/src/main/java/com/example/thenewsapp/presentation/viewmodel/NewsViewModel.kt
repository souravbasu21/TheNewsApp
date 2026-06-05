package com.example.thenewsapp.presentation.viewmodel

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.thenewsapp.domain.model.Article
import com.example.thenewsapp.domain.usecase.NewsUseCases
import com.example.thenewsapp.presentation.common.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.IOException

class NewsViewModel(
    app: Application,
    private val newsUseCases: NewsUseCases
) : AndroidViewModel(app) {

    private val _headlines = MutableStateFlow<Resource<List<Article>>>(Resource.Loading())
    val headlines: StateFlow<Resource<List<Article>>> = _headlines.asStateFlow()
    var headlinesPage = 1
        private set
    private val headlinesArticles = mutableListOf<Article>()
    var hasMoreHeadlines = true
        private set

    private val _searchNews = MutableStateFlow<Resource<List<Article>>?>(null)
    val searchNews: StateFlow<Resource<List<Article>>?> = _searchNews.asStateFlow()
    var searchNewsPage = 1
        private set
    private val searchArticles = mutableListOf<Article>()
    var hasMoreSearchResults = true
        private set
    private var newSearchQuery: String? = null
    private var oldSearchQuery: String? = null

    private val _selectedArticle = MutableStateFlow<Article?>(null)
    val selectedArticle: StateFlow<Article?> = _selectedArticle.asStateFlow()

    val favoriteNews: StateFlow<List<Article>> = newsUseCases.getFavoriteArticles()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        getHeadlines("us")
    }

    fun getHeadlines(countryCode: String = "us") = viewModelScope.launch {
        headlinesInternet(countryCode)
    }

    fun searchNews(searchQuery: String) = viewModelScope.launch {
        searchNewsInternet(searchQuery)
    }

    fun selectArticle(article: Article) {
        _selectedArticle.value = article
    }

    fun addToFavorites(article: Article) = viewModelScope.launch {
        newsUseCases.addArticleToFavorites(article)
    }

    fun deleteArticle(article: Article) = viewModelScope.launch {
        newsUseCases.deleteArticleFromFavorites(article)
    }

    private fun handleHeadlinesResponse(resultResponse: List<Article>): Resource<List<Article>> {
        hasMoreHeadlines = resultResponse.isNotEmpty()
        headlinesPage++
        headlinesArticles.addAll(resultResponse)
        return Resource.Success(headlinesArticles.toList())
    }

    private fun handleSearchNewsResponse(resultResponse: List<Article>): Resource<List<Article>> {
        if (newSearchQuery != oldSearchQuery) {
            searchNewsPage = 2
            hasMoreSearchResults = resultResponse.isNotEmpty()
            oldSearchQuery = newSearchQuery
            searchArticles.clear()
            searchArticles.addAll(resultResponse)
        } else {
            hasMoreSearchResults = resultResponse.isNotEmpty()
            searchNewsPage++
            searchArticles.addAll(resultResponse)
        }
        return Resource.Success(searchArticles.toList())
    }

    private fun hasInternetConnection(context: Context): Boolean {
        (context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager).apply {
            return getNetworkCapabilities(activeNetwork)?.run {
                hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                    hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                    hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
            } ?: false
        }
    }

    private suspend fun headlinesInternet(countryCode: String) {
        _headlines.value = Resource.Loading()
        try {
            if (hasInternetConnection(getApplication())) {
                val response = newsUseCases.getHeadlines(countryCode, headlinesPage)
                _headlines.value = handleHeadlinesResponse(response)
            } else {
                _headlines.value = Resource.Error("No internet connection")
            }
        } catch (t: Throwable) {
            _headlines.value = when (t) {
                is IOException -> Resource.Error("Unable to connect")
                else -> Resource.Error(t.message ?: "No Signal")
            }
        }
    }

    private suspend fun searchNewsInternet(searchQuery: String) {
        newSearchQuery = searchQuery
        _searchNews.value = Resource.Loading()
        try {
            if (hasInternetConnection(getApplication())) {
                val response = newsUseCases.searchNews(searchQuery, searchNewsPage)
                _searchNews.value = handleSearchNewsResponse(response)
            } else {
                _searchNews.value = Resource.Error("No internet connection")
            }
        } catch (t: Throwable) {
            _searchNews.value = when (t) {
                is IOException -> Resource.Error("Unable to connect")
                else -> Resource.Error(t.message ?: "No Signal")
            }
        }
    }
}
