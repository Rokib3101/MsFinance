package com.rokib3101.msfinance.ui.finance

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Publish
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rokib3101.msfinance.core.format.Bangla
import com.rokib3101.msfinance.core.security.BiometricAuth
import com.rokib3101.msfinance.core.security.PinHasher
import com.rokib3101.msfinance.data.backup.BackupSummary
import com.rokib3101.msfinance.data.repo.Ledger
import com.rokib3101.msfinance.ui.components.AppTopBar
import com.rokib3101.msfinance.ui.components.CollectMessages
import com.rokib3101.msfinance.ui.components.ConfirmDialog
import com.rokib3101.msfinance.ui.components.DropdownField
import com.rokib3101.msfinance.ui.components.FormDialog
import com.rokib3101.msfinance.ui.components.SectionLabel
import com.rokib3101.msfinance.ui.components.SettingItem
import com.rokib3101.msfinance.ui.components.SettingsGroup
import com.rokib3101.msfinance.ui.theme.ExpenseRed
import com.rokib3101.msfinance.ui.viewmodel.BackupViewModel
import com.rokib3101.msfinance.ui.viewmodel.FinanceViewModel
import com.rokib3101.msfinance.ui.viewmodel.SettingsViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun FinanceSettingsScreen(
    finance: FinanceViewModel,
    backup: BackupViewModel,
    settings: SettingsViewModel,
    onWallets: () -> Unit,
    onCategories: () -> Unit,
    onTrash: () -> Unit,
    onBack: () -> Unit
) {
    CollectMessages(backup.messages)
    CollectMessages(finance.messages)
    val context = LocalContext.current

    val isPinSet by settings.isPinSet.collectAsStateWithLifecycle()
    val biometricOn by settings.biometricEnabled.collectAsStateWithLifecycle()
    val pendingRestore by backup.pendingRestore.collectAsStateWithLifecycle()
    val biometricAvailable = remember { BiometricAuth.isAvailable(context) }

    var showSetPin by remember { mutableStateOf(false) }
    var showRemovePin by remember { mutableStateOf(false) }
    var showClear by remember { mutableStateOf(false) }

    val exportJson = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        uri?.let(backup::exportFull)
    }
    val importJson = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let(backup::inspectBackup)
    }
    val exportTxCsv = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        uri?.let(backup::exportTransactionsCsv)
    }
    val importTxCsv = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let(backup::importTransactionsCsv)
    }
    val exportAssetsCsv = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        uri?.let(backup::exportAssetsCsv)
    }
    val importAssetsCsv = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let(backup::importAssetsCsv)
    }

    Scaffold(topBar = { AppTopBar("Finance Settings", onBack = onBack) }) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SectionLabel("Management")
            SettingsGroup {
                SettingItem("Wallets", Icons.Default.AccountBalanceWallet, onClick = onWallets)
                HorizontalDivider()
                SettingItem("Categories", Icons.Default.Category, onClick = onCategories)
                HorizontalDivider()
                SettingItem("Trash", Icons.Default.Delete, onClick = onTrash)
            }

            SectionLabel("Security")
            SettingsGroup {
                SettingItem(
                    title = "App PIN Lock",
                    subtitle = if (isPinSet) "PIN is active" else "No PIN set",
                    icon = Icons.Default.Lock,
                    trailing = {
                        Button(onClick = { if (isPinSet) showRemovePin = true else showSetPin = true }) {
                            Text(if (isPinSet) "Remove" else "Set PIN")
                        }
                    }
                )
                if (isPinSet) {
                    HorizontalDivider()
                    SettingItem(
                        title = "Biometric Unlock",
                        subtitle = if (biometricAvailable) null else "Not available on this device",
                        icon = Icons.Default.Fingerprint,
                        trailing = {
                            Switch(
                                checked = biometricOn,
                                enabled = biometricAvailable,
                                onCheckedChange = { settings.lock.setBiometricEnabled(it) }
                            )
                        }
                    )
                }
            }

            SectionLabel("Backup, Export & Import")
            SettingsGroup {
                SettingItem(
                    "Export full backup", Icons.Default.FileDownload,
                    subtitle = "Everything: transactions, wallets, assets, lists (JSON)",
                    onClick = { exportJson.launch(backup.fullBackupName()) }
                )
                HorizontalDivider()
                SettingItem(
                    "Restore from backup", Icons.Default.FileOpen,
                    subtitle = "Replaces current data with a JSON backup",
                    onClick = { importJson.launch(arrayOf("*/*")) }
                )
                HorizontalDivider()
                SettingItem(
                    "Export transactions (CSV)", Icons.Default.TableChart,
                    onClick = { exportTxCsv.launch(backup.transactionsCsvName()) }
                )
                HorizontalDivider()
                SettingItem(
                    "Import transactions (CSV)", Icons.Default.UploadFile,
                    subtitle = "Adds missing transactions; wallet balances are not changed",
                    onClick = { importTxCsv.launch(arrayOf("text/*", "*/*")) }
                )
                HorizontalDivider()
                SettingItem(
                    "Export assets (CSV)", Icons.Default.AccountBalance,
                    onClick = { exportAssetsCsv.launch(backup.assetsCsvName()) }
                )
                HorizontalDivider()
                SettingItem(
                    "Import assets (CSV)", Icons.Default.Publish,
                    onClick = { importAssetsCsv.launch(arrayOf("text/*", "*/*")) }
                )
            }

            SectionLabel("Data Erasure", destructive = true)
            SettingsGroup {
                SettingItem(
                    title = "Clear transaction data",
                    subtitle = "Selectively remove income, expense or transfer history",
                    icon = Icons.Default.DeleteForever,
                    iconTint = ExpenseRed,
                    titleColor = ExpenseRed,
                    onClick = { showClear = true }
                )
            }
        }
    }

    if (showSetPin) {
        SetPinDialog(
            onDismiss = { showSetPin = false },
            onConfirm = { pin ->
                if (settings.lock.setPin(pin)) {
                    Toast.makeText(context, "PIN set.", Toast.LENGTH_SHORT).show()
                }
                showSetPin = false
            }
        )
    }
    if (showRemovePin) {
        ConfirmDialog(
            title = "Remove PIN?",
            message = "The app will open without asking for a PIN.",
            confirmLabel = "Remove",
            onConfirm = {
                settings.lock.removePin()
                showRemovePin = false
                Toast.makeText(context, "PIN removed.", Toast.LENGTH_SHORT).show()
            },
            onDismiss = { showRemovePin = false }
        )
    }
    if (showClear) {
        ClearDataDialog(
            finance = finance,
            onDismiss = { showClear = false }
        )
    }
    pendingRestore?.let { pending ->
        RestoreDialog(
            summary = pending.summary,
            onConfirm = backup::confirmRestore,
            onDismiss = backup::cancelRestore
        )
    }
}

