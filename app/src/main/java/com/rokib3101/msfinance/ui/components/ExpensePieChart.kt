package com.rokib3101.msfinance.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rokib3101.msfinance.core.format.Bangla
import com.rokib3101.msfinance.core.format.Money

val PieColors = listOf(
    Color(0xFF1E3C72), Color(0xFF2A5298), Color(0xFFE91E63), Color(0xFF9C27B0),
    Color(0xFF009688), Color(0xFF4CAF50), Color(0xFFFF9800), Color(0xFFFF5722),
    Color(0xFF00BCD4), Color(0xFF3F51B5), Color(0xFFFFEB3B), Color(0xFF795548)
)

/** Donut chart of expenses by category with a legend. */
@Composable
fun ExpensePieChart(categoryData: Map<String, Double>, totalExpense: Double, modifier: Modifier = Modifier) {
    if (categoryData.isEmpty() || totalExpense <= 0) return
    val sorted = remember(categoryData) { categoryData.entries.sortedByDescending { it.value } }

    Card(shape = RoundedCornerShape(20.dp), modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Expense Breakdown", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(Modifier.height(16.dp))

            var started by remember { mutableStateOf(false) }
            val progress by animateFloatAsState(
                targetValue = if (started) 1f else 0f,
                animationSpec = tween(durationMillis = 900),
                label = "pie"
            )
            LaunchedEffect(Unit) { started = true }

            Box(modifier = Modifier.size(200.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.size(180.dp)) {
                    var start = -90f
                    val stroke = Stroke(width = 45f)
                    sorted.forEachIndexed { index, entry ->
                        val sweep = ((entry.value / totalExpense) * 360.0 * progress).toFloat()
                        drawArc(
                            color = PieColors[index % PieColors.size],
                            startAngle = start,
                            sweepAngle = sweep,
                            useCenter = false,
                            style = stroke
                        )
                        start += sweep
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Total Expense", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        Money.format(totalExpense),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            Spacer(Modifier.height(20.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                sorted.forEachIndexed { index, entry ->
                    val color = PieColors[index % PieColors.size]
                    val percent = entry.value / totalExpense * 100.0
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(Modifier.size(12.dp).clip(RoundedCornerShape(4.dp)).background(color))
                            Spacer(Modifier.width(8.dp))
                            Text(entry.key.ifBlank { "Uncategorised" }, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(Money.format(entry.value), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Box(
                                Modifier.clip(RoundedCornerShape(6.dp)).background(color.copy(alpha = 0.15f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(Bangla.percent(percent), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = color)
                            }
                        }
                    }
                }
            }
        }
    }
}
