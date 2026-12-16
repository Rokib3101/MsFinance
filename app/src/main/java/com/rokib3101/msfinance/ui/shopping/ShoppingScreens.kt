package com.rokib3101.msfinance.ui.shopping

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rokib3101.msfinance.core.format.Bangla
import com.rokib3101.msfinance.core.format.Money
import com.rokib3101.msfinance.core.math.ExpressionParser
import com.rokib3101.msfinance.data.model.MarketItem
import com.rokib3101.msfinance.data.model.MarketList
import com.rokib3101.msfinance.data.model.Transaction
import com.rokib3101.msfinance.data.model.TransactionType
import com.rokib3101.msfinance.ui.components.AmountField
import com.rokib3101.msfinance.ui.components.AppTopBar
import com.rokib3101.msfinance.ui.components.CollectMessages
import com.rokib3101.msfinance.ui.components.ConfirmDialog
import com.rokib3101.msfinance.ui.components.DropdownField
import com.rokib3101.msfinance.ui.components.EmptyState
import com.rokib3101.msfinance.ui.components.FormDialog
import com.rokib3101.msfinance.ui.components.NameDialog
import com.rokib3101.msfinance.ui.theme.ExpenseRed
import com.rokib3101.msfinance.ui.theme.IncomeGreen
import com.rokib3101.msfinance.ui.viewmodel.FinanceViewModel
import com.rokib3101.msfinance.ui.viewmodel.ShoppingViewModel

@Composable
fun ShoppingListsScreen(viewModel: ShoppingViewModel, onBack: () -> Unit, onOpen: (String) -> Unit) {
    CollectMessages(viewModel.messages)
    val lists by viewModel.marketLists.collectAsStateWithLifecycle()
    val allItems by viewModel.marketItems.collectAsStateWithLifecycle()
    var showCreate by remember { mutableStateOf(false) }
    var renameTarget by remember { mutableStateOf<MarketList?>(null) }
    var deleteTarget by remember { mutableStateOf<MarketList?>(null) }

    Scaffold(
        topBar = { AppTopBar("Shopping List", onBack = onBack) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showCreate = true }) {
                Icon(Icons.Default.Add, contentDescription = "New list")
            }
        }
    ) { padding ->
        if (lists.isEmpty()) {
            EmptyState("No shopping lists yet.\nTap + to create one.", Modifier.padding(padding))
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(lists, key = { it.id }) { list ->
                    val listItems = allItems.filter { it.listId == list.id }
                    val bought = listItems.count { it.isBought }
                    Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().clickable { onOpen(list.id) }) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, top = 6.dp, bottom = 6.dp, end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(list.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text(
                                    "${Bangla.digits(bought.toString())} of ${Bangla.digits(listItems.size.toString())} bought",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { renameTarget = list }) { Icon(Icons.Default.Edit, contentDescription = "Rename") }
                            IconButton(onClick = { deleteTarget = list }) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = ExpenseRed.copy(alpha = 0.7f))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreate) {
        NameDialog(
            title = "New Shopping List",
            label = "Title (e.g. Weekly bazaar)",
            confirmLabel = "Create",
            onConfirm = { title -> viewModel.createMarketList(title) { onOpen(it.id) }; showCreate = false },
            onDismiss = { showCreate = false }
        )
    }
    renameTarget?.let { list ->
        NameDialog(
            title = "Rename",
            label = "Title",
            initial = list.title,
            onConfirm = { viewModel.renameMarketList(list.id, it); renameTarget = null },
            onDismiss = { renameTarget = null }
        )
    }
    deleteTarget?.let { list ->
        ConfirmDialog(
            title = "Delete \"${list.title}\"?",
            message = "All items in this list will be deleted.",
            confirmLabel = "Delete",
            onConfirm = { viewModel.deleteMarketList(list.id); deleteTarget = null },
            onDismiss = { deleteTarget = null }
        )
    }
}

