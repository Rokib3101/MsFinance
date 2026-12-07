package com.rokib3101.msfinance.ui.screens.finance

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rokib3101.msfinance.core.utils.BanglaUtils
import com.rokib3101.msfinance.data.local.TransactionType
import com.rokib3101.msfinance.ui.viewmodels.FinanceViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartInsightsScreen(
    viewModel: FinanceViewModel,
    onNavigateBack: () -> Unit
) {
    val now = Calendar.getInstance()
    var selectedMonth by remember { mutableIntStateOf(now.get(Calendar.MONTH) + 1) }
    var selectedYear by remember { mutableIntStateOf(now.get(Calendar.YEAR)) }

    val activeTxs by viewModel.activeTransactions.collectAsState()
    val monthlyHealthList = remember(activeTxs) { viewModel.getAllMonthlyFinancialHealth() }

    val monthlyIncome = viewModel.getMonthlyTotal(TransactionType.INCOME, selectedMonth, selectedYear)
    val monthlyExpense = viewModel.getMonthlyTotal(TransactionType.EXPENSE, selectedMonth, selectedYear)
    val savings = monthlyIncome - monthlyExpense
    val savingsRate = if (monthlyIncome > 0) (savings / monthlyIncome) * 100 else 0.0

    val cal = Calendar.getInstance().apply {
        set(Calendar.MONTH, selectedMonth - 1)
        set(Calendar.YEAR, selectedYear)
    }
    val monthName = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(cal.time)
    val isCurrentMonth = (selectedMonth == now.get(Calendar.MONTH) + 1 && selectedYear == now.get(Calendar.YEAR))

    val categoryData = viewModel.getCategoryData(TransactionType.EXPENSE, selectedMonth, selectedYear)
    val sortedCategories = remember(categoryData) { categoryData.entries.sortedByDescending { it.value } }

    var showBottomSheet by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Smart Insights", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Spacer(modifier = Modifier.height(4.dp)) }

            // Month Selector Header Card
            item {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showBottomSheet = true }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(monthName, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            if (isCurrentMonth) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    color = Color.Green.copy(alpha = 0.1f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        "বর্তমান মাস",
                                        fontSize = 11.sp,
                                        color = Color(0xFF2E7D32),
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            // Month Health Card
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E3C72)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            "Monthly Financial Health ($monthName)",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        HealthRow("Total Income:", "৳ ${BanglaUtils.toBangla(monthlyIncome.toInt())}", Color(0xFF69F0AE))
                        HealthRow("Total Expense:", "৳ ${BanglaUtils.toBangla(monthlyExpense.toInt())}", Color(0xFFFF5252))
                        HorizontalDivider(color = Color.White.copy(alpha = 0.2f), modifier = Modifier.padding(vertical = 8.dp))
                        HealthRow("Savings:", "৳ ${BanglaUtils.toBangla(savings.toInt())}", if (savings >= 0) Color(0xFF69F0AE) else Color(0xFFFFAB40))
                        HealthRow("Savings Rate:", "${BanglaUtils.toBangla(String.format(Locale.US, "%.1f", savingsRate))}%", Color.White)
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text("Category-wise Expense Analysis ($monthName)", fontSize = 17.sp, fontWeight = FontWeight.Bold)
            }

            if (sortedCategories.isEmpty()) {
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                            Text("No expense data found for this month.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            } else {
                item {
                    ExpensePieChart(categoryData = categoryData, totalExpense = monthlyExpense)
                }

                items(sortedCategories) { entry ->
                    val percentage = if (monthlyExpense > 0) (entry.value / monthlyExpense) * 100 else 0.0
                    Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(entry.key, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text(
                                    "৳${BanglaUtils.toBangla(entry.value.toInt())} (${String.format(Locale.US, "%.1f", percentage)}%)",
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFFF5252),
                                    fontSize = 15.sp
                                )
                            }
                            LinearProgressIndicator(
                                progress = { (percentage / 100).toFloat() },
                                modifier = Modifier.fillMaxWidth(),
                                color = Color(0xFFFF5252),
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(40.dp)) }
        }
    }

    if (showBottomSheet) {
        ModalBottomSheet(onDismissRequest = { showBottomSheet = false }) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Select Month", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                LazyColumn(modifier = Modifier.fillMaxHeight(0.5f)) {
                    items(monthlyHealthList) { item ->
                        val m = item["month"] as Int
                        val y = item["year"] as Int
                        val itemCal = Calendar.getInstance().apply { set(Calendar.MONTH, m - 1); set(Calendar.YEAR, y) }
                        val name = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(itemCal.time)
                        val isSel = (selectedMonth == m && selectedYear == y)

                        ListItem(
                            headlineContent = { Text(name, fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal) },
                            modifier = Modifier.clickable {
                                selectedMonth = m
                                selectedYear = y
                                showBottomSheet = false
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HealthRow(label: String, value: String, valColor: Color) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
    ) {
        Text(label, color = Color.White.copy(alpha = 0.7f), fontSize = 15.sp)
        Text(value, color = valColor, fontWeight = FontWeight.Bold, fontSize = 16.sp)
    }
}
