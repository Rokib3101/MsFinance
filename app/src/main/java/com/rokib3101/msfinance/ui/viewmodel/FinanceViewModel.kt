package com.rokib3101.msfinance.ui.viewmodel

import androidx.lifecycle.viewModelScope
import com.rokib3101.msfinance.data.model.Category
import com.rokib3101.msfinance.data.model.Transaction
import com.rokib3101.msfinance.data.model.TransactionType
import com.rokib3101.msfinance.data.model.Wallet
import com.rokib3101.msfinance.data.repo.FinanceRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class FinanceViewModel(private val repo: FinanceRepository) : BaseViewModel() {

    val activeTransactions: StateFlow<List<Transaction>> = repo.transactions
        .map { all -> all.filter { !it.isDeleted }.sortedByDescending { it.date } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val trashedTransactions: StateFlow<List<Transaction>> = repo.transactions
        .map { all -> all.filter { it.isDeleted }.sortedByDescending { it.deletedAt ?: it.date } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val wallets: StateFlow<List<Wallet>> = repo.wallets
    val categories: StateFlow<List<Category>> = repo.categories

    fun addTransaction(tx: Transaction, onSaved: () -> Unit = {}) =
        launchSafely(onSuccess = onSaved) { repo.addTransaction(tx) }

    fun trashTransaction(id: String) = launchSafely { repo.trashTransaction(id) }
    fun restoreTransaction(id: String) = launchSafely { repo.restoreTransaction(id) }
    fun deleteForever(id: String) = launchSafely { repo.deleteTransactionForever(id) }
    fun emptyTrash() = launchSafely { repo.emptyTrash() }

    fun addWallet(name: String, balance: Double) =
        launchSafely { repo.addWallet(name, balance) }

    fun updateWallet(id: String, name: String, balance: Double) =
        launchSafely { repo.updateWallet(id, name, balance) }

    fun deleteWallet(id: String) =
        launchSafely(onSuccess = { post("Wallet deleted.") }) { repo.deleteWallet(id) }

    fun addCategory(name: String, type: TransactionType) =
        launchSafely { repo.addCategory(name, type) }

    fun deleteCategory(id: String) = launchSafely { repo.deleteCategory(id) }

    fun clearData(month: Int?, year: Int?, income: Boolean, expense: Boolean, resetWallets: Boolean) =
        launchSafely(onSuccess = { post("Selected data cleared.") }) {
            repo.clearData(month, year, income, expense, resetWallets)
        }
}
