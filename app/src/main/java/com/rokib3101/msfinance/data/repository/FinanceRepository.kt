package com.rokib3101.msfinance.data.repository

import android.content.Context
import com.google.gson.reflect.TypeToken
import com.rokib3101.msfinance.data.local.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.runBlocking
import java.util.Calendar

class FinanceRepository(private val context: Context) {
    private val storage = JsonStorage(context)

    private val _transactions = MutableStateFlow<List<TransactionEntity>>(emptyList())
    val activeTransactionsFlow: StateFlow<List<TransactionEntity>> = _transactions.asStateFlow()

    private val _trashed = MutableStateFlow<List<TransactionEntity>>(emptyList())
    val trashedTransactionsFlow: StateFlow<List<TransactionEntity>> = _trashed.asStateFlow()

    private val _wallets = MutableStateFlow<List<WalletEntity>>(emptyList())
    val walletsFlow: StateFlow<List<WalletEntity>> = _wallets.asStateFlow()

    private val _categories = MutableStateFlow<List<CategoryEntity>>(emptyList())
    val categoriesFlow: StateFlow<List<CategoryEntity>> = _categories.asStateFlow()

    init {
        runBlocking(Dispatchers.IO) {
            loadAll()
        }
    }

    private suspend fun loadAll() {
        val txList = storage.readList("transactions", object : TypeToken<List<TransactionEntity>>() {})
        _transactions.value = txList.filter { !it.isDeleted }.sortedByDescending { it.date }
        _trashed.value = txList.filter { it.isDeleted }.sortedByDescending { it.deletedAt ?: it.date }

        _wallets.value = storage.readList("wallets", object : TypeToken<List<WalletEntity>>() {})
        _categories.value = storage.readList("categories", object : TypeToken<List<CategoryEntity>>() {})

        initDefaultWallets()
        initDefaultCategories()
    }

    suspend fun reload() {
        loadAll()
    }

    suspend fun initDefaultWallets() {
        if (_wallets.value.isEmpty()) {
            val defaults = listOf(
                WalletEntity("bank", "Bank", 0.0, "account_balance"),
                WalletEntity("cash", "Cash", 0.0, "money")
            )
            _wallets.value = defaults
            storage.writeList("wallets", defaults)
        }
    }

    suspend fun initDefaultCategories() {
        if (_categories.value.isEmpty()) {
            val defaults = listOf(
                CategoryEntity("inc_01_salary", "Salary", TransactionType.INCOME),
                CategoryEntity("inc_02_business", "Business", TransactionType.INCOME),
                CategoryEntity("exp_01_food", "Food", TransactionType.EXPENSE),
                CategoryEntity("exp_02_medicine", "Medicine", TransactionType.EXPENSE),
                CategoryEntity("exp_03_transport", "Transport", TransactionType.EXPENSE),
                CategoryEntity("exp_04_utilities", "Utilities", TransactionType.EXPENSE),
                CategoryEntity("exp_05_others", "Others", TransactionType.EXPENSE)
            )
            _categories.value = defaults
            storage.writeList("categories", defaults)
        }
    }

    private suspend fun saveTransactions(active: List<TransactionEntity>, trashed: List<TransactionEntity>) {
        _transactions.value = active.sortedByDescending { it.date }
        _trashed.value = trashed.sortedByDescending { it.deletedAt ?: it.date }
        storage.writeList("transactions", active + trashed)
    }

    suspend fun addCategory(category: CategoryEntity) {
        val updated = _categories.value + category
        _categories.value = updated
        storage.writeList("categories", updated)
    }

    suspend fun deleteCategory(id: String) {
        val updated = _categories.value.filter { it.id != id }
        _categories.value = updated
        storage.writeList("categories", updated)
    }

    suspend fun addWallet(wallet: WalletEntity) {
        val updated = _wallets.value + wallet
        _wallets.value = updated
        storage.writeList("wallets", updated)
    }

    suspend fun updateWallet(wallet: WalletEntity) {
        val updated = _wallets.value.map { if (it.id == wallet.id) wallet else it }
        _wallets.value = updated
        storage.writeList("wallets", updated)
    }

    suspend fun deleteWallet(walletId: String) {
        val allTxs = _transactions.value + _trashed.value
        val hasHistory = allTxs.any { it.walletId == walletId || it.toWalletId == walletId }
        if (hasHistory) {
            throw IllegalStateException("This wallet still has transaction history.")
        }
        val updated = _wallets.value.filter { it.id != walletId }
        _wallets.value = updated
        storage.writeList("wallets", updated)
    }

