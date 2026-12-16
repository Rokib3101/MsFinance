package com.rokib3101.msfinance.data.backup

import android.content.ContentResolver
import android.net.Uri
import com.rokib3101.msfinance.data.model.Asset
import com.rokib3101.msfinance.data.model.Transaction
import com.rokib3101.msfinance.data.model.TransactionType
import com.rokib3101.msfinance.data.model.newId
import com.rokib3101.msfinance.data.repo.AssetRepository
import com.rokib3101.msfinance.data.repo.FinanceRepository
import com.rokib3101.msfinance.data.repo.ShoppingRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Moves data in and out of user-chosen files (Storage Access Framework URIs). */
class BackupManager(
    private val resolver: ContentResolver,
    private val finance: FinanceRepository,
    private val assets: AssetRepository,
    private val shopping: ShoppingRepository
) {
    // ---- Suggested file names -------------------------------------------------------------

    fun fullBackupName() = "ms_finance_backup_${stamp()}.json"
    fun transactionsCsvName() = "ms_finance_transactions_${stamp()}.csv"
    fun assetsCsvName() = "ms_finance_assets_${stamp()}.csv"
    fun shoppingName() = "ms_finance_shopping_${stamp()}.json"
    fun comparatorName() = "ms_finance_comparator_${stamp()}.json"

    private fun stamp() = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())

    // ---- Export ---------------------------------------------------------------------------

    suspend fun exportFullBackup(uri: Uri): Boolean = writeText(uri) {
        BackupCodec.encodeFull(
            transactions = finance.transactions.value,
            wallets = finance.wallets.value,
            categories = finance.categories.value,
            assets = assets.assets.value,
            marketLists = shopping.marketLists.value,
            marketItems = shopping.marketItems.value,
            comparatorLists = shopping.comparatorLists.value,
            comparatorItems = shopping.comparatorItems.value
        )
    }

    suspend fun exportTransactionsCsv(uri: Uri): Boolean = writeText(uri) {
        val sb = StringBuilder()
        sb.appendLine("--- TRANSACTIONS ---")
        sb.appendLine("ID,Amount,Type,Category,Date,WalletID,Note,IsDeleted,ToWalletID")
        for (t in finance.transactions.value.filter { !it.isDeleted }.sortedBy { it.date }) {
            sb.appendLine(
                Csv.row(
                    t.id, t.amount, t.type.name, t.category, BackupCodec.formatDate(t.date),
                    t.walletId, t.note, t.isDeleted, t.toWalletId.orEmpty()
                )
            )
        }
        sb.toString()
    }

    suspend fun exportAssetsCsv(uri: Uri): Boolean = writeText(uri) { assetsCsv() }

    suspend fun exportShopping(uri: Uri): Boolean = writeText(uri) {
        BackupCodec.encodeShopping(shopping.marketLists.value, shopping.marketItems.value)
    }

    suspend fun exportComparator(uri: Uri): Boolean = writeText(uri) {
        BackupCodec.encodeComparator(shopping.comparatorLists.value, shopping.comparatorItems.value)
    }

    private fun assetsCsv(): String {
        val sb = StringBuilder()
        sb.appendLine("--- ASSETS ---")
        sb.appendLine("ID,Name,Amount,LastModified")
        for (a in assets.assets.value) {
            sb.appendLine(Csv.row(a.id, a.name, a.amount, BackupCodec.formatDate(a.lastModified)))
        }
        return sb.toString()
    }

    // ---- Import ---------------------------------------------------------------------------

    /** Reads a full backup and describes what it contains, without changing anything. */
    suspend fun analyze(uri: Uri): BackupSummary? {
        val data = readBackup(uri) ?: return null
        return BackupCodec.summarize(data)
    }

    /** Replaces the sections present in the backup file. Returns false if the file is unusable. */
    suspend fun restoreFullBackup(uri: Uri): Boolean {
        val data = readBackup(uri) ?: return false
        return try {
            finance.replaceAll(data.transactions, data.wallets, data.categories)
            data.assets?.let { assets.replaceAll(it) }
            data.marketLists?.let { b -> shopping.replaceMarket(b.map { it.list }, b.flatMap { it.items }) }
            data.comparatorLists?.let { b -> shopping.replaceComparator(b.map { it.list }, b.flatMap { it.items }) }
            true
        } catch (_: Exception) {
            false
        }
    }

    /** Adds new transactions from CSV. Returns how many were added, or null if the file is unusable. */
    suspend fun importTransactionsCsv(uri: Uri): Int? {
        val text = readText(uri) ?: return null
        val parsed = mutableListOf<Transaction>()
        var inSection = false
        for (row in Csv.parse(text)) {
            val first = row.firstOrNull()?.trim().orEmpty()
            if (first.startsWith("--- TRANSACTIONS")) { inSection = true; continue }
            if (first.startsWith("---")) { inSection = false; continue }
            if (!inSection || first.isEmpty() || first == "ID" || row.size < 8) continue
            val amount = row[1].trim().toDoubleOrNull() ?: continue
            parsed += Transaction(
                id = first.ifEmpty { newId() },
                amount = amount,
                type = runCatching { TransactionType.valueOf(row[2].trim()) }.getOrDefault(TransactionType.EXPENSE),
                category = row[3],
                date = BackupCodec.parseDate(row[4]) ?: System.currentTimeMillis(),
                walletId = row[5].ifEmpty { "cash" },
                note = row[6],
                isDeleted = row[7].trim().toBoolean(),
                toWalletId = row.getOrNull(8)?.trim()?.ifEmpty { null }
            )
        }
        return try {
            finance.importTransactions(parsed)
        } catch (_: Exception) {
            null
        }
    }

    suspend fun importAssetsCsv(uri: Uri): Int? {
        val text = readText(uri) ?: return null
        val parsed = mutableListOf<Asset>()
        for (row in Csv.parse(text)) {
            val first = row.firstOrNull()?.trim().orEmpty()
            if (first.startsWith("---") || first.isEmpty() || first == "ID" || row.size < 4) continue
            val amount = row[2].trim().toDoubleOrNull() ?: continue
            parsed += Asset(
                id = first.ifEmpty { newId() },
                name = row[1],
                amount = amount,
                lastModified = BackupCodec.parseDate(row[3]) ?: System.currentTimeMillis()
            )
        }
        return try {
            assets.import(parsed)
        } catch (_: Exception) {
            null
        }
    }

    /** Adds shopping lists from a JSON file next to the existing ones. Returns lists added. */
    suspend fun importShopping(uri: Uri): Int? {
        val bundles = readBackup(uri)?.marketLists ?: return null
        return try {
            shopping.appendMarket(bundles.map { it.list }, bundles.flatMap { it.items })
            bundles.size
        } catch (_: Exception) {
            null
        }
    }

    suspend fun importComparator(uri: Uri): Int? {
        val bundles = readBackup(uri)?.comparatorLists ?: return null
        return try {
            shopping.appendComparator(bundles.map { it.list }, bundles.flatMap { it.items })
            bundles.size
        } catch (_: Exception) {
            null
        }
    }

    // ---- IO helpers -----------------------------------------------------------------------

    private suspend fun readBackup(uri: Uri): BackupData? =
        readText(uri)?.let { BackupCodec.decode(it) }

    private suspend fun readText(uri: Uri): String? = withContext(Dispatchers.IO) {
        try {
            resolver.openInputStream(uri)?.use { it.bufferedReader(Charsets.UTF_8).readText() }
        } catch (_: Exception) {
            null
        }
    }

    private suspend fun writeText(uri: Uri, content: () -> String): Boolean = withContext(Dispatchers.IO) {
        try {
            val text = content()
            // "wt" truncates, so a shorter file never keeps stale bytes from an earlier one.
            resolver.openOutputStream(uri, "wt")?.use { it.write(text.toByteArray(Charsets.UTF_8)) } != null
        } catch (_: Exception) {
            false
        }
    }
}
