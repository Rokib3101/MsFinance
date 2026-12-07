package com.rokib3101.msfinance.ui.screens.finance

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rokib3101.msfinance.core.utils.BanglaUtils
import com.rokib3101.msfinance.data.local.TransactionEntity
import com.rokib3101.msfinance.data.local.TransactionType
import com.rokib3101.msfinance.data.local.WalletEntity
import com.rokib3101.msfinance.ui.viewmodels.FinanceViewModel
import java.text.SimpleDateFormat
import java.util.*

private data class MonthlySnapshot(
    val income: Double,
    val expense: Double,
    val categoryData: Map<String, Double>,
    val recentTransactions: List<TransactionEntity>
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinanceDashboardScreen(
    viewModel: FinanceViewModel,
    onNavigateToEntry: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToInsights: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToAssets: () -> Unit,
    onNavigateToSummary: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val activeTxs by viewModel.activeTransactions.collectAsState()
    val wallets by viewModel.wallets.collectAsState()

    val now = Calendar.getInstance()
    val currentMonth = now.get(Calendar.MONTH) + 1
    val currentYear = now.get(Calendar.YEAR)

    val monthlySnapshot = remember(activeTxs, currentMonth, currentYear) {
        val calendar = Calendar.getInstance()
        val monthTransactions = activeTxs.filter { transaction ->
            calendar.timeInMillis = transaction.date
            calendar.get(Calendar.MONTH) + 1 == currentMonth &&
                calendar.get(Calendar.YEAR) == currentYear
        }.sortedByDescending { it.date }

        val income = monthTransactions
            .filter { it.type == TransactionType.INCOME }
            .sumOf { it.amount }
        val expenses = monthTransactions.filter { it.type == TransactionType.EXPENSE }
        val expense = expenses.sumOf { it.amount }
        val categories = expenses.groupingBy { it.category }.fold(0.0) { total, transaction ->
            total + transaction.amount
        }

        MonthlySnapshot(
            income = income,
            expense = expense,
            categoryData = categories,
            recentTransactions = monthTransactions.take(5)
        )
    }
    val monthlyIncome = monthlySnapshot.income
    val monthlyExpense = monthlySnapshot.expense
    val netSavings = monthlyIncome - monthlyExpense
    val categoryData = monthlySnapshot.categoryData
    val currentMonthTxs = monthlySnapshot.recentTransactions

    var deleteTxTarget by remember { mutableStateOf<TransactionEntity?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Personal Finance", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToInsights) {
                        Icon(Icons.Default.Insights, contentDescription = "Insights")
                    }
                    IconButton(onClick = onNavigateToHistory) {
                        Icon(Icons.Default.History, contentDescription = "History")
                    }
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNavigateToEntry,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("New Entry") }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Spacer(modifier = Modifier.height(8.dp)) }

            // Monthly Net Savings Summary Card
            item {
                MonthlySummaryCard(
                    netSavings = netSavings,
                    income = monthlyIncome,
                    expense = monthlyExpense
                )
            }

            // Wallets Grid
            item {
                SectionHeader("My Wallets", Icons.Default.AccountBalanceWallet)
                Spacer(modifier = Modifier.height(8.dp))
                WalletRow(wallets = wallets)
            }

            // Quick Actions
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickActionButton(
                        modifier = Modifier.weight(1f),
                        title = "Assets",
                        icon = Icons.Default.AccountBalance,
                        color = Color(0xFF1976D2),
                        onClick = onNavigateToAssets
                    )
                    QuickActionButton(
                        modifier = Modifier.weight(1f),
                        title = "Profit/Loss",
                        icon = Icons.Default.TrendingUp,
                        color = Color(0xFF00796B),
                        onClick = onNavigateToSummary
                    )
                }
            }

            // Expense Analysis
            if (categoryData.isNotEmpty() && monthlyExpense > 0) {
                item {
                    SectionHeader("Expense Analysis", Icons.Default.PieChart)
                    Spacer(modifier = Modifier.height(8.dp))
                    ExpensePieChart(categoryData = categoryData, totalExpense = monthlyExpense)
                }
            }

            // Recent Transactions
            item {
                SectionHeader("Recent Transactions", Icons.Default.ReceiptLong)
                Spacer(modifier = Modifier.height(8.dp))
                if (currentMonthTxs.isEmpty()) {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "No transactions recorded this month.",
                            modifier = Modifier.padding(16.dp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            items(currentMonthTxs) { tx ->
                TransactionCardItem(
                    transaction = tx,
                    onDeleteClick = { deleteTxTarget = tx }
                )
            }

            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
    }

    deleteTxTarget?.let { tx ->
        AlertDialog(
            onDismissRequest = { deleteTxTarget = null },
            title = { Text("Delete Transaction") },
            text = { Text("Are you sure you want to delete this transaction? Wallet balance will be restored.") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    onClick = {
                        viewModel.deleteTransaction(tx)
                        deleteTxTarget = null
                    }
                ) {
                    Text("Yes, Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTxTarget = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun MonthlySummaryCard(netSavings: Double, income: Double, expense: Double) {
    Card(
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF1E3C72), Color(0xFF2A5298))
                    )
                )
                .padding(20.dp)
        ) {
            Column {
                Text("Total Net Savings (This Month)", color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "৳ ${BanglaUtils.toBangla(BanglaUtils.addCommasIfNeeded(netSavings))}",
                    color = Color.White,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(20.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SummaryMiniCard(
                        modifier = Modifier.weight(1f),
                        title = "Monthly Income",
                        amount = income,
                        icon = Icons.Default.ArrowDownward,
                        iconColor = Color(0xFF69F0AE)
                    )
                    SummaryMiniCard(
                        modifier = Modifier.weight(1f),
                        title = "Monthly Expense",
                        amount = expense,
                        icon = Icons.Default.ArrowUpward,
                        iconColor = Color(0xFFFF5252)
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryMiniCard(
    modifier: Modifier = Modifier,
    title: String,
    amount: Double,
    icon: ImageVector,
    iconColor: Color
) {
    Surface(
        color = Color.White.copy(alpha = 0.15f),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = iconColor.copy(alpha = 0.2f),
                modifier = Modifier.size(32.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(18.dp))
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(title, color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp)
                Text(
                    "৳ ${BanglaUtils.toBangla(BanglaUtils.addCommasIfNeeded(amount))}",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
fun SectionHeader(title: String, icon: ImageVector) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = Color(0xFF1E3C72), modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun WalletRow(wallets: List<WalletEntity>) {
    if (wallets.isEmpty()) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Text("No wallets found.", modifier = Modifier.padding(16.dp))
        }
    } else {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(wallets) { wallet ->
                Card(
                    modifier = Modifier.width(150.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AccountBalanceWallet, contentDescription = null, tint = Color(0xFF1E3C72), modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(wallet.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "৳ ${BanglaUtils.toBangla(BanglaUtils.addCommasIfNeeded(wallet.balance))}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun QuickActionButton(
    modifier: Modifier = Modifier,
    title: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = color.copy(alpha = 0.1f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(6.dp))
            Text(title, color = color, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
    }
}



@Composable
fun TransactionCardItem(transaction: TransactionEntity, onDeleteClick: () -> Unit) {
    val isIncome = transaction.type == TransactionType.INCOME
    val color = if (isIncome) Color(0xFF388E3C) else Color(0xFFD32F2F)
    val icon = if (isIncome) Icons.Default.ArrowDownward else Icons.Default.ArrowUpward
    val sdf = SimpleDateFormat("dd MMM  hh:mm a", Locale.getDefault())

    Card(
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = color.copy(alpha = 0.1f),
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(transaction.category, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(sdf.format(Date(transaction.date)), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (transaction.note.isNotBlank()) {
                    Text("নোট: ${transaction.note}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${if (isIncome) "+" else "-"} ৳ ${BanglaUtils.toBangla(BanglaUtils.addCommasIfNeeded(transaction.amount))}",
                    color = color,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                IconButton(onClick = onDeleteClick) {
                    Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = Color.Red.copy(alpha = 0.7f))
                }
            }
        }
    }
}

// Helper extension for formatting number string
private fun BanglaUtils.addCommasIfNeeded(value: Double): String {
    val str = if (value == value.toLong().toDouble()) value.toLong().toString() else String.format(Locale.US, "%.2f", value)
    return str
}
