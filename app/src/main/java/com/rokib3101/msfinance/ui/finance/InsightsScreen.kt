package com.rokib3101.msfinance.ui.finance

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rokib3101.msfinance.core.format.Bangla
import com.rokib3101.msfinance.core.format.Money
import com.rokib3101.msfinance.data.model.TransactionType
import com.rokib3101.msfinance.data.repo.Ledger
import com.rokib3101.msfinance.ui.components.AppTopBar
import com.rokib3101.msfinance.ui.components.ExpensePieChart
import com.rokib3101.msfinance.ui.components.Pill
import com.rokib3101.msfinance.ui.theme.BrandNavy
import com.rokib3101.msfinance.ui.theme.ExpenseRedLight
import com.rokib3101.msfinance.ui.theme.IncomeGreen
import com.rokib3101.msfinance.ui.theme.IncomeGreenLight
import com.rokib3101.msfinance.ui.viewmodel.FinanceViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private fun monthLabel(month: Int, year: Int): String {
    val cal = Calendar.getInstance().apply { clear(); set(year, month - 1, 1) }
    return SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(cal.time)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InsightsScreen(viewModel: FinanceViewModel, onBack: () -> Unit) {
    val transactions by viewModel.activeTransactions.collectAsStateWithLifecycle()
    val today = remember { Calendar.getInstance() }
    val currentMonth = today.get(Calendar.MONTH) + 1
    val currentYear = today.get(Calendar.YEAR)

    var month by remember { mutableIntStateOf(currentMonth) }
    var year by remember { mutableIntStateOf(currentYear) }
    var showPicker by remember { mutableStateOf(false) }

    val income = Ledger.total(transactions, TransactionType.INCOME, month, year)
    val expense = Ledger.total(transactions, TransactionType.EXPENSE, month, year)
    val savings = income - expense
    val savingsRate = if (income > 0) savings / income * 100 else 0.0
    val byCategory = remember(transactions, month, year) { Ledger.expenseByCategory(transactions, month, year) }
    val sorted = remember(byCategory) { byCategory.entries.sortedByDescending { it.value } }
    val label = monthLabel(month, year)
    val isCurrent = month == currentMonth && year == currentYear

    Scaffold(topBar = { AppTopBar("Smart Insights", onBack = onBack) }) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().clickable { showPicker = true }) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(10.dp))
                            Text(label, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            if (isCurrent) {
                                Spacer(Modifier.width(8.dp))
                                Pill("Current month", IncomeGreen)
                            }
                        }
                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Choose month", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = BrandNavy),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(20.dp)) {
                        Text("Monthly Financial Health", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(16.dp))
                        HealthRow("Total Income", Money.format(income), IncomeGreenLight)
                        HealthRow("Total Expense", Money.format(expense), ExpenseRedLight)
                        HorizontalDivider(color = Color.White.copy(alpha = 0.2f), modifier = Modifier.padding(vertical = 8.dp))
                        HealthRow("Savings", Money.format(savings), if (savings >= 0) IncomeGreenLight else Color(0xFFFFAB40))
                        HealthRow("Savings Rate", Bangla.percent(savingsRate), Color.White)
                    }
                }
            }

            item {
                Text("Category-wise Expenses", fontSize = 17.sp, fontWeight = FontWeight.Bold)
            }

            if (sorted.isEmpty()) {
                item {
                    Card(Modifier.fillMaxWidth()) {
                        Text(
                            "No expense data found for this month.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(24.dp)
                        )
                    }
                }
            } else {
                item { ExpensePieChart(byCategory, expense) }
                items(sorted, key = { it.key }) { entry ->
                    val percent = if (expense > 0) entry.value / expense * 100 else 0.0
                    Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(entry.key.ifBlank { "Uncategorised" }, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text(
                                    "${Money.format(entry.value)} (${Bangla.percent(percent)})",
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.error,
                                    fontSize = 15.sp
                                )
                            }
                            LinearProgressIndicator(
                                progress = { (percent / 100).toFloat().coerceIn(0f, 1f) },
                                modifier = Modifier.fillMaxWidth(),
                                color = MaterialTheme.colorScheme.error,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(40.dp)) }
        }
    }

    if (showPicker) {
        val months = remember(transactions) { Ledger.monthsWithData(transactions) }
        ModalBottomSheet(onDismissRequest = { showPicker = false }) {
            Column(Modifier.padding(16.dp)) {
                Text("Select Month", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                HorizontalDivider(Modifier.padding(vertical = 8.dp))
                LazyColumn(Modifier.fillMaxHeight(0.5f)) {
                    items(months, key = { "${it.year}-${it.month}" }) { my ->
                        val selected = my.month == month && my.year == year
                        ListItem(
                            headlineContent = {
                                Text(monthLabel(my.month, my.year), fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
                            },
                            modifier = Modifier.clickable {
                                month = my.month
                                year = my.year
                                showPicker = false
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HealthRow(label: String, value: String, valueColor: Color) {
    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.White.copy(alpha = 0.7f), fontSize = 15.sp)
        Text(value, color = valueColor, fontWeight = FontWeight.Bold, fontSize = 16.sp)
    }
}
