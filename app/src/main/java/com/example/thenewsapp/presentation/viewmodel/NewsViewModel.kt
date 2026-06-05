package com.example.thenewsapp.presentation.viewmodel

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.thenewsapp.domain.model.Article
import com.example.thenewsapp.domain.model.NewsResponse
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

    private val _headlines = MutableStateFlow<Resource<NewsResponse>>(Resource.Loading())
    val headlines: StateFlow<Resource<NewsResponse>> = _headlines.asStateFlow()
    var headlinesPage = 1
        private set
    private var headlinesResponse: NewsResponse? = null

    private val _searchNews = MutableStateFlow<Resource<NewsResponse>?>(null)
    val searchNews: StateFlow<Resource<NewsResponse>?> = _searchNews.asStateFlow()
    var searchNewsPage = 1
        private set
    private var searchNewsResponse: NewsResponse? = null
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

    private fun handleHeadlinesResponse(resultResponse: NewsResponse): Resource<NewsResponse> {
        headlinesPage++
        if (headlinesResponse == null) {
            headlinesResponse = resultResponse
        } else {
            headlinesResponse?.articles?.addAll(resultResponse.articles)
        }
        return Resource.Success(headlinesResponse ?: resultResponse)
    }

    private fun handleSearchNewsResponse(resultResponse: NewsResponse): Resource<NewsResponse> {
        if (searchNewsResponse == null || newSearchQuery != oldSearchQuery) {
            searchNewsPage = 2
            oldSearchQuery = newSearchQuery
            searchNewsResponse = resultResponse
        } else {
            searchNewsPage++
            searchNewsResponse?.articles?.addAll(resultResponse.articles)
        }
        return Resource.Success(searchNewsResponse ?: resultResponse)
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
