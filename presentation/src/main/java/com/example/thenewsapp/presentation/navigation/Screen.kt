package com.example.thenewsapp.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(
    val route: String,
    val label: String,
    val icon: ImageVector? = null
) {
    object Headlines : Screen("headlines", "Headlines", Icons.Filled.Public)
    object Search : Screen("search", "Search", Icons.Filled.Search)
    object Favorites : Screen("favorites", "Favorites", Icons.Filled.Favorite)
    object Article : Screen("article", "Article")
}
