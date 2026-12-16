package com.rokib3101.msfinance.ui.finance

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rokib3101.msfinance.core.format.Money
import com.rokib3101.msfinance.core.math.ExpressionParser
import com.rokib3101.msfinance.data.model.Category
import com.rokib3101.msfinance.data.model.TransactionType
import com.rokib3101.msfinance.data.model.Wallet
import com.rokib3101.msfinance.ui.components.AmountField
import com.rokib3101.msfinance.ui.components.AppTopBar
import com.rokib3101.msfinance.ui.components.CollectMessages
import com.rokib3101.msfinance.ui.components.ConfirmDialog
import com.rokib3101.msfinance.ui.components.EmptyState
import com.rokib3101.msfinance.ui.components.FormDialog
import com.rokib3101.msfinance.ui.components.NameDialog
import com.rokib3101.msfinance.ui.theme.ExpenseRed
import com.rokib3101.msfinance.ui.viewmodel.FinanceViewModel

@Composable
fun WalletsScreen(viewModel: FinanceViewModel, onBack: () -> Unit) {
    CollectMessages(viewModel.messages)
    val wallets by viewModel.wallets.collectAsStateWithLifecycle()
    var showAdd by remember { mutableStateOf(false) }
    var editTarget by remember { mutableStateOf<Wallet?>(null) }
    var deleteTarget by remember { mutableStateOf<Wallet?>(null) }

    Scaffold(
        topBar = { AppTopBar("Wallets", onBack = onBack) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAdd = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add wallet")
            }
        }
    ) { padding ->
        if (wallets.isEmpty()) {
            EmptyState("No wallets yet. Tap + to add one.", Modifier.padding(padding))
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(wallets, key = { it.id }) { wallet ->
                    Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(wallet.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text(
                                    "Balance: ${Money.format(wallet.balance)}",
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { editTarget = wallet }) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit")
                            }
                            IconButton(onClick = { deleteTarget = wallet }) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = ExpenseRed.copy(alpha = 0.7f))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAdd) {
        WalletDialog(
            title = "Add Wallet",
            initial = null,
            onDismiss = { showAdd = false },
            onConfirm = { name, balance -> viewModel.addWallet(name, balance); showAdd = false }
        )
    }
    editTarget?.let { wallet ->
        WalletDialog(
            title = "Edit Wallet",
            initial = wallet,
            onDismiss = { editTarget = null },
            onConfirm = { name, balance -> viewModel.updateWallet(wallet.id, name, balance); editTarget = null }
        )
    }
    deleteTarget?.let { wallet ->
        ConfirmDialog(
            title = "Delete \"${wallet.name}\"?",
            message = "Wallets that have transaction history can't be deleted.",
            confirmLabel = "Delete",
            onConfirm = { viewModel.deleteWallet(wallet.id); deleteTarget = null },
            onDismiss = { deleteTarget = null }
        )
    }
}

@Composable
private fun WalletDialog(
    title: String,
    initial: Wallet?,
    onDismiss: () -> Unit,
    onConfirm: (name: String, balance: Double) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name.orEmpty()) }
    var balanceText by remember { mutableStateOf(initial?.let { Money.plain(it.balance) } ?: "0") }
    val balance = ExpressionParser.evaluate(balanceText)

    FormDialog(
        title = title,
        confirmEnabled = name.isNotBlank() && balance != null,
        onConfirm = { onConfirm(name.trim(), balance ?: 0.0) },
        onDismiss = onDismiss
    ) {
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Wallet name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        AmountField(balanceText, { balanceText = it }, label = "Balance")
    }
}

@Composable
fun CategoriesScreen(viewModel: FinanceViewModel, onBack: () -> Unit) {
    CollectMessages(viewModel.messages)
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    var tab by remember { mutableIntStateOf(0) }
    val type = if (tab == 0) TransactionType.EXPENSE else TransactionType.INCOME
    val visible = remember(categories, type) { categories.filter { it.type == type } }
    var showAdd by remember { mutableStateOf(false) }
    var deleteTarget by remember { mutableStateOf<Category?>(null) }

    Scaffold(
        topBar = { AppTopBar("Categories", onBack = onBack) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAdd = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add category")
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            TabRow(selectedTabIndex = tab) {
                Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Expense", fontWeight = FontWeight.Bold) })
                Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Income", fontWeight = FontWeight.Bold) })
            }
            if (visible.isEmpty()) {
                EmptyState("No categories yet. Tap + to add one.")
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(visible, key = { it.id }) { category ->
                        Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(start = 16.dp, top = 4.dp, bottom = 4.dp, end = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(category.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                IconButton(onClick = { deleteTarget = category }) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = ExpenseRed.copy(alpha = 0.7f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAdd) {
        NameDialog(
            title = "Add ${if (type == TransactionType.EXPENSE) "Expense" else "Income"} Category",
            label = "Category name",
            onConfirm = { viewModel.addCategory(it, type); showAdd = false },
            onDismiss = { showAdd = false }
        )
    }
    deleteTarget?.let { category ->
        ConfirmDialog(
            title = "Delete \"${category.name}\"?",
            message = "Existing transactions keep their category name.",
            confirmLabel = "Delete",
            onConfirm = { viewModel.deleteCategory(category.id); deleteTarget = null },
            onDismiss = { deleteTarget = null }
        )
    }
}
