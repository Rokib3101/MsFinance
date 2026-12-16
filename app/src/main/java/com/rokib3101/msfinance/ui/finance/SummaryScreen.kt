package com.rokib3101.msfinance.ui.finance

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import com.rokib3101.msfinance.data.model.TransactionType
import com.rokib3101.msfinance.data.repo.Ledger
import com.rokib3101.msfinance.ui.components.AppTopBar
import com.rokib3101.msfinance.ui.components.EmptyState
import com.rokib3101.msfinance.ui.components.LabeledValueRow
import com.rokib3101.msfinance.ui.components.Pill
import com.rokib3101.msfinance.ui.theme.ExpenseRed
import com.rokib3101.msfinance.ui.theme.IncomeGreen
import com.rokib3101.msfinance.ui.theme.TransferBlue
import com.rokib3101.msfinance.ui.viewmodel.FinanceViewModel
import java.text.DateFormatSymbols
import java.util.Calendar
import kotlin.math.abs

private data class MonthSummary(val month: Int, val income: Double, val expense: Double) {
    val balance get() = income - expense
}

/** Profit / loss for every month of a chosen year. */
@Composable
fun SummaryScreen(viewModel: FinanceViewModel, onBack: () -> Unit) {
    val transactions by viewModel.activeTransactions.collectAsStateWithLifecycle()
    val thisYear = remember { Calendar.getInstance().get(Calendar.YEAR) }
    var year by remember { mutableIntStateOf(thisYear) }

    val summaries = remember(transactions, year) {
        (12 downTo 1).mapNotNull { m ->
            val inc = Ledger.total(transactions, TransactionType.INCOME, m, year)
            val exp = Ledger.total(transactions, TransactionType.EXPENSE, m, year)
            if (inc > 0 || exp > 0) MonthSummary(m, inc, exp) else null
        }
    }
    val monthNames = remember { DateFormatSymbols.getInstance().months }

    Scaffold(topBar = { AppTopBar("Profit / Loss", onBack = onBack) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { year-- }) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous year")
                }
                Text(Bangla.digits(year.toString()), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                IconButton(onClick = { year++ }, enabled = year < thisYear) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next year")
                }
            }

            if (summaries.isEmpty()) {
                EmptyState("No data found for this year.")
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(summaries, key = { it.month }) { s ->
                        val profit = s.balance >= 0
                        Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(20.dp)) {
                                Row(
                                    Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "${monthNames.getOrNull(s.month - 1) ?: s.month} ${Bangla.digits(year.toString())}",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Pill(if (profit) "Profit" else "Loss", if (profit) IncomeGreen else ExpenseRed)
                                }
                                HorizontalDivider(Modifier.padding(vertical = 16.dp))
                                LabeledValueRow("Total Income", Money.format(s.income), IncomeGreen)
                                LabeledValueRow("Total Expense", Money.format(s.expense), ExpenseRed)
                                HorizontalDivider(Modifier.padding(vertical = 16.dp))
                                LabeledValueRow(
                                    label = if (profit) "Net Balance" else "Net Deficit",
                                    value = Money.format(abs(s.balance)),
                                    valueColor = if (profit) TransferBlue else ExpenseRed,
                                    bold = true
                                )
                            }
                        }
                    }
                    item { Spacer(Modifier.height(16.dp)) }
                }
            }
        }
    }
}
