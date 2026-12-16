package com.rokib3101.msfinance.ui.comparator

import androidx.compose.foundation.clickable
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
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rokib3101.msfinance.core.format.Bangla
import com.rokib3101.msfinance.core.format.Money
import com.rokib3101.msfinance.core.math.ExpressionParser
import com.rokib3101.msfinance.data.model.ComparatorItem
import com.rokib3101.msfinance.data.model.ComparatorList
import com.rokib3101.msfinance.ui.components.AmountField
import com.rokib3101.msfinance.ui.components.AppTopBar
import com.rokib3101.msfinance.ui.components.CollectMessages
import com.rokib3101.msfinance.ui.components.ConfirmDialog
import com.rokib3101.msfinance.ui.components.EmptyState
import com.rokib3101.msfinance.ui.components.FormDialog
import com.rokib3101.msfinance.ui.components.NameDialog
import com.rokib3101.msfinance.ui.components.Pill
import com.rokib3101.msfinance.ui.theme.ExpenseRed
import com.rokib3101.msfinance.ui.theme.IncomeGreen
import com.rokib3101.msfinance.ui.viewmodel.ShoppingViewModel

@Composable
fun ComparatorListsScreen(
    viewModel: ShoppingViewModel,
    onBack: () -> Unit,
    onOpen: (String) -> Unit
) {
    CollectMessages(viewModel.messages)
    val lists by viewModel.comparatorLists.collectAsStateWithLifecycle()
    var showCreate by remember { mutableStateOf(false) }
    var renameTarget by remember { mutableStateOf<ComparatorList?>(null) }
    var deleteTarget by remember { mutableStateOf<ComparatorList?>(null) }

    Scaffold(
        topBar = { AppTopBar("Price Comparator", onBack = onBack) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showCreate = true }) {
                Icon(Icons.Default.Add, contentDescription = "New comparison")
            }
        }
    ) { padding ->
        if (lists.isEmpty()) {
            EmptyState("No comparisons yet.\nTap + to compare unit prices.", Modifier.padding(padding))
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(lists, key = { it.id }) { list ->
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().clickable { onOpen(list.id) }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, top = 6.dp, bottom = 6.dp, end = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(list.title, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.weight(1f))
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
            title = "New Comparison",
            label = "Title (e.g. Rice 5kg)",
            confirmLabel = "Create",
            onConfirm = { title -> viewModel.createComparatorList(title) { onOpen(it.id) }; showCreate = false },
            onDismiss = { showCreate = false }
        )
    }
    renameTarget?.let { list ->
        NameDialog(
            title = "Rename",
            label = "Title",
            initial = list.title,
            onConfirm = { viewModel.renameComparatorList(list.id, it); renameTarget = null },
            onDismiss = { renameTarget = null }
        )
    }
    deleteTarget?.let { list ->
        ConfirmDialog(
            title = "Delete \"${list.title}\"?",
            message = "All items in this comparison will be deleted.",
            confirmLabel = "Delete",
            onConfirm = { viewModel.deleteComparatorList(list.id); deleteTarget = null },
            onDismiss = { deleteTarget = null }
        )
    }
}

