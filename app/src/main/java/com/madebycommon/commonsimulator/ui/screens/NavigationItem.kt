package com.madebycommon.commonsimulator.ui.screens

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.ui.graphics.vector.ImageVector

sealed class NavigationItem(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    object Watchlist : NavigationItem(
        route = "watchlist",
        title = "Watchlist",
        icon = Icons.Default.Home
    )
    
    object Portfolio : NavigationItem(
        route = "portfolio",
        title = "Portfolio",
        icon = Icons.Default.Person
    )
    
    object Trading : NavigationItem(
        route = "trading",
        title = "Trading",
        icon = Icons.Default.ShoppingCart
    )
}