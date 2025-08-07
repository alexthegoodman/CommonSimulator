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
import com.madebycommon.commonsimulator.ui.theme.FinTechPrimary

data class PortfolioItem(
    val symbol: String,
    val name: String,
    val quantity: Int,
    val purchasePrice: Double,
    val currentPrice: Double,
    val totalValue: Double
) {
    val profitLoss: Double
        get() = (currentPrice - purchasePrice) * quantity
    
    val profitLossPercent: Double
        get() = ((currentPrice - purchasePrice) / purchasePrice) * 100
}

@Composable
fun PortfolioScreen(
    portfolioItems: List<PortfolioItem> = samplePortfolio()
) {
    val totalValue = portfolioItems.sumOf { it.totalValue }
    val totalProfitLoss = portfolioItems.sumOf { it.profitLoss }
    val totalProfitLossPercent = if (totalValue > 0) (totalProfitLoss / (totalValue - totalProfitLoss)) * 100 else 0.0
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Text(
            text = "Portfolio",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        // Portfolio Summary Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(
                containerColor = FinTechPrimary
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Total Portfolio Value",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                
                Text(
                    text = "$${String.format("%.2f", totalValue)}",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
                
                val profitLossColor = if (totalProfitLoss >= 0) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimary
                Text(
                    text = "${if (totalProfitLoss >= 0) "+" else ""}${String.format("%.2f", totalProfitLoss)} (${String.format("%.2f", totalProfitLossPercent)}%)",
                    style = MaterialTheme.typography.titleMedium,
                    color = profitLossColor,
                    fontWeight = FontWeight.Medium
                )
            }
        }
        
        // Holdings List
        Text(
            text = "Holdings",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(portfolioItems) { item ->
                PortfolioItemCard(item = item)
            }
        }
    }
}

@Composable
private fun PortfolioItemCard(
    item: PortfolioItem
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(
            containerColor = CardBackground
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = item.symbol,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                    
                    Text(
                        text = "${item.quantity} shares",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                
                Column(
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "$${String.format("%.2f", item.currentPrice)}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    
                    val profitLossColor = if (item.profitLoss >= 0) ProfitGreen else LossRed
                    Text(
                        text = "${if (item.profitLoss >= 0) "+" else ""}${String.format("%.2f", item.profitLoss)}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = profitLossColor,
                        fontWeight = FontWeight.Medium
                    )
                    
                    Text(
                        text = "${if (item.profitLossPercent >= 0) "+" else ""}${String.format("%.2f", item.profitLossPercent)}%",
                        style = MaterialTheme.typography.bodyMedium,
                        color = profitLossColor
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Total Value: $${String.format("%.2f", item.totalValue)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                )
                
                Text(
                    text = "Avg: $${String.format("%.2f", item.purchasePrice)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                )
            }
        }
    }
}

private fun samplePortfolio(): List<PortfolioItem> = listOf(
    PortfolioItem("AAPL", "Apple Inc.", 50, 145.00, 150.25, 7512.50),
    PortfolioItem("GOOGL", "Alphabet Inc.", 5, 2850.00, 2800.75, 14003.75),
    PortfolioItem("TSLA", "Tesla Inc.", 20, 800.00, 850.30, 17006.00),
    PortfolioItem("NVDA", "NVIDIA Corporation", 100, 210.00, 220.45, 22045.00)
)