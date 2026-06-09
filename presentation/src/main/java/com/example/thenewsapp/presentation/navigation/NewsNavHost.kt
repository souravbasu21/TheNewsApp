package com.example.thenewsapp.presentation.navigation

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.thenewsapp.domain.model.Article
import com.example.thenewsapp.presentation.screen.ArticleScreen
import com.example.thenewsapp.presentation.screen.FavoritesScreen
import com.example.thenewsapp.presentation.screen.HeadlinesScreen
import com.example.thenewsapp.presentation.screen.SearchScreen
import com.example.thenewsapp.presentation.viewmodel.NewsViewModel

@Composable
fun NewsNavHost(newsViewModel: NewsViewModel) {
    val navController = rememberNavController()
    val bottomScreens = listOf(Screen.Headlines, Screen.Search, Screen.Favorites)
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = currentRoute in bottomScreens.map { it.route }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomScreens.forEach { screen ->
                        NavigationBarItem(
                            selected = currentRoute == screen.route,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                screen.icon?.let {
                                    Icon(imageVector = it, contentDescription = screen.label)
                                }
                            },
                            label = { Text(screen.label) }
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        val openArticle: (Article) -> Unit = { article ->
            newsViewModel.selectArticle(article)
            navController.navigate(Screen.Article.route)
        }

        NavHost(
            navController = navController,
            startDestination = Screen.Headlines.route,
            modifier = Modifier,
        ) {
            composable(Screen.Headlines.route) {
                HeadlinesScreen(
                    paddingValues = paddingValues,
                    newsViewModel = newsViewModel,
                    onArticleClick = openArticle
                )
            }
            composable(Screen.Search.route) {
                SearchScreen(
                    paddingValues = paddingValues,
                    newsViewModel = newsViewModel,
                    onArticleClick = openArticle
                )
            }
            composable(Screen.Favorites.route) {
                FavoritesScreen(
                    paddingValues = paddingValues,
                    newsViewModel = newsViewModel,
                    onArticleClick = openArticle
                )
            }
            composable(Screen.Article.route) {
                ArticleScreen(
                    newsViewModel = newsViewModel,
                    onBackClick = { navController.popBackStack() }
                )
            }
        }
    }
}
