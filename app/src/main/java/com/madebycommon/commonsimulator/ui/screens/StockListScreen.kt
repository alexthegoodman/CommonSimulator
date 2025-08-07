package com.madebycommon.commonsimulator.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.madebycommon.commonsimulator.ui.theme.CardBackground
import com.madebycommon.commonsimulator.ui.theme.ProfitGreen
import com.madebycommon.commonsimulator.ui.theme.LossRed

data class StockItem(
    val symbol: String,
    val name: String,
    val price: Double,
    val change: Double,
    val changePercent: Double,
    val volume: Long
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StockListScreen(
    stocks: List<StockItem> = sampleStocks(),
    onStockClick: (String) -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Text(
            text = "Watchlist",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(stocks) { stock ->
                StockCard(
                    stock = stock,
                    onClick = { onStockClick(stock.symbol) }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StockCard(
    stock: StockItem,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(
            containerColor = CardBackground
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = stock.symbol,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                
                Text(
                    text = stock.name,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
            
            Column(
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = "$${String.format("%.2f", stock.price)}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                
                val changeColor = if (stock.change >= 0) ProfitGreen else LossRed
                val changeText = "${if (stock.change >= 0) "+" else ""}${String.format("%.2f", stock.change)} (${String.format("%.2f", stock.changePercent)}%)"
                
                Text(
                    text = changeText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = changeColor,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

private fun sampleStocks(): List<StockItem> = listOf(
    StockItem("AAPL", "Apple Inc.", 150.25, 2.50, 1.69, 45000000),
    StockItem("GOOGL", "Alphabet Inc.", 2800.75, -15.25, -0.54, 1200000),
    StockItem("MSFT", "Microsoft Corporation", 310.50, 5.75, 1.89, 28000000),
    StockItem("AMZN", "Amazon.com Inc.", 3200.00, -45.00, -1.39, 3500000),
    StockItem("TSLA", "Tesla Inc.", 850.30, 25.80, 3.13, 15000000),
    StockItem("NVDA", "NVIDIA Corporation", 220.45, 8.90, 4.21, 42000000),
    StockItem("META", "Meta Platforms Inc.", 275.60, -3.20, -1.15, 18000000),
    StockItem("NFLX", "Netflix Inc.", 385.75, 12.45, 3.34, 8500000)
)