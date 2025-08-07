package com.madebycommon.commonsimulator.ui.screens

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.ui.graphics.vector.ImageVector

sealed class NavigationItem(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    object Watchlist : NavigationItem(
        route = "watchlist",
        title = "Watchlist",
        icon = Icons.Default.ShowChart
    )
    
    object Portfolio : NavigationItem(
        route = "portfolio",
        title = "Portfolio",
        icon = Icons.Default.AccountBalance
    )
    
    object Trading : NavigationItem(
        route = "trading",
        title = "Trading",
        icon = Icons.Default.TrendingUp
    )
}