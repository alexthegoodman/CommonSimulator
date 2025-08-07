package com.madebycommon.commonsimulator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.madebycommon.commonsimulator.ui.screens.NavigationItem
import com.madebycommon.commonsimulator.ui.screens.PortfolioScreen
import com.madebycommon.commonsimulator.ui.screens.StockListScreen
import com.madebycommon.commonsimulator.ui.screens.TradingScreen
import com.madebycommon.commonsimulator.ui.theme.CommonSimulatorTheme
import com.madebycommon.commonsimulator.viewmodel.StockViewModel
import androidx.lifecycle.viewmodel.compose.viewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CommonSimulatorTheme {
                StockTradingApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockTradingApp() {
    val navController = rememberNavController()
    val items = listOf(
        NavigationItem.Watchlist,
        NavigationItem.Portfolio,
        NavigationItem.Trading
    )
    
    // Get the application container
    val application = LocalContext.current.applicationContext as StockSimulatorApplication
    val container = application.container

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination
                
                items.forEach { item ->
                    val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                    NavigationBarItem(
                        icon = { 
                            Icon(
                                imageVector = item.icon, 
                                contentDescription = item.title
                            ) 
                        },
                        label = { Text(item.title) },
                        selected = selected,
                        onClick = {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                            unselectedIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            unselectedTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = NavigationItem.Watchlist.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(NavigationItem.Watchlist.route) {
                val stockViewModel: StockViewModel = viewModel(
                    factory = StockViewModel.Factory(container.stockRepository)
                )
                StockListScreen(
                    viewModel = stockViewModel,
                    onStockClick = { symbol ->
                        // TODO: Navigate to stock detail screen
                    }
                )
            }
            
            composable(NavigationItem.Portfolio.route) {
                PortfolioScreen()
            }
            
            composable(NavigationItem.Trading.route) {
                TradingScreen(
                    onTrade = { symbol, quantity, type ->
                        // TODO: Implement trade execution
                    }
                )
            }
        }
    }
}