package com.rokib3101.msfinance.ui.finance

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import android.widget.Toast
import com.rokib3101.msfinance.core.math.ExpressionParser
import com.rokib3101.msfinance.data.model.Transaction
import com.rokib3101.msfinance.data.model.TransactionType
import com.rokib3101.msfinance.ui.components.AmountField
import com.rokib3101.msfinance.ui.components.AppTopBar
import com.rokib3101.msfinance.ui.components.CollectMessages
import com.rokib3101.msfinance.ui.components.DropdownField
import com.rokib3101.msfinance.ui.theme.ExpenseRed
import com.rokib3101.msfinance.ui.theme.IncomeGreen
import com.rokib3101.msfinance.ui.theme.TransferBlue
import com.rokib3101.msfinance.ui.viewmodel.FinanceViewModel

@Composable
fun TransactionEntryScreen(viewModel: FinanceViewModel, onBack: () -> Unit) {
    CollectMessages(viewModel.messages)
    val context = LocalContext.current
    val wallets by viewModel.wallets.collectAsStateWithLifecycle()
    val allCategories by viewModel.categories.collectAsStateWithLifecycle()

    var type by remember { mutableStateOf(TransactionType.EXPENSE) }
    var amountText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var categoryName by remember { mutableStateOf<String?>(null) }
    var fromId by remember { mutableStateOf<String?>(null) }
    var toId by remember { mutableStateOf<String?>(null) }

    val categoryNames = remember(allCategories, type) {
        allCategories.filter { it.type == type }.map { it.name }
    }
    // Fall back to sensible defaults until the user picks something.
    val category = categoryName?.takeIf { it in categoryNames } ?: categoryNames.firstOrNull() ?: "Others"
    val fromWallet = wallets.firstOrNull { it.id == fromId } ?: wallets.firstOrNull()
    val toWallet = wallets.firstOrNull { it.id == toId && it.id != fromWallet?.id }
        ?: wallets.firstOrNull { it.id != fromWallet?.id }

    Scaffold(topBar = { AppTopBar("New Transaction", onBack = onBack) }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = type == TransactionType.INCOME,
                    onClick = { type = TransactionType.INCOME },
                    shape = SegmentedButtonDefaults.itemShape(0, 3),
                    icon = { Icon(Icons.Default.AddCircleOutline, contentDescription = null) }
                ) { Text("Income") }
                SegmentedButton(
                    selected = type == TransactionType.EXPENSE,
                    onClick = { type = TransactionType.EXPENSE },
                    shape = SegmentedButtonDefaults.itemShape(1, 3),
                    icon = { Icon(Icons.Default.RemoveCircleOutline, contentDescription = null) }
                ) { Text("Expense") }
                SegmentedButton(
                    selected = type == TransactionType.TRANSFER,
                    onClick = { type = TransactionType.TRANSFER },
                    shape = SegmentedButtonDefaults.itemShape(2, 3),
                    icon = { Icon(Icons.Default.SwapHoriz, contentDescription = null) }
                ) { Text("Transfer") }
            }

            AmountField(amountText, { amountText = it }, label = "Amount", showOperators = true)

            if (type != TransactionType.TRANSFER) {
                DropdownField(
                    label = "Category",
                    selectedText = category,
                    items = categoryNames,
                    itemText = { it },
                    onSelected = { categoryName = it }
                )
            }

            DropdownField(
                label = if (type == TransactionType.TRANSFER) "From Wallet" else "Wallet",
                selectedText = fromWallet?.name.orEmpty(),
                items = wallets,
                itemText = { it.name },
                onSelected = { fromId = it.id }
            )

            if (type == TransactionType.TRANSFER) {
                DropdownField(
                    label = "To Wallet",
                    selectedText = toWallet?.name.orEmpty(),
                    items = wallets.filter { it.id != fromWallet?.id },
                    itemText = { it.name },
                    onSelected = { toId = it.id }
                )
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Note (optional)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(Modifier.height(4.dp))

            val buttonColor = when (type) {
                TransactionType.INCOME -> IncomeGreen
                TransactionType.EXPENSE -> ExpenseRed
                TransactionType.TRANSFER -> TransferBlue
            }
            Button(
                onClick = {
                    val amount = ExpressionParser.evaluate(amountText) ?: 0.0
                    when {
                        amount <= 0 -> Toast.makeText(context, "Please enter a valid amount.", Toast.LENGTH_SHORT).show()
                        fromWallet == null -> Toast.makeText(context, "Please create a wallet first.", Toast.LENGTH_SHORT).show()
                        type == TransactionType.TRANSFER && toWallet == null ->
                            Toast.makeText(context, "A transfer needs two wallets.", Toast.LENGTH_SHORT).show()
                        else -> viewModel.addTransaction(
                            Transaction(
                                amount = amount,
                                category = if (type == TransactionType.TRANSFER) "Transfer" else category,
                                type = type,
                                walletId = fromWallet.id,
                                toWalletId = if (type == TransactionType.TRANSFER) toWallet?.id else null,
                                note = note.trim()
                            ),
                            onSaved = {
                                Toast.makeText(context, "Transaction saved.", Toast.LENGTH_SHORT).show()
                                onBack()
                            }
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = buttonColor),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Text("Save", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