@Composable
private fun SetPinDialog(onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    var pin by remember { mutableStateOf("") }
    var again by remember { mutableStateOf("") }
    val valid = PinHasher.isValidPin(pin) && pin == again
    FormDialog(
        title = "Set 4-digit PIN",
        confirmLabel = "Save PIN",
        confirmEnabled = valid,
        onConfirm = { onConfirm(pin) },
        onDismiss = onDismiss
    ) {
        val options = KeyboardOptions(keyboardType = KeyboardType.NumberPassword)
        OutlinedTextField(
            value = pin,
            onValueChange = { v -> if (v.length <= PinHasher.PIN_LENGTH && v.all { it.isDigit() }) pin = v },
            label = { Text("New PIN") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = options,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = again,
            onValueChange = { v -> if (v.length <= PinHasher.PIN_LENGTH && v.all { it.isDigit() }) again = v },
            label = { Text("Confirm PIN") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = options,
            isError = again.length == PinHasher.PIN_LENGTH && pin != again,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

private data class ClearScope(val label: String, val month: Int?, val year: Int?)

@Composable
private fun ClearDataDialog(finance: FinanceViewModel, onDismiss: () -> Unit) {
    val transactions by finance.activeTransactions.collectAsStateWithLifecycle()
    val scopes = remember(transactions) {
        val fmt = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
        listOf(ClearScope("All months", null, null)) +
            Ledger.monthsWithData(transactions).map {
                val cal = Calendar.getInstance().apply { clear(); set(it.year, it.month - 1, 1) }
                ClearScope(fmt.format(cal.time), it.month, it.year)
            }
    }
    var scope by remember { mutableStateOf(scopes.first()) }
    var income by remember { mutableStateOf(false) }
    var expense by remember { mutableStateOf(false) }
    var reset by remember { mutableStateOf(false) }
    var confirming by remember { mutableStateOf(false) }

    if (!confirming) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Clear transaction data") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Choose what to permanently delete.", fontSize = 13.sp)
                    DropdownField(
                        label = "Time range",
                        selectedText = scope.label,
                        items = scopes,
                        itemText = { it.label },
                        onSelected = { scope = it }
                    )
                    CheckRow("Income transactions", income) { income = it }
                    CheckRow("Expense transactions", expense) { expense = it }
                    CheckRow("Transfers, and reset all wallet balances to 0", reset) { reset = it }
                    Text(
                        "Wallet balances stay as they are unless the last option is selected.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { confirming = true },
                    enabled = income || expense || reset,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Continue") }
            },
            dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
        )
    } else {
        ConfirmDialog(
            title = "Are you sure?",
            message = "This permanently deletes the selected data for ${scope.label.lowercase()}. This can't be undone.",
            confirmLabel = "Delete",
            onConfirm = {
                finance.clearData(scope.month, scope.year, income, expense, reset)
                onDismiss()
            },
            onDismiss = onDismiss
        )
    }
}

@Composable
private fun CheckRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked = checked, onCheckedChange = onChange)
        Spacer(Modifier.width(4.dp))
        Text(label, fontSize = 14.sp)
    }
}

@Composable
private fun RestoreDialog(summary: BackupSummary, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    fun date(millis: Long?, pattern: String) =
        millis?.let { Bangla.digits(SimpleDateFormat(pattern, Locale.getDefault()).format(Date(it))) }
    val lines = listOf(
        "Backup date" to (date(summary.backupDate, "dd MMM yyyy, hh:mm a") ?: "Unknown"),
        "Transactions" to Bangla.digits(summary.transactionCount.toString()),
        "In trash" to Bangla.digits(summary.trashedCount.toString()),
        "Latest transaction" to (date(summary.latestTransactionDate, "dd MMM yyyy") ?: "None"),
        "Wallets" to Bangla.digits(summary.walletCount.toString()),
        "Categories" to Bangla.digits(summary.categoryCount.toString()),
        "Assets" to Bangla.digits(summary.assetCount.toString()),
        "Shopping lists" to Bangla.digits(summary.marketListCount.toString()),
        "Price comparisons" to Bangla.digits(summary.comparatorListCount.toString())
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Restore this backup?") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                lines.forEach { (label, value) ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
                        Text(value, fontSize = 14.sp)
                    }
                }
                Spacer(Modifier.padding(top = 8.dp))
                Text(
                    "Restoring replaces the data currently in the app with the contents of this file.",
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 13.sp
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) { Text("Restore") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
