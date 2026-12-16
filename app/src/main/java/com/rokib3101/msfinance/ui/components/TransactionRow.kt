package com.rokib3101.msfinance.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rokib3101.msfinance.core.format.Bangla
import com.rokib3101.msfinance.core.format.Money
import com.rokib3101.msfinance.data.model.Transaction
import com.rokib3101.msfinance.data.model.TransactionType
import com.rokib3101.msfinance.ui.theme.ExpenseRed
import com.rokib3101.msfinance.ui.theme.IncomeGreen
import com.rokib3101.msfinance.ui.theme.TransferBlue
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TransactionRow(
    transaction: Transaction,
    walletNames: Map<String, String>,
    onDelete: () -> Unit
) {
    val (color, icon) = when (transaction.type) {
        TransactionType.INCOME -> IncomeGreen to Icons.Default.ArrowDownward
        TransactionType.EXPENSE -> ExpenseRed to Icons.Default.ArrowUpward
        TransactionType.TRANSFER -> TransferBlue to Icons.Default.SwapHoriz
    }
    val date = remember(transaction.date) {
        Bangla.digits(SimpleDateFormat("dd MMM  hh:mm a", Locale.getDefault()).format(Date(transaction.date)))
    }
    val amountText = when (transaction.type) {
        TransactionType.INCOME -> Money.signed(transaction.amount, positive = true)
        TransactionType.EXPENSE -> Money.signed(transaction.amount, positive = false)
        TransactionType.TRANSFER -> Money.format(transaction.amount)
    }
    val title = if (transaction.type == TransactionType.TRANSFER) {
        val from = walletNames[transaction.walletId] ?: "?"
        val to = walletNames[transaction.toWalletId] ?: "?"
        "Transfer: $from → $to"
    } else transaction.category.ifBlank { "Uncategorised" }

    Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(shape = CircleShape, color = color.copy(alpha = 0.1f), modifier = Modifier.size(40.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(date, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (transaction.note.isNotBlank()) {
                    Text("Note: ${transaction.note}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.End) {
                Text(amountText, color = color, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = ExpenseRed.copy(alpha = 0.7f))
                }
            }
        }
    }
}
