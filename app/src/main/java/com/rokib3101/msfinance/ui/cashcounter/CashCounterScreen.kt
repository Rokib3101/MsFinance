package com.rokib3101.msfinance.ui.cashcounter

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rokib3101.msfinance.core.format.Bangla
import com.rokib3101.msfinance.core.format.Money
import com.rokib3101.msfinance.ui.components.AppTopBar
import com.rokib3101.msfinance.ui.components.CollectMessages
import com.rokib3101.msfinance.ui.components.DropdownField
import com.rokib3101.msfinance.ui.components.FormDialog
import com.rokib3101.msfinance.ui.components.GradientCard
import com.rokib3101.msfinance.ui.viewmodel.AssetViewModel
import androidx.compose.ui.graphics.Color

private val Denominations = listOf(1000, 500, 200, 100, 50, 20, 10, 5, 2, 1)

@Composable
fun CashCounterScreen(assets: AssetViewModel, onBack: () -> Unit) {
    CollectMessages(assets.messages)
    val savedAssets by assets.assets.collectAsStateWithLifecycle()
    val counts = remember { mutableStateMapOf<Int, Int>() }
    val total = Denominations.sumOf { it.toLong() * (counts[it] ?: 0) }.toDouble()
    val noteCount = Denominations.sumOf { counts[it] ?: 0 }
    var showSave by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            AppTopBar("Cash Counter", onBack = onBack) {
                IconButton(onClick = { counts.clear() }) {
                    Icon(Icons.Default.Refresh, contentDescription = "Reset")
                }
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
            Spacer(Modifier.height(8.dp))
            GradientCard {
                Column {
                    Text("Total Cash", color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp)
                    Text(Money.format(total), color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "${Bangla.digits(noteCount.toString())} notes / coins",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 12.sp
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(Denominations, key = { it }) { value ->
                    val count = counts[value] ?: 0
                    Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "${Money.SYMBOL} ${Bangla.digits(value.toString())}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                modifier = Modifier.width(84.dp)
                            )
                            IconButton(onClick = { if (count > 0) counts[value] = count - 1 }) {
                                Icon(Icons.Default.Remove, contentDescription = "Less")
                            }
                            OutlinedTextField(
                                value = if (count == 0) "" else count.toString(),
                                onValueChange = { text ->
                                    val n = text.filter { it.isDigit() }.take(6).toIntOrNull() ?: 0
                                    counts[value] = n
                                },
                                placeholder = { Text("0", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyLarge.copy(textAlign = TextAlign.Center),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.width(88.dp)
                            )
                            IconButton(onClick = { counts[value] = count + 1 }) {
                                Icon(Icons.Default.Add, contentDescription = "More")
                            }
                            Spacer(Modifier.weight(1f))
                            Text(
                                Bangla.number(value.toDouble() * count),
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = { showSave = true },
                enabled = total > 0,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) { Text("Save to Assets", fontWeight = FontWeight.Bold) }
            Spacer(Modifier.height(12.dp))
        }
    }

    if (showSave) {
        SaveToAssetsDialog(
            total = total,
            existing = savedAssets.map { it.id to it.name },
            onDismiss = { showSave = false },
            onSaveNew = { name -> assets.add(name, total); showSave = false; counts.clear() },
            onAddToExisting = { id -> assets.adjust(id, total); showSave = false; counts.clear() }
        )
    }
}

@Composable
private fun SaveToAssetsDialog(
    total: Double,
    existing: List<Pair<String, String>>,
    onDismiss: () -> Unit,
    onSaveNew: (String) -> Unit,
    onAddToExisting: (String) -> Unit
) {
    var addToExisting by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("Cash in Hand") }
    var selected by remember { mutableStateOf(existing.firstOrNull()) }

    FormDialog(
        title = "Save ${Money.format(total)}",
        confirmLabel = if (addToExisting) "Add" else "Save",
        confirmEnabled = if (addToExisting) selected != null else name.isNotBlank(),
        onConfirm = {
            if (addToExisting) selected?.let { onAddToExisting(it.first) } else onSaveNew(name.trim())
        },
        onDismiss = onDismiss
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { addToExisting = false }, enabled = addToExisting) { Text("New asset") }
            OutlinedButton(onClick = { addToExisting = true }, enabled = !addToExisting && existing.isNotEmpty()) { Text("Add to existing") }
        }
        if (addToExisting) {
            DropdownField(
                label = "Asset",
                selectedText = selected?.second.orEmpty(),
                items = existing,
                itemText = { it.second },
                onSelected = { selected = it }
            )
        } else {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Asset name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
