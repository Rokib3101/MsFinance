package com.rokib3101.msfinance.ui.screens.finance

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.widget.Toast
import com.rokib3101.msfinance.core.utils.BanglaUtils
import com.rokib3101.msfinance.core.utils.MathEvaluator
import com.rokib3101.msfinance.data.local.TransactionEntity
import com.rokib3101.msfinance.data.local.TransactionType
import com.rokib3101.msfinance.ui.viewmodels.FinanceViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionEntryScreen(
    viewModel: FinanceViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val wallets by viewModel.wallets.collectAsState()
    val categories by viewModel.categories.collectAsState()

    var type by remember { mutableStateOf(TransactionType.EXPENSE) }
    var amountInput by remember { mutableStateOf("") }
    var noteInput by remember { mutableStateOf("") }

    val filteredCategories = remember(categories, type) {
        if (type == TransactionType.TRANSFER) listOf("Transfer")
        else viewModel.getCategoriesByType(type).map { it.name }
    }

    var selectedCategory by remember(filteredCategories) {
        mutableStateOf(filteredCategories.firstOrNull() ?: "Others")
    }

    var selectedWalletId by remember(wallets) {
        mutableStateOf(wallets.firstOrNull()?.id ?: "cash")
    }

    var toWalletId by remember(wallets) {
        mutableStateOf(wallets.firstOrNull { it.id != selectedWalletId }?.id)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("New Transaction", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        amountInput = ""
                        noteInput = ""
                        toWalletId = null
                    }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Clear")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Segmented Button
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = type == TransactionType.INCOME,
                    onClick = { type = TransactionType.INCOME },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 3),
                    icon = { Icon(Icons.Default.AddCircleOutline, contentDescription = null) }
                ) {
                    Text("Income")
                }
                SegmentedButton(
                    selected = type == TransactionType.EXPENSE,
                    onClick = { type = TransactionType.EXPENSE },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 3),
                    icon = { Icon(Icons.Default.RemoveCircleOutline, contentDescription = null) }
                ) {
                    Text("Expense")
                }
                SegmentedButton(
                    selected = type == TransactionType.TRANSFER,
                    onClick = { type = TransactionType.TRANSFER },
                    shape = SegmentedButtonDefaults.itemShape(index = 2, count = 3),
                    icon = { Icon(Icons.Default.SwapHoriz, contentDescription = null) }
                ) {
                    Text("Transfer")
                }
            }

            // Amount Input
            OutlinedTextField(
                value = amountInput,
                onValueChange = { amountInput = it },
                label = { Text("Amount") },
                prefix = { Text("৳ ", fontWeight = FontWeight.Bold, fontSize = 20.sp) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            // Category Dropdown
            if (type != TransactionType.TRANSFER) {
                var catExpanded by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded = catExpanded,
                    onExpandedChange = { catExpanded = !catExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedCategory,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Category") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = catExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = catExpanded,
                        onDismissRequest = { catExpanded = false }
                    ) {
                        filteredCategories.forEach { catName ->
                            DropdownMenuItem(
                                text = { Text(catName) },
                                onClick = {
                                    selectedCategory = catName
                                    catExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            // Wallet Dropdown
            var walletExpanded by remember { mutableStateOf(false) }
            val currentWalletName = wallets.find { it.id == selectedWalletId }?.name ?: ""
            ExposedDropdownMenuBox(
                expanded = walletExpanded,
                onExpandedChange = { walletExpanded = !walletExpanded }
            ) {
                OutlinedTextField(
                    value = currentWalletName,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(if (type == TransactionType.TRANSFER) "From Wallet" else "Wallet") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = walletExpanded) },
                    modifier = Modifier.menuAnchor().fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                ExposedDropdownMenu(
                    expanded = walletExpanded,
                    onDismissRequest = { walletExpanded = false }
                ) {
                    wallets.forEach { wallet ->
                        DropdownMenuItem(
                            text = { Text(wallet.name) },
                            onClick = {
                                selectedWalletId = wallet.id
                                walletExpanded = false
                            }
                        )
                    }
                }
            }

            // To Wallet Dropdown for transfers
            if (type == TransactionType.TRANSFER) {
                var toWalletExpanded by remember { mutableStateOf(false) }
                val toWalletName = wallets.find { it.id == toWalletId }?.name ?: ""
                ExposedDropdownMenuBox(
                    expanded = toWalletExpanded,
                    onExpandedChange = { toWalletExpanded = !toWalletExpanded }
                ) {
                    OutlinedTextField(
                        value = toWalletName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("To Wallet") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = toWalletExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = toWalletExpanded,
                        onDismissRequest = { toWalletExpanded = false }
                    ) {
                        wallets.filter { it.id != selectedWalletId }.forEach { wallet ->
                            DropdownMenuItem(
                                text = { Text(wallet.name) },
                                onClick = {
                                    toWalletId = wallet.id
                                    toWalletExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            // Note Input
            OutlinedTextField(
                value = noteInput,
                onValueChange = { noteInput = it },
                label = { Text("Note (Optional)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Save Button
            val btnColor = when (type) {
                TransactionType.INCOME -> Color(0xFF388E3C)
                TransactionType.EXPENSE -> Color(0xFFD32F2F)
                TransactionType.TRANSFER -> Color(0xFF1976D2)
            }

            Button(
                onClick = {
                    val evaluatedAmount = MathEvaluator.evaluate(amountInput) ?: 0.0
                    if (evaluatedAmount <= 0) {
                        Toast.makeText(context, "Please enter a valid amount", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    if (type == TransactionType.TRANSFER && toWalletId == null) {
                        Toast.makeText(context, "Please select 'To Wallet'", Toast.LENGTH_SHORT).show()
                        return@Button
                    }

                    val tx = TransactionEntity(
                        amount = evaluatedAmount,
                        category = if (type == TransactionType.TRANSFER) "Transfer" else selectedCategory,
                        type = type,
                        walletId = selectedWalletId,
                        toWalletId = toWalletId,
                        note = noteInput
                    )
                    viewModel.addTransaction(tx)
                    Toast.makeText(context, "Transaction saved permanently!", Toast.LENGTH_SHORT).show()
                    onNavigateBack()
                },
                colors = ButtonDefaults.buttonColors(containerColor = btnColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Save", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}
