package com.rokib3101.msfinance.ui.screens.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.PriceCheck
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToFinance: () -> Unit,
    onNavigateToCashCounter: () -> Unit,
    onNavigateToComparator: () -> Unit,
    onNavigateToShopping: () -> Unit,
    onNavigateToAbout: () -> Unit,
    onNavigateToSocialMedia: () -> Unit,
    onNavigateToPrivacyPolicy: () -> Unit,
    onNavigateToSettings: () -> Unit
) {
    val tools = listOf(
        HomeTool("Personal Finance", "Budget & expenses", Icons.Default.AccountBalanceWallet, Color(0xFF3F51B5), onNavigateToFinance),
        HomeTool("Cash Counter", "Count notes & coins", Icons.Default.AttachMoney, Color(0xFF2E7D32), onNavigateToCashCounter),
        HomeTool("Price Comparator", "Compare unit prices", Icons.Default.PriceCheck, Color(0xFF8E24AA), onNavigateToComparator),
        HomeTool("Shopping List", "Plan your market trip", Icons.Default.ShoppingCart, Color(0xFF1976D2), onNavigateToShopping)
    )

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("MS Finance", fontWeight = FontWeight.Bold) },
                actions = {
                    AppMoreMenu(
                        onNavigateToAbout = onNavigateToAbout,
                        onNavigateToSocialMedia = onNavigateToSocialMedia,
                        onNavigateToPrivacyPolicy = onNavigateToPrivacyPolicy,
                        onNavigateToSettings = onNavigateToSettings
                    )
                }
            )
        }
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 156.dp),
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) }) {
                Column(modifier = Modifier.padding(bottom = 4.dp)) {
                    Text("Your money, organized.", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text("Choose a tool to get started.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            items(tools) { tool ->
                ToolCard(tool)
            }
        }
    }
}

private data class HomeTool(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val color: Color,
    val onClick: () -> Unit
)

@Composable
private fun ToolCard(tool: HomeTool) {
    Card(
        onClick = tool.onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = Modifier.fillMaxWidth().height(148.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(shape = RoundedCornerShape(14.dp), color = tool.color.copy(alpha = 0.12f), modifier = Modifier.size(44.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(tool.icon, contentDescription = null, tint = tool.color)
                }
            }
            Column {
                Text(tool.title, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(3.dp))
                Text(tool.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}
