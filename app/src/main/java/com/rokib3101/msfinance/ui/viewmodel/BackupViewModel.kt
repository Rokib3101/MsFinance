package com.rokib3101.msfinance.ui.viewmodel

import android.net.Uri
import com.rokib3101.msfinance.data.backup.BackupManager
import com.rokib3101.msfinance.data.backup.BackupSummary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** A backup file the user picked, waiting for confirmation before it replaces current data. */
data class PendingRestore(val uri: Uri, val summary: BackupSummary)

class BackupViewModel(private val backup: BackupManager) : BaseViewModel() {

    private val _pendingRestore = MutableStateFlow<PendingRestore?>(null)
    val pendingRestore: StateFlow<PendingRestore?> = _pendingRestore.asStateFlow()

    fun fullBackupName() = backup.fullBackupName()
    fun transactionsCsvName() = backup.transactionsCsvName()
    fun assetsCsvName() = backup.assetsCsvName()
    fun shoppingName() = backup.shoppingName()
    fun comparatorName() = backup.comparatorName()

    fun exportFull(uri: Uri) = export(uri, "Backup saved.") { backup.exportFullBackup(it) }
    fun exportTransactionsCsv(uri: Uri) = export(uri, "Transactions exported.") { backup.exportTransactionsCsv(it) }
    fun exportAssetsCsv(uri: Uri) = export(uri, "Assets exported.") { backup.exportAssetsCsv(it) }
    fun exportShopping(uri: Uri) = export(uri, "Shopping lists exported.") { backup.exportShopping(it) }
    fun exportComparator(uri: Uri) = export(uri, "Price comparisons exported.") { backup.exportComparator(it) }

    private fun export(uri: Uri, success: String, action: suspend (Uri) -> Boolean) {
        launchSafely {
            post(if (action(uri)) success else "Export failed.")
        }
    }

    fun inspectBackup(uri: Uri) = launchSafely {
        val summary = backup.analyze(uri)
        if (summary == null) post("Invalid or unsupported backup file.")
        else _pendingRestore.value = PendingRestore(uri, summary)
    }

    fun cancelRestore() {
        _pendingRestore.value = null
    }

    fun confirmRestore() {
        val pending = _pendingRestore.value ?: return
        _pendingRestore.value = null
        launchSafely {
            post(if (backup.restoreFullBackup(pending.uri)) "Data restored." else "Restore failed.")
        }
    }

    fun importTransactionsCsv(uri: Uri) = launchSafely {
        val added = backup.importTransactionsCsv(uri)
        post(if (added == null) "CSV import failed." else "Imported $added new transaction(s).")
    }

    fun importAssetsCsv(uri: Uri) = launchSafely {
        val added = backup.importAssetsCsv(uri)
        post(if (added == null) "Assets import failed." else "Imported $added new asset(s).")
    }

    fun importShopping(uri: Uri) = launchSafely {
        val added = backup.importShopping(uri)
        post(if (added == null) "No shopping lists found in that file." else "Imported $added shopping list(s).")
    }

    fun importComparator(uri: Uri) = launchSafely {
        val added = backup.importComparator(uri)
        post(if (added == null) "No price comparisons found in that file." else "Imported $added comparison list(s).")
    }
}
