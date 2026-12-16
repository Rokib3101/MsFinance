package com.rokib3101.msfinance.data.repo

import com.rokib3101.msfinance.core.storage.jsonStore
import com.rokib3101.msfinance.data.model.Category
import com.rokib3101.msfinance.data.model.DefaultData
import com.rokib3101.msfinance.data.model.Transaction
import com.rokib3101.msfinance.data.model.TransactionType
import com.rokib3101.msfinance.data.model.Wallet
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.File

/** Thrown for problems the user can fix; the message is shown to them as-is. */
class UserFacingException(message: String) : Exception(message)

/**
 * Transactions, wallets and categories. Every change is applied under one mutex and persisted
 * before the new state is published, so wallet balances and transactions can never disagree.
 */
class FinanceRepository(dir: File) {
    private val txStore = jsonStore<Transaction>(File(dir, "transactions.json"))
    private val walletStore = jsonStore<Wallet>(File(dir, "wallets.json"))
    private val categoryStore = jsonStore<Category>(File(dir, "categories.json"))
    private val mutex = Mutex()

    private val _transactions = MutableStateFlow<List<Transaction>>(emptyList())
    /** Every transaction, including trashed ones. */
    val transactions: StateFlow<List<Transaction>> = _transactions.asStateFlow()

    private val _wallets = MutableStateFlow<List<Wallet>>(emptyList())
    val wallets: StateFlow<List<Wallet>> = _wallets.asStateFlow()

    private val _categories = MutableStateFlow<List<Category>>(emptyList())
    val categories: StateFlow<List<Category>> = _categories.asStateFlow()

    /** Loads everything from disk and seeds default wallets/categories on first run. */
    suspend fun load() = mutex.withLock {
        val txs = txStore.read().map { it.normalized() }
        var wallets = walletStore.read()
        var categories = categoryStore.read()
        if (wallets.isEmpty()) {
            wallets = DefaultData.wallets
            walletStore.write(wallets)
        }
        if (categories.isEmpty()) {
            categories = DefaultData.categories
            categoryStore.write(categories)
        }
        _transactions.value = txs
        _wallets.value = wallets
        _categories.value = categories
    }

    // ---- Transactions ---------------------------------------------------------------------

    suspend fun addTransaction(tx: Transaction) = mutex.withLock {
        if (!tx.amount.isFinite() || tx.amount <= 0) throw UserFacingException("Please enter a valid amount.")
        val wallets = _wallets.value
        if (wallets.none { it.id == tx.walletId }) throw UserFacingException("Please select a wallet.")
        if (tx.type == TransactionType.TRANSFER) {
            val to = tx.toWalletId
            if (to == null || wallets.none { it.id == to }) throw UserFacingException("Please select the destination wallet.")
            if (to == tx.walletId) throw UserFacingException("Choose two different wallets for a transfer.")
        }
        commit(previous = null, next = tx.copy(isDeleted = false, deletedAt = null))
    }

    /** Moves a transaction to the trash and gives its amount back to the wallet(s). */
    suspend fun trashTransaction(id: String) = mutex.withLock {
        val tx = find(id) ?: return@withLock
        if (tx.isDeleted) return@withLock
        commit(previous = tx, next = tx.copy(isDeleted = true, deletedAt = System.currentTimeMillis()))
    }

    suspend fun restoreTransaction(id: String) = mutex.withLock {
        val tx = find(id) ?: return@withLock
        if (!tx.isDeleted) return@withLock
        commit(previous = tx, next = tx.copy(isDeleted = false, deletedAt = null))
    }

    suspend fun deleteTransactionForever(id: String) = mutex.withLock {
        val tx = find(id) ?: return@withLock
        commit(previous = tx, next = null)
    }

    suspend fun emptyTrash() = mutex.withLock {
        val remaining = _transactions.value.filterNot { it.isDeleted }
        txStore.write(remaining)
        _transactions.value = remaining
    }

    private fun find(id: String) = _transactions.value.firstOrNull { it.id == id }

    /** Must be called with [mutex] held. */
    private suspend fun commit(previous: Transaction?, next: Transaction?) {
        var wallets = _wallets.value
        if (previous != null) wallets = Ledger.apply(wallets, previous, reverse = true)
        if (next != null) wallets = Ledger.apply(wallets, next)

        var txs = _transactions.value
        if (previous != null) txs = txs.filterNot { it.id == previous.id }
        if (next != null) txs = txs + next

        // Persist first, publish second.
        walletStore.write(wallets)
        txStore.write(txs)
        _wallets.value = wallets
        _transactions.value = txs
    }

