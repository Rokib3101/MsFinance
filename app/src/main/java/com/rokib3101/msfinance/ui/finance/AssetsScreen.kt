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
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rokib3101.msfinance.core.format.Money
import com.rokib3101.msfinance.core.math.ExpressionParser
import com.rokib3101.msfinance.data.model.Asset
import com.rokib3101.msfinance.ui.components.AmountField
import com.rokib3101.msfinance.ui.components.AppTopBar
import com.rokib3101.msfinance.ui.components.CollectMessages
import com.rokib3101.msfinance.ui.components.ConfirmDialog
import com.rokib3101.msfinance.ui.components.EmptyState
import com.rokib3101.msfinance.ui.components.FormDialog
import com.rokib3101.msfinance.ui.theme.ExpenseRed
import com.rokib3101.msfinance.ui.theme.IncomeGreen
import com.rokib3101.msfinance.ui.theme.TransferBlue
import com.rokib3101.msfinance.ui.viewmodel.AssetViewModel
import kotlin.math.abs

@Composable
fun AssetsScreen(viewModel: AssetViewModel, onBack: () -> Unit) {
    CollectMessages(viewModel.messages)
    val assets by viewModel.assets.collectAsStateWithLifecycle()
    val netWorth by viewModel.netWorth.collectAsStateWithLifecycle()
    val totalAssets by viewModel.totalAssets.collectAsStateWithLifecycle()
    val totalLiabilities by viewModel.totalLiabilities.collectAsStateWithLifecycle()

    var showAdd by remember { mutableStateOf(false) }
    var editTarget by remember { mutableStateOf<Asset?>(null) }
    var deleteTarget by remember { mutableStateOf<Asset?>(null) }

    Scaffold(
        topBar = { AppTopBar("Assets & Net Worth", onBack = onBack) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAdd = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add asset")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                SummaryCard(
                    label = "Asset",
                    value = Money.format(totalAssets),
                    container = IncomeGreen.copy(alpha = 0.14f),
                    content = IncomeGreen,
                    valueSize = 14f,
                    modifier = Modifier.weight(1f)
                )
                SummaryCard(
                    label = "Net Assets",
                    value = Money.format(netWorth),
                    container = TransferBlue,
                    content = Color.White,
                    valueSize = 16f,
                    modifier = Modifier.weight(1.5f)
                )
                SummaryCard(
                    label = "Liability",
                    value = Money.format(totalLiabilities),
                    container = ExpenseRed.copy(alpha = 0.14f),
                    content = ExpenseRed,
                    valueSize = 14f,
                    modifier = Modifier.weight(1f)
                )
            }

            if (assets.isEmpty()) {
                EmptyState("No assets recorded yet.\nTap + to add one.")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(assets, key = { it.id }) { asset ->
                        Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text(asset.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text(
                                        Money.format(asset.amount),
                                        color = if (asset.amount < 0) ExpenseRed else MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    )
                                }
                                IconButton(onClick = { editTarget = asset }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit")
                                }
                                IconButton(onClick = { deleteTarget = asset }) {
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
        AssetDialog(
            title = "Add Asset",
            initial = null,
            onDismiss = { showAdd = false },
            onConfirm = { name, amount -> viewModel.add(name, amount); showAdd = false }
        )
    }
    editTarget?.let { asset ->
        AssetDialog(
            title = "Edit Asset",
            initial = asset,
            onDismiss = { editTarget = null },
            onConfirm = { name, amount -> viewModel.update(asset.id, name, amount); editTarget = null }
        )
    }
    deleteTarget?.let { asset ->
        ConfirmDialog(
            title = "Delete \"${asset.name}\"?",
            message = "This asset will be removed from your net worth.",
            confirmLabel = "Delete",
            onConfirm = { viewModel.delete(asset.id); deleteTarget = null },
            onDismiss = { deleteTarget = null }
        )
    }
}

@Composable
private fun AssetDialog(
    title: String,
    initial: Asset?,
    onDismiss: () -> Unit,
    onConfirm: (name: String, amount: Double) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name.orEmpty()) }
    var isLiability by remember { mutableStateOf((initial?.amount ?: 0.0) < 0) }
    var amountText by remember { mutableStateOf(initial?.let { Money.plain(abs(it.amount)) }.orEmpty()) }

    val parsed = ExpressionParser.evaluate(amountText)
    // Paying back more than is owed ("637-700") leaves money that is now yours, so it becomes an asset.
    // A plain signed number ("-500") is not a calculation and still means a liability.
    val overpaid = isLiability && (parsed ?: 0.0) < 0 && ExpressionParser.isExpression(amountText)
    FormDialog(
        title = title,
        confirmEnabled = name.isNotBlank() && parsed != null,
        onConfirm = {
            // Otherwise a negative result counts as a liability, whichever chip is selected.
            val value = abs(parsed ?: 0.0)
            val liability = !overpaid && (isLiability || (parsed ?: 0.0) < 0)
            onConfirm(name.trim(), if (liability) -value else value)
        },
        onDismiss = onDismiss
    ) {
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = !isLiability, onClick = { isLiability = false }, label = { Text("Asset") })
            FilterChip(selected = isLiability, onClick = { isLiability = true }, label = { Text("Liability / Debt") })
        }
        AmountField(
            value = amountText,
            onValueChange = { amountText = it },
            label = if (isLiability) "Amount owed" else "Value",
            showOperators = true
        )
        if (overpaid) {
            Text(
                "Paid more than owed. ${Money.format(abs(parsed ?: 0.0))} will be saved as an asset.",
                color = IncomeGreen,
                fontSize = 13.sp
            )
        }
    }
}

/** Compact card with a small label and one line of amount text. */
@Composable
private fun SummaryCard(
    label: String,
    value: String,
    container: Color,
    content: Color,
    valueSize: Float,
    modifier: Modifier = Modifier
) {
    // The amount always stays on one line: the font shrinks step by step until it fits the card.
    var size by remember(value, valueSize) { mutableFloatStateOf(valueSize) }
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = container),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                label,
                color = content.copy(alpha = 0.85f),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
            Text(
                value,
                color = content,
                fontSize = size.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Clip,
                textAlign = TextAlign.Center,
                onTextLayout = { if (it.didOverflowWidth && size > 9f) size -= 1f }
            )
        }
    }
}