    suspend fun addTransaction(tx: TransactionEntity) {
        if (tx.amount <= 0 || !tx.amount.isFinite()) return
        commitTransaction(next = tx, previous = null)
    }

    suspend fun deleteTransaction(tx: TransactionEntity) {
        if (tx.isDeleted) return
        val updatedTx = tx.copy(isDeleted = true, deletedAt = System.currentTimeMillis())
        commitTransaction(next = updatedTx, previous = tx)
    }

    suspend fun restoreTransaction(tx: TransactionEntity) {
        if (!tx.isDeleted) return
        val updatedTx = tx.copy(isDeleted = false, deletedAt = null)
        commitTransaction(next = updatedTx, previous = tx)
    }

    suspend fun permanentDeleteTransaction(tx: TransactionEntity) {
        commitTransaction(next = null, previous = tx)
    }

    private suspend fun commitTransaction(next: TransactionEntity?, previous: TransactionEntity?, updateBalances: Boolean = true) {
        val active = _transactions.value.toMutableList()
        val trashed = _trashed.value.toMutableList()
        val wallets = _wallets.value.associateBy { it.id }.toMutableMap()

        fun applyDelta(walletId: String, delta: Double) {
            val w = wallets[walletId] ?: return
            wallets[walletId] = w.copy(balance = w.balance + delta)
        }

        if (updateBalances) {
            if (previous != null && !previous.isDeleted) {
                when (previous.type) {
                    TransactionType.INCOME -> applyDelta(previous.walletId, -previous.amount)
                    TransactionType.EXPENSE -> applyDelta(previous.walletId, previous.amount)
                    TransactionType.TRANSFER -> {
                        applyDelta(previous.walletId, previous.amount)
                        previous.toWalletId?.let { applyDelta(it, -previous.amount) }
                    }
                }
            }
            if (next != null && !next.isDeleted) {
                when (next.type) {
                    TransactionType.INCOME -> applyDelta(next.walletId, next.amount)
                    TransactionType.EXPENSE -> applyDelta(next.walletId, -next.amount)
                    TransactionType.TRANSFER -> {
                        applyDelta(next.walletId, -next.amount)
                        next.toWalletId?.let { applyDelta(it, next.amount) }
                    }
                }
            }
        }

        // Remove previous
        if (previous != null) {
            active.removeAll { it.id == previous.id }
            trashed.removeAll { it.id == previous.id }
        }

        // Add next
        if (next != null) {
            if (next.isDeleted) {
                trashed.add(next)
            } else {
                active.add(next)
            }
        }

        _wallets.value = wallets.values.toList()
        storage.writeList("wallets", _wallets.value)
        saveTransactions(active, trashed)
    }

    suspend fun emptyTrash() {
        val active = _transactions.value
        saveTransactions(active, emptyList())
    }

    suspend fun clearSelectiveData(month: Int? = null, year: Int? = null, clearIncome: Boolean = false, clearExpense: Boolean = false, clearWallets: Boolean = false) {
        val cal = Calendar.getInstance()
        val active = _transactions.value.toMutableList()
        val trashed = _trashed.value.toMutableList()

        val toDelete = mutableSetOf<String>()
        for (tx in active + trashed) {
            cal.timeInMillis = tx.date
            val m = cal.get(Calendar.MONTH) + 1
            val y = cal.get(Calendar.YEAR)
            val match = (month == null || year == null) || (m == month && y == year)
            if (!match) continue

            if (tx.type == TransactionType.INCOME && clearIncome) toDelete.add(tx.id)
            if (tx.type == TransactionType.EXPENSE && clearExpense) toDelete.add(tx.id)
            if (tx.type == TransactionType.TRANSFER && clearWallets) toDelete.add(tx.id)
        }

        val remainingActive = active.filter { !toDelete.contains(it.id) }
        val remainingTrashed = trashed.filter { !toDelete.contains(it.id) }

        if (clearWallets) {
            val resetWallets = _wallets.value.map { it.copy(balance = 0.0) }
            _wallets.value = resetWallets
            storage.writeList("wallets", resetWallets)
        }

        saveTransactions(remainingActive, remainingTrashed)
    }
}
