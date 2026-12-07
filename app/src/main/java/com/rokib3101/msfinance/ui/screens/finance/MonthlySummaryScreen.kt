package com.rokib3101.msfinance.ui.screens.finance

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rokib3101.msfinance.core.utils.BanglaUtils
import com.rokib3101.msfinance.ui.viewmodels.FinanceViewModel
import java.text.DateFormatSymbols
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonthlySummaryScreen(
    viewModel: FinanceViewModel,
    onNavigateBack: () -> Unit
) {
    val now = Calendar.getInstance()
    val year = now.get(Calendar.YEAR)
    val summaries = viewModel.getYearlyMonthlySummaries(year)
    val monthNames = DateFormatSymbols().months

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Monthly Summary ($year)", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        if (summaries.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("No data found for this year.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(summaries.entries.toList()) { entry ->
                    val monthNum = entry.key
                    val data = entry.value
                    val income = data["income"] ?: 0.0
                    val expense = data["expense"] ?: 0.0
                    val balance = data["balance"] ?: 0.0
                    val isProfit = balance >= 0
                    val monthName = monthNames.getOrNull(monthNum - 1) ?: "Month $monthNum"

                    Card(
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("$monthName $year", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                Surface(
                                    color = (if (isProfit) Color(0xFF388E3C) else Color(0xFFD32F2F)).copy(alpha = 0.1f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = if (isProfit) "Profit" else "Loss",
                                        color = if (isProfit) Color(0xFF388E3C) else Color(0xFFD32F2F),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))
                            SummaryRow("Total Income", income, Color(0xFF388E3C), false)
                            Spacer(modifier = Modifier.height(8.dp))
                            SummaryRow("Total Expense", expense, Color(0xFFD32F2F), false)
                            HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))
                            SummaryRow(
                                if (isProfit) "Net Balance" else "Net Deficit",
                                balance.let { if (it < 0) -it else it },
                                if (isProfit) Color(0xFF1976D2) else Color(0xFFD32F2F),
                                true
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryRow(label: String, amount: Double, color: Color, isBold: Boolean) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = Color.Gray, fontSize = if (isBold) 16.sp else 15.sp, fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal)
        Text(
            "৳ ${BanglaUtils.toBangla(amount.toInt())}",
            color = color,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
            fontSize = if (isBold) 18.sp else 16.sp
        )
    }
}