    /**
     * Permanently removes transactions matching the scope. Wallet balances are left alone,
     * except when [resetWallets] is set: transfers are removed and every balance becomes 0.
     */
    suspend fun clearData(
        month: Int?,
        year: Int?,
        clearIncome: Boolean,
        clearExpense: Boolean,
        resetWallets: Boolean
    ) = mutex.withLock {
        val inScope: (Transaction) -> Boolean = { tx ->
            (month == null || year == null) || Ledger.isInMonth(tx.date, month, year)
        }
        val remove: (Transaction) -> Boolean = { tx ->
            inScope(tx) && when (tx.type) {
                TransactionType.INCOME -> clearIncome
                TransactionType.EXPENSE -> clearExpense
                TransactionType.TRANSFER -> resetWallets
            }
        }
        val remaining = _transactions.value.filterNot(remove)
        if (resetWallets) {
            val zeroed = _wallets.value.map { it.copy(balance = 0.0) }
            walletStore.write(zeroed)
            _wallets.value = zeroed
        }
        txStore.write(remaining)
        _transactions.value = remaining
    }

    // ---- Wallets --------------------------------------------------------------------------

    suspend fun addWallet(name: String, balance: Double) = mutex.withLock {
        val clean = name.trim()
        if (clean.isEmpty()) throw UserFacingException("Wallet name is required.")
        if (_wallets.value.any { it.name.equals(clean, ignoreCase = true) }) {
            throw UserFacingException("A wallet named \"$clean\" already exists.")
        }
        saveWallets(_wallets.value + Wallet(name = clean, balance = balance))
    }

    suspend fun updateWallet(id: String, name: String, balance: Double) = mutex.withLock {
        val clean = name.trim()
        if (clean.isEmpty()) throw UserFacingException("Wallet name is required.")
        if (_wallets.value.any { it.id != id && it.name.equals(clean, ignoreCase = true) }) {
            throw UserFacingException("A wallet named \"$clean\" already exists.")
        }
        saveWallets(_wallets.value.map { if (it.id == id) it.copy(name = clean, balance = balance) else it })
    }

    suspend fun deleteWallet(id: String) = mutex.withLock {
        if (_transactions.value.any { it.walletId == id || it.toWalletId == id }) {
            throw UserFacingException("This wallet still has transaction history.")
        }
        saveWallets(_wallets.value.filterNot { it.id == id })
    }

    private suspend fun saveWallets(list: List<Wallet>) {
        walletStore.write(list)
        _wallets.value = list
    }

    // ---- Categories -----------------------------------------------------------------------

    suspend fun addCategory(name: String, type: TransactionType) = mutex.withLock {
        val clean = name.trim()
        if (clean.isEmpty()) throw UserFacingException("Category name is required.")
        if (_categories.value.any { it.type == type && it.name.equals(clean, ignoreCase = true) }) {
            throw UserFacingException("This category already exists.")
        }
        saveCategories(_categories.value + Category(name = clean, type = type))
    }

    suspend fun deleteCategory(id: String) = mutex.withLock {
        saveCategories(_categories.value.filterNot { it.id == id })
    }

    private suspend fun saveCategories(list: List<Category>) {
        categoryStore.write(list)
        _categories.value = list
    }

    // ---- Backup support -------------------------------------------------------------------

    /** Replaces the given sections (null = leave unchanged). Used by "restore backup". */
    suspend fun replaceAll(
        transactions: List<Transaction>?,
        wallets: List<Wallet>?,
        categories: List<Category>?
    ) = mutex.withLock {
        if (transactions != null) {
            val clean = transactions.map { it.normalized() }
            txStore.write(clean)
            _transactions.value = clean
        }
        if (wallets != null) {
            val list = wallets.ifEmpty { DefaultData.wallets }
            walletStore.write(list)
            _wallets.value = list
        }
        if (categories != null) {
            val list = categories.ifEmpty { DefaultData.categories }
            categoryStore.write(list)
            _categories.value = list
        }
    }

    /** Adds transactions whose ids are not present yet. Balances are not touched. Returns count added. */
    suspend fun importTransactions(incoming: List<Transaction>): Int = mutex.withLock {
        val known = _transactions.value.map { it.id }.toHashSet()
        val fresh = incoming.map { it.normalized() }.filter { known.add(it.id) }
        if (fresh.isNotEmpty()) {
            val all = _transactions.value + fresh
            txStore.write(all)
            _transactions.value = all
        }
        fresh.size
    }

    @Suppress("USELESS_ELVIS", "SENSELESS_COMPARISON")
    private fun Transaction.normalized(): Transaction =
        // Gson can leave these null when a file was hand-edited or written by an older build.
        if (type == null || category == null || note == null || id == null) {
            copy(
                id = id ?: com.rokib3101.msfinance.data.model.newId(),
                type = type ?: TransactionType.EXPENSE,
                category = category ?: "",
                note = note ?: ""
            )
        } else this
}
