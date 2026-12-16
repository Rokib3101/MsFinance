package com.rokib3101.msfinance.ui.finance

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rokib3101.msfinance.core.format.Money
import com.rokib3101.msfinance.data.model.Transaction
import com.rokib3101.msfinance.data.model.TransactionType
import com.rokib3101.msfinance.data.model.Wallet
import com.rokib3101.msfinance.data.repo.Ledger
import com.rokib3101.msfinance.ui.components.AppTopBar
import com.rokib3101.msfinance.ui.components.CollectMessages
import com.rokib3101.msfinance.ui.components.ConfirmDialog
import com.rokib3101.msfinance.ui.components.ExpensePieChart
import com.rokib3101.msfinance.ui.components.GradientCard
import com.rokib3101.msfinance.ui.components.TransactionRow
import com.rokib3101.msfinance.ui.theme.ExpenseRedLight
import com.rokib3101.msfinance.ui.theme.IncomeGreenLight
import com.rokib3101.msfinance.ui.viewmodel.FinanceViewModel
import java.util.Calendar

@Composable
fun FinanceDashboardScreen(
    viewModel: FinanceViewModel,
    onBack: () -> Unit,
    onNewEntry: () -> Unit,
    onHistory: () -> Unit,
    onInsights: () -> Unit,
    onSettings: () -> Unit,
    onAssets: () -> Unit,
    onSummary: () -> Unit
) {
    CollectMessages(viewModel.messages)
    val transactions by viewModel.activeTransactions.collectAsStateWithLifecycle()
    val wallets by viewModel.wallets.collectAsStateWithLifecycle()

    val now = remember { Calendar.getInstance() }
    val month = now.get(Calendar.MONTH) + 1
    val year = now.get(Calendar.YEAR)

    val thisMonth = remember(transactions) { transactions.filter { Ledger.isInMonth(it.date, month, year) } }
    val income = thisMonth.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
    val expense = thisMonth.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
    val categories = remember(transactions) { Ledger.expenseByCategory(transactions, month, year) }
    val walletNames = remember(wallets) { wallets.associate { it.id to it.name } }

    var deleteTarget by remember { mutableStateOf<Transaction?>(null) }

    Scaffold(
        topBar = {
            AppTopBar("Personal Finance", onBack = onBack) {
                IconButton(onClick = onInsights) { Icon(Icons.Default.Insights, contentDescription = "Insights") }
                IconButton(onClick = onHistory) { Icon(Icons.Default.History, contentDescription = "History") }
                IconButton(onClick = onSettings) { Icon(Icons.Default.Settings, contentDescription = "Settings") }
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onNewEntry,
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("New Entry") }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Spacer(Modifier.height(8.dp)) }

            item { MonthCard(netSavings = income - expense, income = income, expense = expense) }

            item {
                DashboardHeader("My Wallets", Icons.Default.AccountBalanceWallet)
                Spacer(Modifier.height(8.dp))
                WalletRow(wallets)
            }

            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    QuickAction("Assets", Icons.Default.AccountBalance, Color(0xFF1976D2), Modifier.weight(1f), onAssets)
                    QuickAction("Profit/Loss", Icons.AutoMirrored.Filled.TrendingUp, Color(0xFF00796B), Modifier.weight(1f), onSummary)
                }
            }

            if (categories.isNotEmpty() && expense > 0) {
                item {
                    DashboardHeader("Expense Analysis", Icons.Default.PieChart)
                    Spacer(Modifier.height(8.dp))
                    ExpensePieChart(categories, expense)
                }
            }

            item {
                DashboardHeader("Recent Transactions", Icons.Default.ReceiptLong)
                if (thisMonth.isEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    Card(Modifier.fillMaxWidth()) {
                        Text(
                            "No transactions recorded this month.",
                            modifier = Modifier.padding(16.dp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            items(thisMonth.take(5), key = { it.id }) { tx ->
                TransactionRow(tx, walletNames, onDelete = { deleteTarget = tx })
            }
            item { Spacer(Modifier.height(80.dp)) }
        }
    }

    deleteTarget?.let { tx ->
        DeleteTransactionDialog(
            onConfirm = { viewModel.trashTransaction(tx.id); deleteTarget = null },
            onDismiss = { deleteTarget = null }
        )
    }
}

@Composable
fun DeleteTransactionDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    ConfirmDialog(
        title = "Delete Transaction",
        message = "Move this transaction to the trash? The wallet balance will be restored, and you can bring it back from Trash.",
        confirmLabel = "Delete",
        onConfirm = onConfirm,
        onDismiss = onDismiss
    )
}

@Composable
private fun MonthCard(netSavings: Double, income: Double, expense: Double) {
    GradientCard {
        Column {
            Text("Net Savings (This Month)", color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp)
            Spacer(Modifier.height(4.dp))
            Text(Money.format(netSavings), color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(20.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MiniStat("Monthly Income", income, Icons.Default.ArrowDownward, IncomeGreenLight, Modifier.weight(1f))
                MiniStat("Monthly Expense", expense, Icons.Default.ArrowUpward, ExpenseRedLight, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun MiniStat(title: String, amount: Double, icon: ImageVector, tint: Color, modifier: Modifier) {
    Surface(color = Color.White.copy(alpha = 0.15f), shape = RoundedCornerShape(16.dp), modifier = modifier) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = CircleShape, color = tint.copy(alpha = 0.2f), modifier = Modifier.size(32.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
                }
            }
            Spacer(Modifier.width(8.dp))
            Column {
                Text(title, color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp)
                Text(
                    Money.format(amount),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun DashboardHeader(title: String, icon: ImageVector) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun WalletRow(wallets: List<Wallet>) {
    if (wallets.isEmpty()) {
        Card(Modifier.fillMaxWidth()) { Text("No wallets yet.", modifier = Modifier.padding(16.dp)) }
        return
    }
    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        items(wallets, key = { it.id }) { wallet ->
            Card(modifier = Modifier.width(150.dp), shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.padding(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.AccountBalanceWallet,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(wallet.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(Money.format(wallet.balance), fontWeight = FontWeight.Bold, fontSize = 16.sp, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun QuickAction(title: String, icon: ImageVector, color: Color, modifier: Modifier, onClick: () -> Unit) {
    Surface(onClick = onClick, shape = RoundedCornerShape(16.dp), color = color.copy(alpha = 0.1f), modifier = modifier) {
        Column(Modifier.padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
            Spacer(Modifier.height(6.dp))
            Text(title, color = color, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
    }
}
