package com.rokib3101.msfinance.ui.finance

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rokib3101.msfinance.data.model.Transaction
import com.rokib3101.msfinance.ui.components.AppTopBar
import com.rokib3101.msfinance.ui.components.CollectMessages
import com.rokib3101.msfinance.ui.components.EmptyState
import com.rokib3101.msfinance.ui.components.TransactionRow
import com.rokib3101.msfinance.ui.viewmodel.FinanceViewModel

@Composable
fun TransactionHistoryScreen(viewModel: FinanceViewModel, onBack: () -> Unit) {
    CollectMessages(viewModel.messages)
    val transactions by viewModel.activeTransactions.collectAsStateWithLifecycle()
    val wallets by viewModel.wallets.collectAsStateWithLifecycle()
    val walletNames = remember(wallets) { wallets.associate { it.id to it.name } }
    var deleteTarget by remember { mutableStateOf<Transaction?>(null) }

    Scaffold(topBar = { AppTopBar("Transaction History", onBack = onBack) }) { padding ->
        if (transactions.isEmpty()) {
            EmptyState("No transactions found.", Modifier.padding(padding))
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item { Spacer(Modifier.height(4.dp)) }
                items(transactions, key = { it.id }) { tx ->
                    TransactionRow(tx, walletNames, onDelete = { deleteTarget = tx })
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }

    deleteTarget?.let { tx ->
        DeleteTransactionDialog(
            onConfirm = { viewModel.trashTransaction(tx.id); deleteTarget = null },
            onDismiss = { deleteTarget = null }
        )
    }
}
