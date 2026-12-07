package com.rokib3101.msfinance.ui.screens.comparator

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rokib3101.msfinance.core.utils.BanglaUtils
import com.rokib3101.msfinance.core.utils.MathEvaluator
import com.rokib3101.msfinance.data.local.ComparatorItemEntity
import com.rokib3101.msfinance.ui.viewmodels.ShoppingViewModel
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnitPriceComparatorDetailScreen(
    listId: String,
    listTitle: String,
    viewModel: ShoppingViewModel,
    onNavigateBack: () -> Unit
) {
    val items by viewModel.getComparatorItemsFlow(listId).collectAsState(initial = emptyList())
    var showAddItemDialog by remember { mutableStateOf(false) }
    var editItemTarget by remember { mutableStateOf<ComparatorItemEntity?>(null) }
    var sortByRankAsc by remember { mutableStateOf(true) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(listTitle, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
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
        ) {
            // Sorting Control Header
            PaddingValues(12.dp).let {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Sort by savings rank:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    TextButton(
                        onClick = { sortByRankAsc = !sortByRankAsc },
                        colors = ButtonDefaults.textButtonColors(containerColor = Color(0xFFE3F2FD))
                    ) {
                        Icon(
                            imageVector = if (sortByRankAsc) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (sortByRankAsc) "Low to High (Cheapest First)" else "High to Low (Most Expensive)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            HorizontalDivider()

            if (items.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No items added yet. Click + to add products to compare.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                val sortedItems = remember(items, sortByRankAsc) {
                    val sorted = items.sortedBy { if (it.unitPrice > 0) it.unitPrice else Double.MAX_VALUE }
                    if (sortByRankAsc) sorted else sorted.reversed()
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    itemsIndexed(sortedItems) { index, item ->
                        val rank = if (sortByRankAsc) index + 1 else sortedItems.size - index
                        val isBestDeal = (if (sortByRankAsc) index == 0 else index == sortedItems.size - 1) && item.unitPrice > 0 && sortedItems.size > 1

                        Card(
                            shape = RoundedCornerShape(8.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isBestDeal) Color(0xFFE8F5E9) else MaterialTheme.colorScheme.surface
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { editItemTarget = item }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(3f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        color = if (isBestDeal) Color(0xFF2E7D32) else MaterialTheme.colorScheme.surfaceVariant,
                                        shape = RoundedCornerShape(4.dp)
                                    ) {
                                        Text(
                                            text = "$rank",
                                            color = if (isBestDeal) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = item.name,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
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
                                    text = "৳${BanglaUtils.toBangla(item.totalPrice.toInt())}",
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(2f)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "৳${BanglaUtils.toBangla(String.format(Locale.US, "%.2f", item.unitPrice))}",
                                    fontWeight = FontWeight.Bold,
                                    color = if (isBestDeal) Color(0xFF2E7D32) else MaterialTheme.colorScheme.primary,
                                    fontSize = 15.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(2.5f)
                                )
                                IconButton(
                                    onClick = { viewModel.deleteComparatorItem(item.id) },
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

            // Footer Tip
            Surface(
                color = Color(0xFFE3F2FD),
                shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Tip: Tap an item to edit, long press to delete. The item with the lowest unit price is ranked #1 (best value).",
                    fontSize = 12.sp,
                    color = Color(0xFF0D47A1),
                    modifier = Modifier.padding(16.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }
    }

    if (showAddItemDialog) {
        var name by remember { mutableStateOf("") }
        var qty by remember { mutableStateOf("") }
        var unit by remember { mutableStateOf("kg") }
        var price by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddItemDialog = false },
            title = { Text("Add Item for Comparison") },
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
                        label = { Text("Unit (e.g. kg, liter, piece)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = price,
                        onValueChange = { price = it },
                        label = { Text("Total Price (৳)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val parsedQty = MathEvaluator.evaluate(qty) ?: 0.0
                    val parsedPrice = MathEvaluator.evaluate(price) ?: 0.0
                    if (name.isNotBlank() && parsedQty > 0 && parsedPrice >= 0) {
                        viewModel.addComparatorItem(listId, name.trim(), parsedQty, unit.trim(), parsedPrice)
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
        var price by remember { mutableStateOf(MathEvaluator.formatNumber(item.totalPrice)) }

        AlertDialog(
            onDismissRequest = { editItemTarget = null },
            title = { Text("Edit Comparison Item") },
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
                        label = { Text("Unit (e.g. kg, liter, piece)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = price,
                        onValueChange = { price = it },
                        label = { Text("Total Price (৳)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val parsedQty = MathEvaluator.evaluate(qty) ?: 0.0
                    val parsedPrice = MathEvaluator.evaluate(price) ?: 0.0
                    if (name.isNotBlank() && parsedQty > 0 && parsedPrice >= 0) {
                        viewModel.updateComparatorItem(
                            item.copy(
                                name = name.trim(),
                                quantity = parsedQty,
                                unit = unit.trim(),
                                totalPrice = parsedPrice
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