@Composable
fun ShoppingDetailScreen(
    viewModel: ShoppingViewModel,
    finance: FinanceViewModel,
    listId: String,
    onBack: () -> Unit
) {
    CollectMessages(viewModel.messages)
    CollectMessages(finance.messages)
    val lists by viewModel.marketLists.collectAsStateWithLifecycle()
    val allItems by viewModel.marketItems.collectAsStateWithLifecycle()
    val wallets by finance.wallets.collectAsStateWithLifecycle()
    val list = lists.firstOrNull { it.id == listId }
    LaunchedEffect(list == null) { if (list == null) onBack() }

    val listItems = remember(allItems, listId) { allItems.filter { it.listId == listId } }
    val estimated = listItems.sumOf { it.total }
    val spent = listItems.filter { it.isBought }.sumOf { it.boughtTotal }

    var showAdd by remember { mutableStateOf(false) }
    var editTarget by remember { mutableStateOf<MarketItem?>(null) }
    var deleteTarget by remember { mutableStateOf<MarketItem?>(null) }
    var showConvert by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            AppTopBar(list?.title.orEmpty(), onBack = onBack) {
                IconButton(onClick = { showConvert = true }, enabled = spent > 0) {
                    Icon(Icons.Default.Payments, contentDescription = "Record as expense")
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAdd = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add item")
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            ) {
                Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("Estimated", fontSize = 12.sp)
                        Text(Money.format(estimated), fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Spent so far", fontSize = 12.sp)
                        Text(Money.format(spent), fontWeight = FontWeight.Bold, fontSize = 18.sp, color = IncomeGreen)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))

            if (listItems.isEmpty()) {
                EmptyState("This list is empty.\nTap + to add items.")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                    items(listItems, key = { it.id }) { item ->
                        Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(end = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(checked = item.isBought, onCheckedChange = { viewModel.saveMarketItem(item.copy(isBought = it)) })
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        item.name,
                                        fontWeight = FontWeight.Bold,
                                        textDecoration = if (item.isBought) TextDecoration.LineThrough else null
                                    )
                                    Text(
                                        "${Bangla.digits(Money.plain(item.quantity))} ${item.unit} × ${Money.format(if (item.isBought) item.effectiveBoughtPrice else item.unitPrice)}",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    Money.format(if (item.isBought) item.boughtTotal else item.total),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                IconButton(onClick = { editTarget = item }) { Icon(Icons.Default.Edit, contentDescription = "Edit") }
                                IconButton(onClick = { deleteTarget = item }) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = ExpenseRed.copy(alpha = 0.7f))
                                }
                            }
                        }
                    }
                    item { Spacer(Modifier.height(80.dp)) }
                }
            }
        }
    }

    if (showAdd) {
        MarketItemDialog(
            title = "Add Item",
            initial = null,
            onDismiss = { showAdd = false },
            onConfirm = { name, qty, unit, price, actual ->
                viewModel.saveMarketItem(MarketItem(listId = listId, name = name, quantity = qty, unit = unit, unitPrice = price, boughtPrice = actual))
                showAdd = false
            }
        )
    }
    editTarget?.let { item ->
        MarketItemDialog(
            title = "Edit Item",
            initial = item,
            onDismiss = { editTarget = null },
            onConfirm = { name, qty, unit, price, actual ->
                viewModel.saveMarketItem(item.copy(name = name, quantity = qty, unit = unit, unitPrice = price, boughtPrice = actual))
                editTarget = null
            }
        )
    }
    deleteTarget?.let { item ->
        ConfirmDialog(
            title = "Delete \"${item.name}\"?",
            message = "This item will be removed from the list.",
            confirmLabel = "Delete",
            onConfirm = { viewModel.deleteMarketItem(item.id); deleteTarget = null },
            onDismiss = { deleteTarget = null }
        )
    }
    if (showConvert) {
        val categories by finance.categories.collectAsStateWithLifecycle()
        val expenseNames = categories.filter { it.type == TransactionType.EXPENSE }.map { it.name }
        var walletId by remember { mutableStateOf(wallets.firstOrNull()?.id) }
        var category by remember { mutableStateOf(expenseNames.firstOrNull { it == "Food" } ?: expenseNames.firstOrNull() ?: "Food") }
        FormDialog(
            title = "Record ${Money.format(spent)} as expense",
            confirmLabel = "Record",
            confirmEnabled = walletId != null,
            onConfirm = {
                walletId?.let { id ->
                    finance.addTransaction(
                        Transaction(
                            amount = spent,
                            category = category,
                            type = TransactionType.EXPENSE,
                            walletId = id,
                            note = list?.title.orEmpty()
                        )
                    )
                }
                showConvert = false
            },
            onDismiss = { showConvert = false }
        ) {
            Text("Adds one expense for the items you've ticked as bought.", fontSize = 13.sp)
            DropdownField(
                label = "Wallet",
                selectedText = wallets.firstOrNull { it.id == walletId }?.name.orEmpty(),
                items = wallets,
                itemText = { it.name },
                onSelected = { walletId = it.id }
            )
            DropdownField(
                label = "Category",
                selectedText = category,
                items = expenseNames,
                itemText = { it },
                onSelected = { category = it }
            )
        }
    }
}

@Composable
private fun MarketItemDialog(
    title: String,
    initial: MarketItem?,
    onDismiss: () -> Unit,
    onConfirm: (name: String, quantity: Double, unit: String, unitPrice: Double, boughtPrice: Double) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name.orEmpty()) }
    var quantity by remember { mutableStateOf(initial?.let { Money.plain(it.quantity) } ?: "1") }
    var unit by remember { mutableStateOf(initial?.unit ?: "kg") }
    var price by remember { mutableStateOf(initial?.let { Money.plain(it.unitPrice) }.orEmpty()) }
    var actual by remember { mutableStateOf(initial?.takeIf { it.boughtPrice > 0 }?.let { Money.plain(it.boughtPrice) }.orEmpty()) }

    val qty = ExpressionParser.evaluate(quantity)
    val unitPrice = ExpressionParser.evaluate(price)
    val actualPrice = ExpressionParser.evaluate(actual)
    FormDialog(
        title = title,
        confirmEnabled = name.isNotBlank() && qty != null && qty > 0 && unitPrice != null && unitPrice >= 0 && actualPrice != null && actualPrice >= 0,
        onConfirm = { onConfirm(name.trim(), qty ?: 1.0, unit.trim(), unitPrice ?: 0.0, actualPrice ?: 0.0) },
        onDismiss = onDismiss
    ) {
        OutlinedTextField(name, { name = it }, label = { Text("Item name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AmountField(quantity, { quantity = it }, label = "Quantity", showCurrencyPrefix = false, modifier = Modifier.weight(1f))
            OutlinedTextField(unit, { unit = it }, label = { Text("Unit") }, singleLine = true, modifier = Modifier.weight(1f))
        }
        AmountField(price, { price = it }, label = "Price per unit (estimate)")
        AmountField(actual, { actual = it }, label = "Actual price per unit (optional)")
    }
}
