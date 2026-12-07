package com.rokib3101.msfinance.ui.screens.finance

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rokib3101.msfinance.core.services.BackupRestoreService
import com.rokib3101.msfinance.core.services.BackupSummary
import com.rokib3101.msfinance.ui.viewmodels.AssetViewModel
import com.rokib3101.msfinance.ui.viewmodels.FinanceViewModel
import com.rokib3101.msfinance.ui.viewmodels.ThemeSecurityViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinanceSettingsScreen(
    viewModel: FinanceViewModel,
    assetViewModel: AssetViewModel,
    themeViewModel: ThemeSecurityViewModel,
    onNavigateToWallets: () -> Unit,
    onNavigateToCategories: () -> Unit,
    onNavigateToTrash: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val lockService = themeViewModel.lockService
    val backupService = remember { BackupRestoreService(context) }

    val isPinSet by lockService.isPinSet.collectAsState()
    val biometricEnabled by lockService.biometricEnabled.collectAsState()

    var showPinDialog by remember { mutableStateOf(false) }
    var showClearDataDialog by remember { mutableStateOf(false) }

    val jsonImportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let {
            coroutineScope.launch {
                val summary = backupService.analyzeBackupFile(it)
                if (summary != null) {
                    showPreRestoreDialog(context, it, summary, backupService, viewModel, assetViewModel)
                } else {
                    Toast.makeText(context, "Invalid or unsupported backup file.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val csvImportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let {
            coroutineScope.launch {
                val success = backupService.importFromCsv(it)
                if (success) {
                    viewModel.reload()
                    Toast.makeText(context, "Transactions CSV imported successfully!", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(context, "CSV import failed.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val assetsImportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let {
            coroutineScope.launch {
                val success = backupService.importAssetsFromCsv(it)
                if (success) {
                    assetViewModel.reload()
                    Toast.makeText(context, "Assets imported successfully!", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(context, "Assets import failed.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Finance Settings", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Management Section
            Text("Management", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Column {
                    ListItem(
                        headlineContent = { Text("Wallet Management") },
                        leadingContent = { Icon(Icons.Default.AccountBalanceWallet, contentDescription = null) },
                        trailingContent = { Icon(Icons.Default.ChevronRight, contentDescription = null) },
                        modifier = Modifier.clickable(onClick = onNavigateToWallets)
                    )
                    HorizontalDivider()
                    ListItem(
                        headlineContent = { Text("Category Management") },
                        leadingContent = { Icon(Icons.Default.Category, contentDescription = null) },
                        trailingContent = { Icon(Icons.Default.ChevronRight, contentDescription = null) },
                        modifier = Modifier.clickable(onClick = onNavigateToCategories)
                    )
                    HorizontalDivider()
                    ListItem(
                        headlineContent = { Text("Trash Management") },
                        leadingContent = { Icon(Icons.Default.Delete, contentDescription = null) },
                        trailingContent = { Icon(Icons.Default.ChevronRight, contentDescription = null) },
                        modifier = Modifier.clickable(onClick = onNavigateToTrash)
                    )
                }
            }

            // Security Section
            Text("Security", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Column {
                    ListItem(
                        headlineContent = { Text("App PIN Lock") },
                        supportingContent = { Text(if (isPinSet) "PIN is active" else "No PIN set") },
                        leadingContent = { Icon(Icons.Default.Lock, contentDescription = null) },
                        trailingContent = {
                            Button(onClick = {
                                if (isPinSet) {
                                    lockService.removePin()
                                    Toast.makeText(context, "PIN removed.", Toast.LENGTH_SHORT).show()
                                } else {
                                    showPinDialog = true
                                }
                            }) {
                                Text(if (isPinSet) "Remove" else "Set PIN")
                            }
                        }
                    )
                    if (isPinSet) {
                        HorizontalDivider()
                        ListItem(
                            headlineContent = { Text("Biometric Unlock") },
                            leadingContent = { Icon(Icons.Default.Fingerprint, contentDescription = null) },
                            trailingContent = {
                                Switch(
                                    checked = biometricEnabled,
                                    onCheckedChange = { lockService.setBiometricEnabled(it) }
                                )
                            }
                        )
                    }
                }
            }

            // Backup, Export & Import Section
            Text("Backup, Export & Import", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Column {
                    ListItem(
                        headlineContent = { Text("Export Full JSON Backup") },
                        supportingContent = { Text("Export database, assets & lists to JSON") },
                        leadingContent = { Icon(Icons.Default.FileDownload, contentDescription = null) },
                        modifier = Modifier.clickable {
                            coroutineScope.launch {
                                val path = backupService.exportToJson()
                                if (path != null) {
                                    Toast.makeText(context, "Backup saved to Documents!", Toast.LENGTH_LONG).show()
                                } else {
                                    Toast.makeText(context, "Export failed.", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    )
                    HorizontalDivider()
                    ListItem(
                        headlineContent = { Text("Import Full JSON Backup") },
                        supportingContent = { Text("Restore database, assets & lists from JSON") },
                        leadingContent = { Icon(Icons.Default.FileOpen, contentDescription = null) },
                        modifier = Modifier.clickable {
                            jsonImportLauncher.launch(arrayOf("application/json", "*/*"))
                        }
                    )
                    HorizontalDivider()
                    ListItem(
                        headlineContent = { Text("Export Transactions CSV") },
                        supportingContent = { Text("Export transactions spreadsheet") },
                        leadingContent = { Icon(Icons.Default.TableChart, contentDescription = null) },
                        modifier = Modifier.clickable {
                            coroutineScope.launch {
                                val path = backupService.exportToCsv()
                                if (path != null) {
                                    Toast.makeText(context, "CSV exported to Documents!", Toast.LENGTH_LONG).show()
                                } else {
                                    Toast.makeText(context, "Export failed.", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    )
                    HorizontalDivider()
                    ListItem(
                        headlineContent = { Text("Import Transactions CSV") },
                        supportingContent = { Text("Import transactions from CSV spreadsheet") },
                        leadingContent = { Icon(Icons.Default.UploadFile, contentDescription = null) },
                        modifier = Modifier.clickable {
                            csvImportLauncher.launch(arrayOf("text/*", "*/*"))
                        }
                    )
                    HorizontalDivider()
                    ListItem(
                        headlineContent = { Text("Export Assets CSV") },
                        supportingContent = { Text("Export assets spreadsheet") },
                        leadingContent = { Icon(Icons.Default.AccountBalance, contentDescription = null) },
                        modifier = Modifier.clickable {
                            coroutineScope.launch {
                                val path = backupService.exportAssetsToCsv()
                                if (path != null) {
                                    Toast.makeText(context, "Assets CSV exported to Documents!", Toast.LENGTH_LONG).show()
                                } else {
                                    Toast.makeText(context, "Export failed.", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    )
                    HorizontalDivider()
                    ListItem(
                        headlineContent = { Text("Import Assets CSV") },
                        supportingContent = { Text("Import assets from CSV spreadsheet") },
                        leadingContent = { Icon(Icons.Default.Publish, contentDescription = null) },
                        modifier = Modifier.clickable {
                            assetsImportLauncher.launch(arrayOf("text/*", "*/*"))
                        }
                    )
                }
            }

            // Data Erasure Section
            Text("Data Erasure", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Red)
            Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                ListItem(
                    headlineContent = { Text("Clear Transaction Data", color = Color.Red) },
                    supportingContent = { Text("Selectively clear income, expense or wallet data") },
                    leadingContent = { Icon(Icons.Default.DeleteForever, contentDescription = null, tint = Color.Red) },
                    modifier = Modifier.clickable { showClearDataDialog = true }
                )
            }
        }
    }

    if (showPinDialog) {
        var newPin by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            title = { Text("Set 4-Digit PIN") },
            text = {
                OutlinedTextField(
                    value = newPin,
                    onValueChange = { if (it.length <= 4) newPin = it },
                    label = { Text("Enter 4 digits") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newPin.length == 4) {
                            lockService.setPin(newPin)
                            showPinDialog = false
                            Toast.makeText(context, "PIN set successfully.", Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text("Save PIN")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPinDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showClearDataDialog) {
        ClearDataDialog(
            viewModel = viewModel,
            onDismiss = { showClearDataDialog = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClearDataDialog(viewModel: FinanceViewModel, onDismiss: () -> Unit) {
    val context = LocalContext.current

    var selectedMonth by remember { mutableStateOf<Int?>(null) }
    var selectedYear by remember { mutableStateOf<Int?>(null) }

    var clearIncome by remember { mutableStateOf(false) }
    var clearExpense by remember { mutableStateOf(false) }
    var clearWallets by remember { mutableStateOf(false) }

    val activeTxs by viewModel.activeTransactions.collectAsState()
    val monthYearSet = remember(activeTxs) {
        val set = mutableSetOf<String>()
        activeTxs.forEach { tx ->
            val cal = Calendar.getInstance().apply { timeInMillis = tx.date }
            set.add("${cal.get(Calendar.YEAR)}-${cal.get(Calendar.MONTH) + 1}")
        }
        set.sortedDescending()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Clear Transaction Data") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Select scope and data types to clear:", fontSize = 13.sp)

                // Month selection dropdown
                var expanded by remember { mutableStateOf(false) }
                val label = if (selectedMonth == null) "All Months" else "${SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(Calendar.getInstance().apply { set(Calendar.MONTH, selectedMonth!! - 1); set(Calendar.YEAR, selectedYear!!) }.time)}"

                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = label,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Time Range") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("All Months") },
                            onClick = {
                                selectedMonth = null
                                selectedYear = null
                                expanded = false
                            }
                        )
                        monthYearSet.forEach { myStr ->
                            val parts = myStr.split("-").map { it.toInt() }
                            val y = parts[0]
                            val m = parts[1]
                            val cal = Calendar.getInstance().apply { set(Calendar.MONTH, m - 1); set(Calendar.YEAR, y) }
                            val mName = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(cal.time)
                            DropdownMenuItem(
                                text = { Text(mName) },
                                onClick = {
                                    selectedMonth = m
                                    selectedYear = y
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                HorizontalDivider()

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = clearIncome, onCheckedChange = { clearIncome = it })
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Clear Income")
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = clearExpense, onCheckedChange = { clearExpense = it })
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Clear Expense")
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = clearWallets, onCheckedChange = { clearWallets = it })
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Reset Wallet Balances to 0")
                }
            }
        },
        confirmButton = {
            Button(
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                onClick = {
                    if (clearIncome || clearExpense || clearWallets) {
                        viewModel.clearSelectiveData(selectedMonth, selectedYear, clearIncome, clearExpense, clearWallets)
                        Toast.makeText(context, "Selected data cleared successfully.", Toast.LENGTH_SHORT).show()
                        onDismiss()
                    } else {
                        Toast.makeText(context, "Please select at least one data type to clear.", Toast.LENGTH_SHORT).show()
                    }
                }
            ) {
                Text("Confirm Clear")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

fun showPreRestoreDialog(
    context: android.content.Context,
    uri: android.net.Uri,
    summary: BackupSummary,
    backupService: BackupRestoreService,
    viewModel: FinanceViewModel,
    assetViewModel: AssetViewModel
) {
    val backupDateStr = summary.backupDate?.let { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(it) } ?: "Unknown"
    val latestDateStr = summary.latestTransactionDate?.let { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(it) } ?: "No Transactions"

    val handler = android.os.Handler(context.mainLooper)
    handler.post {
        androidx.appcompat.app.AlertDialog.Builder(context)
            .setTitle("Backup Restore Summary")
            .setMessage(
                "Backup Date: $backupDateStr\n" +
                        "Wallets: ${summary.walletCount}\n" +
                        "Assets: ${summary.assetCount}\n" +
                        "Shopping Lists: ${summary.marketListCount}\n" +
                        "Price Comparators: ${summary.comparatorListCount}\n" +
                        "Total Transactions: ${summary.transactionCount}\n" +
                        "Latest Transaction: $latestDateStr\n\n" +
                        "WARNING: Restoring will replace current app data with this backup file."
            )
            .setPositiveButton("Confirm Restore") { _, _ ->
                kotlinx.coroutines.CoroutineScope(Dispatchers.IO).launch {
                    val success = backupService.importFromJson(uri)
                    handler.post {
                        if (success) {
                            viewModel.reload()
                            assetViewModel.reload()
                            Toast.makeText(context, "Data successfully restored!", Toast.LENGTH_LONG).show()
                        } else {
                            Toast.makeText(context, "Restore failed.", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