@Composable
fun ComparatorDetailScreen(viewModel: ShoppingViewModel, listId: String, onBack: () -> Unit) {
    CollectMessages(viewModel.messages)
    val lists by viewModel.comparatorLists.collectAsStateWithLifecycle()
    val allItems by viewModel.comparatorItems.collectAsStateWithLifecycle()
    val list = lists.firstOrNull { it.id == listId }

    // The list was deleted (e.g. restored over); leave instead of showing an empty page.
    LaunchedEffect(list == null) { if (list == null) onBack() }

    val listItems = remember(allItems, listId) { allItems.filter { it.listId == listId } }
    // Items are only comparable when they share a unit, so find the cheapest within each unit.
    val bestPerUnit = remember(listItems) {
        listItems.filter { it.quantity > 0 && it.totalPrice > 0 }
            .groupBy { it.unit.trim().lowercase() }
            .mapValues { (_, group) -> group.minOf { it.unitPrice } }
    }
    val sorted = remember(listItems) { listItems.sortedWith(compareBy({ it.unit.trim().lowercase() }, { it.unitPrice })) }

    var editTarget by remember { mutableStateOf<ComparatorItem?>(null) }
    var showAdd by remember { mutableStateOf(false) }
    var deleteTarget by remember { mutableStateOf<ComparatorItem?>(null) }

    Scaffold(
        topBar = { AppTopBar(list?.title.orEmpty(), onBack = onBack) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAdd = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add item")
            }
        }
    ) { padding ->
        if (sorted.isEmpty()) {
            EmptyState("Add two or more items to see which is cheapest per unit.", Modifier.padding(padding))
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(sorted, key = { it.id }) { item ->
                    val best = bestPerUnit[item.unit.trim().lowercase()]
                    val isBest = best != null && item.unitPrice > 0 && item.unitPrice <= best && sorted.count { it.unit.trim().equals(item.unit.trim(), true) } > 1
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isBest) IncomeGreen.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceContainerHighest
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(item.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    if (isBest) Pill("Best value", IncomeGreen)
                                }
                                Text(
                                    "${Bangla.digits(Money.plain(item.quantity))} ${item.unit} for ${Money.format(item.totalPrice)}",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    "${Money.format(item.unitPrice)} per ${item.unit.ifBlank { "unit" }}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = if (isBest) IncomeGreen else MaterialTheme.colorScheme.primary
                                )
                            }
                            IconButton(onClick = { editTarget = item }) { Icon(Icons.Default.Edit, contentDescription = "Edit") }
                            IconButton(onClick = { deleteTarget = item }) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = ExpenseRed.copy(alpha = 0.7f))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAdd) {
        ComparatorItemDialog(
            title = "Add Item",
            initial = null,
            onDismiss = { showAdd = false },
            onConfirm = { name, qty, unit, price ->
                viewModel.saveComparatorItem(ComparatorItem(listId = listId, name = name, quantity = qty, unit = unit, totalPrice = price))
                showAdd = false
            }
        )
    }
    editTarget?.let { item ->
        ComparatorItemDialog(
            title = "Edit Item",
            initial = item,
            onDismiss = { editTarget = null },
            onConfirm = { name, qty, unit, price ->
                viewModel.saveComparatorItem(item.copy(name = name, quantity = qty, unit = unit, totalPrice = price))
                editTarget = null
            }
        )
    }
    deleteTarget?.let { item ->
        ConfirmDialog(
            title = "Delete \"${item.name}\"?",
            message = "This item will be removed from the comparison.",
            confirmLabel = "Delete",
            onConfirm = { viewModel.deleteComparatorItem(item.id); deleteTarget = null },
            onDismiss = { deleteTarget = null }
        )
    }
}

@Composable
private fun ComparatorItemDialog(
    title: String,
    initial: ComparatorItem?,
    onDismiss: () -> Unit,
    onConfirm: (name: String, quantity: Double, unit: String, totalPrice: Double) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name.orEmpty()) }
    var quantity by remember { mutableStateOf(initial?.let { Money.plain(it.quantity) }.orEmpty()) }
    var unit by remember { mutableStateOf(initial?.unit ?: "kg") }
    var price by remember { mutableStateOf(initial?.let { Money.plain(it.totalPrice) }.orEmpty()) }

    val qty = ExpressionParser.evaluate(quantity)
    val total = ExpressionParser.evaluate(price)
    FormDialog(
        title = title,
        confirmEnabled = name.isNotBlank() && qty != null && qty > 0 && total != null && total > 0,
        onConfirm = { onConfirm(name.trim(), qty ?: 0.0, unit.trim(), total ?: 0.0) },
        onDismiss = onDismiss
    ) {
        OutlinedTextField(name, { name = it }, label = { Text("Name / brand") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AmountField(quantity, { quantity = it }, label = "Quantity", showCurrencyPrefix = false, modifier = Modifier.weight(1f))
            OutlinedTextField(unit, { unit = it }, label = { Text("Unit") }, singleLine = true, modifier = Modifier.weight(1f))
        }
        AmountField(price, { price = it }, label = "Total price")
    }
}
