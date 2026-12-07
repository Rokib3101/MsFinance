package com.rokib3101.msfinance.ui.screens.shopping

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rokib3101.msfinance.core.utils.BanglaUtils
import com.rokib3101.msfinance.core.utils.MathEvaluator
import com.rokib3101.msfinance.data.local.TransactionEntity
import com.rokib3101.msfinance.data.local.TransactionType
import com.rokib3101.msfinance.data.repository.FinanceRepository
import com.rokib3101.msfinance.ui.viewmodels.ShoppingViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarketDetailScreen(
    listId: String,
    listTitle: String,
    viewModel: ShoppingViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val financeRepo = remember { FinanceRepository(context) }

    val items by viewModel.getMarketItemsFlow(listId).collectAsState(initial = emptyList())
    var showAddItemDialog by remember { mutableStateOf(false) }
    var showConvertDialog by remember { mutableStateOf(false) }
    var editItemTarget by remember { mutableStateOf<com.rokib3101.msfinance.data.local.MarketItemEntity?>(null) }

    val budgetPrice = remember(items) { items.sumOf { it.total } }
    val boughtPrice = remember(items) { items.filter { it.isBought }.sumOf { it.boughtTotal } }
    val remainingPrice = remember(budgetPrice, boughtPrice) { budgetPrice - boughtPrice }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(listTitle, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            if (boughtPrice <= 0) {
                                Toast.makeText(context, "No bought items to convert!", Toast.LENGTH_SHORT).show()
                            } else {
                                showConvertDialog = true
                            }
                        }
                    ) {
                        Icon(Icons.Default.AccountBalanceWallet, contentDescription = "Convert to Expense")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddItemDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add Item")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Budget, Remaining, and Bought Price Summary Card
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.Start) {
                        Text("Budget Price", color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f), fontSize = 11.sp)
                        Text(
                            "৳${BanglaUtils.toBangla(budgetPrice.toInt())}",
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Remaining", color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f), fontSize = 11.sp)
                        Text(
                            "৳${BanglaUtils.toBangla(remainingPrice.toInt())}",
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Bought Price", color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f), fontSize = 11.sp)
                        Text(
                            "৳${BanglaUtils.toBangla(boughtPrice.toInt())}",
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            if (items.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No market items. Click + to add items.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(items) { item ->
                        Card(
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { editItemTarget = item }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = item.isBought,
                                    onCheckedChange = { isChecked ->
                                        val newBoughtPrice = if (isChecked && item.boughtPrice == 0.0) item.unitPrice else item.boughtPrice
                                        viewModel.updateMarketItem(item.copy(isBought = isChecked, boughtPrice = newBoughtPrice))
                                    },
                                    modifier = Modifier.size(36.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = item.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    textDecoration = if (item.isBought) TextDecoration.LineThrough else TextDecoration.None,
                                    color = if (item.isBought) Color.Gray else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(3f)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${MathEvaluator.formatNumber(item.quantity)} ${item.unit}",
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(2f)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "৳${MathEvaluator.formatNumber(if (item.isBought && item.boughtPrice > 0) item.boughtPrice else item.unitPrice)}",
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(2f)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "৳${BanglaUtils.toBangla((if (item.isBought) item.boughtTotal else item.total).toInt())}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(2.5f)
                                )
                                IconButton(
                                    onClick = { viewModel.deleteMarketItem(item.id) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        Icons.Default.DeleteOutline,
                                        contentDescription = "Delete",
                                        tint = Color.Red.copy(alpha = 0.7f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showConvertDialog) {
        val wallets by financeRepo.walletsFlow.collectAsState(initial = emptyList())
        var selectedWalletId by remember(wallets) { mutableStateOf(wallets.firstOrNull()?.id ?: "cash") }

        AlertDialog(
            onDismissRequest = { showConvertDialog = false },
            title = { Text("Convert to Finance Expense") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("List: $listTitle")
                    Text("Bought Amount: ৳${boughtPrice.toInt()}", fontWeight = FontWeight.Bold, color = Color.Red, fontSize = 18.sp)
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
                            wallets.forEach { w ->
                                DropdownMenuItem(
                                    text = { Text(w.name) },
                                    onClick = {
                                        selectedWalletId = w.id
                                        walletExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (boughtPrice > 0 && selectedWalletId.isNotBlank()) {
                        coroutineScope.launch {
                            val tx = TransactionEntity(
                                amount = boughtPrice,
                                category = "Food",
                                type = TransactionType.EXPENSE,
                                walletId = selectedWalletId,
                                note = "Shopping: $listTitle"
                            )
                            financeRepo.addTransaction(tx)
                            showConvertDialog = false
                            Toast.makeText(context, "Successfully added as Finance Expense!", Toast.LENGTH_SHORT).show()
                        }
                    }
                }) {
                    Text("Confirm")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConvertDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showAddItemDialog) {
        var name by remember { mutableStateOf("") }
        var qty by remember { mutableStateOf("1") }
        var unit by remember { mutableStateOf("kg") }
        var price by remember { mutableStateOf("") }
        var boughtPriceInput by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddItemDialog = false },
            title = { Text("Add Market Item") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Item Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = qty,
                        onValueChange = { qty = it },
                        label = { Text("Quantity") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = unit,
                        onValueChange = { unit = it },
                        label = { Text("Unit (e.g. kg, piece)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = price,
                        onValueChange = { price = it },
                        label = { Text("Budget Unit Price (৳)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = boughtPriceInput,
                        onValueChange = { boughtPriceInput = it },
                        label = { Text("Bought Unit Price (৳) [Optional]") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val parsedQty = MathEvaluator.evaluate(qty) ?: 1.0
                    val parsedPrice = MathEvaluator.evaluate(price) ?: 0.0
                    val parsedBoughtPrice = MathEvaluator.evaluate(boughtPriceInput) ?: 0.0
                    if (name.isNotBlank()) {
                        viewModel.addMarketItem(listId, name.trim(), parsedQty, unit.trim(), parsedPrice, parsedBoughtPrice)
                        showAddItemDialog = false
                    }
                }) {
                    Text("Add")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddItemDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    editItemTarget?.let { item ->
        var name by remember { mutableStateOf(item.name) }
        var qty by remember { mutableStateOf(MathEvaluator.formatNumber(item.quantity)) }
        var unit by remember { mutableStateOf(item.unit) }
        var price by remember { mutableStateOf(MathEvaluator.formatNumber(item.unitPrice)) }
        var boughtPriceInput by remember { mutableStateOf(if (item.boughtPrice > 0) MathEvaluator.formatNumber(item.boughtPrice) else "") }

        AlertDialog(
            onDismissRequest = { editItemTarget = null },
            title = { Text("Edit Market Item") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Item Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = qty,
                        onValueChange = { qty = it },
                        label = { Text("Quantity") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = unit,
                        onValueChange = { unit = it },
                        label = { Text("Unit (e.g. kg, piece)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = price,
                        onValueChange = { price = it },
                        label = { Text("Budget Unit Price (৳)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = boughtPriceInput,
                        onValueChange = { boughtPriceInput = it },
                        label = { Text("Bought Unit Price (৳)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val parsedQty = MathEvaluator.evaluate(qty) ?: 1.0
                    val parsedPrice = MathEvaluator.evaluate(price) ?: 0.0
                    val parsedBoughtPrice = MathEvaluator.evaluate(boughtPriceInput) ?: 0.0
                    if (name.isNotBlank()) {
                        viewModel.updateMarketItem(
                            item.copy(
                                name = name.trim(),
                                quantity = parsedQty,
                                unit = unit.trim(),
                                unitPrice = parsedPrice,
                                boughtPrice = parsedBoughtPrice
                            )
                        )
                        editItemTarget = null
                    }
                }) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { editItemTarget = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}
