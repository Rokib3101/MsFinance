package com.rokib3101.msfinance.ui.screens.cashcounter

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rokib3101.msfinance.core.utils.BanglaUtils
import com.rokib3101.msfinance.data.local.TransactionEntity
import com.rokib3101.msfinance.data.local.TransactionType
import com.rokib3101.msfinance.ui.viewmodels.AssetViewModel
import com.rokib3101.msfinance.ui.viewmodels.FinanceViewModel
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CashCounterScreen(
    financeViewModel: FinanceViewModel,
    assetViewModel: AssetViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val notes = remember { listOf(1000, 500, 200, 100, 50, 20, 10, 5, 2, 1) }
    val counts = remember { mutableStateMapOf<Int, Int>().apply { notes.forEach { put(it, 0) } } }

    val totalAmount = notes.sumOf { it * (counts[it] ?: 0) }
    var showSaveDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Cash Counter (BDT)", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        val sb = StringBuilder()
                        sb.appendLine("--- Cash Counter Report ---")
                        notes.forEach { note ->
                            val c = counts[note] ?: 0
                            if (c > 0) {
                                sb.appendLine("৳$note × $c = ৳${note * c}")
                            }
                        }
                        sb.appendLine("---------------------------")
                        sb.appendLine("Total: ৳ $totalAmount")

                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, sb.toString())
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share Cash Summary"))
                    }) {
                        Icon(Icons.Default.Share, contentDescription = "Share")
                    }

                    IconButton(onClick = { showSaveDialog = true }) {
                        Icon(Icons.Default.AccountBalanceWallet, contentDescription = "Save")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                notes.forEach { counts[it] = 0 }
            }) {
                Icon(Icons.Default.Refresh, contentDescription = "Reset")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Total Card Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF2E7D32))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Total Amount", color = Color.White.copy(alpha = 0.8f), fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "৳ ${BanglaUtils.toBangla(totalAmount)}",
                        color = Color.White,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(notes) { note ->
                    Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "৳ $note",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                modifier = Modifier.width(80.dp)
                            )
                            Text("×", fontSize = 18.sp)
                            Spacer(modifier = Modifier.width(16.dp))

                            var inputVal by remember { mutableStateOf("") }
                            OutlinedTextField(
                                value = inputVal,
                                onValueChange = { input ->
                                    inputVal = input
                                    val parsed = BanglaUtils.parseDouble(input).toInt()
                                    counts[note] = parsed
                                },
                                placeholder = { Text("0") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )

                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                "৳ ${note * (counts[note] ?: 0)}",
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF2E7D32)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showSaveDialog) {
        val wallets by financeViewModel.wallets.collectAsState()
        val assets by assetViewModel.assets.collectAsState()

        var targetType by remember { mutableStateOf("Expense") }
        var selectedWalletId by remember { mutableStateOf(wallets.firstOrNull()?.id ?: "") }
        var selectedAssetId by remember { mutableStateOf(assets.firstOrNull()?.id ?: "NEW") }
        var newAssetName by remember { mutableStateOf("Cash Count") }

        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("Save Cash Count") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Total Cash Count: ৳ $totalAmount", fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))

                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = targetType == "Expense",
                            onClick = { targetType = "Expense" },
                            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 3)
                        ) {
                            Text("Expense")
                        }
                        SegmentedButton(
                            selected = targetType == "Income",
                            onClick = { targetType = "Income" },
                            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 3)
                        ) {
                            Text("Income")
                        }
                        SegmentedButton(
                            selected = targetType == "Asset",
                            onClick = { targetType = "Asset" },
                            shape = SegmentedButtonDefaults.itemShape(index = 2, count = 3)
                        ) {
                            Text("Asset")
                        }
                    }

                    if (targetType == "Asset") {
                        var assetExpanded by remember { mutableStateOf(false) }
                        val currentAssetLabel = if (selectedAssetId == "NEW") "+ Create New Asset" else assets.find { it.id == selectedAssetId }?.let { "${it.name} (৳${it.amount.toInt()})" } ?: "+ Create New Asset"

                        ExposedDropdownMenuBox(
                            expanded = assetExpanded,
                            onExpandedChange = { assetExpanded = !assetExpanded }
                        ) {
                            OutlinedTextField(
                                value = currentAssetLabel,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Select Asset") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = assetExpanded) },
                                modifier = Modifier.menuAnchor().fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = assetExpanded,
                                onDismissRequest = { assetExpanded = false }
                            ) {
                                assets.forEach { asset ->
                                    DropdownMenuItem(
                                        text = { Text("${asset.name} (৳${asset.amount.toInt()})") },
                                        onClick = {
                                            selectedAssetId = asset.id
                                            assetExpanded = false
                                        }
                                    )
                                }
                                DropdownMenuItem(
                                    text = { Text("+ Create New Asset") },
                                    onClick = {
                                        selectedAssetId = "NEW"
                                        assetExpanded = false
                                    }
                                )
                            }
                        }

                        if (selectedAssetId == "NEW" || assets.isEmpty()) {
                            OutlinedTextField(
                                value = newAssetName,
                                onValueChange = { newAssetName = it },
                                label = { Text("New Asset Name") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    } else {
                        var walletExpanded by remember { mutableStateOf(false) }
                        val currentWalletName = wallets.find { it.id == selectedWalletId }?.name ?: ""

                        ExposedDropdownMenuBox(
                            expanded = walletExpanded,
                            onExpandedChange = { walletExpanded = !walletExpanded }
                        ) {
                            OutlinedTextField(
                                value = currentWalletName,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Select Wallet") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = walletExpanded) },
                                modifier = Modifier.menuAnchor().fillMaxWidth()
                            )
                            ExposedDropdownMenu(
                                expanded = walletExpanded,
                                onDismissRequest = { walletExpanded = false }
                            ) {
                                wallets.forEach { wallet ->
                                    DropdownMenuItem(
                                        text = { Text(wallet.name) },
                                        onClick = {
                                            selectedWalletId = wallet.id
                                            walletExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (totalAmount > 0) {
                        if (targetType == "Asset") {
                            if (selectedAssetId == "NEW" || assets.isEmpty()) {
                                assetViewModel.addAsset(newAssetName.ifBlank { "Cash Count" }, totalAmount.toDouble())
                                Toast.makeText(context, "New Asset created!", Toast.LENGTH_SHORT).show()
                            } else {
                                val asset = assets.find { it.id == selectedAssetId }
                                if (asset != null) {
                                    assetViewModel.updateAsset(asset.id, asset.name, asset.amount + totalAmount)
                                    Toast.makeText(context, "Asset updated successfully!", Toast.LENGTH_SHORT).show()
                                }
                            }
                        } else {
                            if (selectedWalletId.isNotBlank()) {
                                val txType = if (targetType == "Income") TransactionType.INCOME else TransactionType.EXPENSE
                                val tx = TransactionEntity(
                                    amount = totalAmount.toDouble(),
                                    category = "Others",
                                    type = txType,
                                    walletId = selectedWalletId,
                                    note = "Cash Counter Total"
                                )
                                financeViewModel.addTransaction(tx)
                                Toast.makeText(context, "Saved as $targetType!", Toast.LENGTH_SHORT).show()
                            }
                        }
                        showSaveDialog = false
                    }
                }) {
                    Text("Confirm")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
