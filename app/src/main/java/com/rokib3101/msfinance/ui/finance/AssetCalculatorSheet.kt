package com.rokib3101.msfinance.ui.finance

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rokib3101.msfinance.core.format.Bangla
import com.rokib3101.msfinance.core.format.Money
import com.rokib3101.msfinance.core.math.ExpressionParser
import com.rokib3101.msfinance.ui.theme.ExpenseRed
import com.rokib3101.msfinance.ui.theme.IncomeGreen
import kotlin.math.abs

private val QuickAmounts = listOf(100.0, 500.0, 1000.0, 5000.0, -100.0, -500.0, -1000.0, -5000.0)

private val Keys = listOf(
    listOf("C", "(", ")", "÷"),
    listOf("7", "8", "9", "×"),
    listOf("4", "5", "6", "−"),
    listOf("1", "2", "3", "+"),
    listOf("0", ".", "⌫", "=")
)

/**
 * Calculator for adjusting one asset. The running total starts at the asset's current value;
 * typing "+500" adds to it, "−200" subtracts, and "=" folds the result into the total so you
 * can keep going. "Save" stores the total.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssetCalculatorSheet(
    assetName: String,
    initialAmount: Double,
    onDismiss: () -> Unit,
    onApply: (Double) -> Unit
) {
    var base by remember { mutableDoubleStateOf(initialAmount) }
    var expression by remember { mutableStateOf("") }

    val evaluated = if (expression.isBlank()) base else ExpressionParser.evaluate(expression, base)
    val result = evaluated ?: base

    fun press(key: String) {
        when (key) {
            "C" -> { expression = ""; base = initialAmount }
            "⌫" -> expression = expression.dropLast(1)
            "=" -> if (evaluated != null) { base = evaluated; expression = "" }
            else -> expression += key
        }
    }

    fun addQuick(amount: Double) {
        val sign = if (amount >= 0) "+" else "−"
        expression += sign + Money.plain(abs(amount))
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Asset Calculator", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text(assetName.ifBlank { "Asset" }, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, contentDescription = "Close") }
            }

            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Current value", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(Money.format(initialAmount), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                    if (base != initialAmount) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Running total", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(Money.format(base), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    HorizontalDivider(Modifier.padding(vertical = 4.dp))
                    Text(
                        text = if (expression.isEmpty()) "0" else Bangla.digits(expression),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (expression.isNotBlank() && evaluated == null) {
                        Text("Not a valid calculation", color = MaterialTheme.colorScheme.error, fontSize = 12.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.End)
                    }
                    Spacer(Modifier.height(4.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("New total", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text(
                            Money.format(result),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (result >= 0) IncomeGreen else ExpenseRed
                        )
                    }
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(QuickAmounts) { amount ->
                    val negative = amount < 0
                    Surface(
                        onClick = { addQuick(amount) },
                        shape = RoundedCornerShape(8.dp),
                        color = (if (negative) ExpenseRed else IncomeGreen).copy(alpha = 0.12f)
                    ) {
                        Text(
                            (if (negative) "−" else "+") + Money.plain(abs(amount)),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (negative) ExpenseRed else IncomeGreen,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            Keys.forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    row.forEach { key ->
                        val isOperator = key in listOf("÷", "×", "−", "+")
                        val isEquals = key == "="
                        Surface(
                            onClick = { press(key) },
                            shape = RoundedCornerShape(8.dp),
                            color = when {
                                isEquals -> MaterialTheme.colorScheme.primary
                                isOperator -> MaterialTheme.colorScheme.primaryContainer
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            },
                            modifier = Modifier.weight(1f).height(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    key,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = when {
                                        isEquals -> MaterialTheme.colorScheme.onPrimary
                                        isOperator -> MaterialTheme.colorScheme.onPrimaryContainer
                                        else -> MaterialTheme.colorScheme.onSurface
                                    }
                                )
                            }
                        }
                    }
                }
            }

            Button(
                onClick = { onApply(result) },
                enabled = evaluated != null,
                colors = ButtonDefaults.buttonColors(containerColor = IncomeGreen),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("Save ${Money.format(result)}", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}
