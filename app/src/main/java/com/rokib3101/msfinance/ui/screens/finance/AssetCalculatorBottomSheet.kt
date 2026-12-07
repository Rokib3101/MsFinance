package com.rokib3101.msfinance.ui.screens.finance

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rokib3101.msfinance.core.utils.BanglaUtils
import com.rokib3101.msfinance.core.utils.MathEvaluator
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssetCalculatorBottomSheet(
    assetName: String,
    initialAmount: Double,
    onDismiss: () -> Unit,
    onApply: (Double) -> Unit
) {
    var expression by remember { mutableStateOf(if (initialAmount == 0.0) "" else MathEvaluator.formatNumber(initialAmount)) }
    val baseAmount = initialAmount

    val currentResult: Double = remember(expression, baseAmount) {
        if (expression.trim().isEmpty()) baseAmount
        else MathEvaluator.evaluate(expression, baseValue = baseAmount) ?: baseAmount
    }

    fun onKeyPress(key: String) {
        when (key) {
            "C" -> expression = ""
            "⌫" -> {
                if (expression.isNotEmpty()) {
                    expression = expression.dropLast(1)
                }
            }
            "=" -> {
                expression = MathEvaluator.formatNumber(currentResult)
            }
            else -> {
                expression += key
            }
        }
    }

    fun addQuickAmount(amount: Double) {
        val str = MathEvaluator.formatNumber(abs(amount))
        val sign = if (amount >= 0) "+" else "-"
        expression = if (expression.isEmpty()) "$sign$str" else "$expression$sign$str"
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Asset Calculator", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text(assetName.ifBlank { "Asset" }, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close")
                }
            }

            // Display Card
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Previous Amount:", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("৳ ${BanglaUtils.toBangla(MathEvaluator.formatNumber(baseAmount))}", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Text(
                        text = if (expression.isEmpty()) "0" else BanglaUtils.toBangla(expression),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("New Total Amount:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF00796B))
                        Text(
                            "৳ ${BanglaUtils.toBangla(MathEvaluator.formatNumber(currentResult))}",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (currentResult >= 0) Color(0xFF388E3C) else Color(0xFFD32F2F)
                        )
                    }
                }
            }

            // Quick Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(100.0, 500.0, 1000.0, 5000.0, -100.0, -500.0, -1000.0).forEach { amt ->
                    val isNeg = amt < 0
                    Surface(
                        onClick = { addQuickAmount(amt) },
                        shape = RoundedCornerShape(8.dp),
                        color = if (isNeg) Color(0xFFFFEBEE) else Color(0xFFE8F5E9),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(modifier = Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                            Text(
                                "${if (amt >= 0) "+" else ""}${MathEvaluator.formatNumber(amt)}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isNeg) Color(0xFFD32F2F) else Color(0xFF388E3C)
                            )
                        }
                    }
                }
            }

            // Keypad
            val keys = listOf(
                listOf("C", "(", ")", "÷"),
                listOf("7", "8", "9", "×"),
                listOf("4", "5", "6", "-"),
                listOf("1", "2", "3", "+"),
                listOf("0", ".", "⌫", "=")
            )

            for (row in keys) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    for (key in row) {
                        val isOp = listOf("÷", "×", "-", "+", "=").contains(key)
                        val isEq = key == "="
                        Surface(
                            onClick = { onKeyPress(key) },
                            shape = RoundedCornerShape(8.dp),
                            color = when {
                                isEq -> Color(0xFF0284C7)
                                isOp -> Color(0xFFE0F2FE)
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    key,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = when {
                                        isEq -> Color.White
                                        isOp -> Color(0xFF0369A1)
                                        else -> MaterialTheme.colorScheme.onSurface
                                    }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = { onApply(currentResult) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Save Sum (৳ ${BanglaUtils.toBangla(MathEvaluator.formatNumber(currentResult))})", fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
