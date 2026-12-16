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
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.rokib3101.msfinance.data.model.Transaction
import com.rokib3101.msfinance.ui.components.AppTopBar
import com.rokib3101.msfinance.ui.components.CollectMessages
import com.rokib3101.msfinance.ui.components.ConfirmDialog
import com.rokib3101.msfinance.ui.components.EmptyState
import com.rokib3101.msfinance.ui.theme.ExpenseRed
import com.rokib3101.msfinance.ui.theme.IncomeGreen
import com.rokib3101.msfinance.ui.viewmodel.FinanceViewModel

@Composable
fun TrashScreen(viewModel: FinanceViewModel, onBack: () -> Unit) {
    CollectMessages(viewModel.messages)
    val trashed by viewModel.trashedTransactions.collectAsStateWithLifecycle()
    var confirmEmpty by remember { mutableStateOf(false) }
    var confirmForever by remember { mutableStateOf<Transaction?>(null) }

    Scaffold(
        topBar = {
            AppTopBar("Trash", onBack = onBack) {
                if (trashed.isNotEmpty()) {
                    IconButton(onClick = { confirmEmpty = true }) {
                        Icon(Icons.Default.DeleteForever, contentDescription = "Empty trash", tint = ExpenseRed)
                    }
                }
            }
        }
    ) { padding ->
        if (trashed.isEmpty()) {
            EmptyState("Trash is empty.", Modifier.padding(padding))
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(trashed, key = { it.id }) { tx ->
                    Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(tx.category.ifBlank { tx.type.name.lowercase().replaceFirstChar { it.uppercase() } },
                                    fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text(Money.format(tx.amount), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
                            }
                            Row {
                                IconButton(onClick = { viewModel.restoreTransaction(tx.id) }) {
                                    Icon(Icons.Default.Restore, contentDescription = "Restore", tint = IncomeGreen)
                                }
                                IconButton(onClick = { confirmForever = tx }) {
                                    Icon(Icons.Default.DeleteForever, contentDescription = "Delete forever", tint = ExpenseRed)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (confirmEmpty) {
        ConfirmDialog(
            title = "Empty Trash?",
            message = "All items in the trash will be permanently deleted.",
            confirmLabel = "Empty Trash",
            onConfirm = { viewModel.emptyTrash(); confirmEmpty = false },
            onDismiss = { confirmEmpty = false }
        )
    }
    confirmForever?.let { tx ->
        ConfirmDialog(
            title = "Delete forever?",
            message = "This transaction will be permanently deleted.",
            confirmLabel = "Delete",
            onConfirm = { viewModel.deleteForever(tx.id); confirmForever = null },
            onDismiss = { confirmForever = null }
        )
    }
}
