package com.rokib3101.msfinance.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rokib3101.msfinance.data.local.CategoryEntity
import com.rokib3101.msfinance.data.local.TransactionEntity
import com.rokib3101.msfinance.data.local.TransactionType
import com.rokib3101.msfinance.data.local.WalletEntity
import com.rokib3101.msfinance.data.repository.FinanceRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar

class FinanceViewModel(private val repository: FinanceRepository) : ViewModel() {

    val activeTransactions: StateFlow<List<TransactionEntity>> = repository.activeTransactionsFlow

    val trashedTransactions: StateFlow<List<TransactionEntity>> = repository.trashedTransactionsFlow

    val wallets: StateFlow<List<WalletEntity>> = repository.walletsFlow

    val categories: StateFlow<List<CategoryEntity>> = repository.categoriesFlow

    init {
        viewModelScope.launch {
            repository.initDefaultWallets()
            repository.initDefaultCategories()
        }
    }

    fun getCategoriesByType(type: TransactionType): List<CategoryEntity> {
        return categories.value.filter { it.type == type }
    }

    fun getTransactionsForMonth(month: Int, year: Int): List<TransactionEntity> {
        val cal = Calendar.getInstance()
        return activeTransactions.value.filter { tx ->
            cal.timeInMillis = tx.date
            cal.get(Calendar.MONTH) + 1 == month && cal.get(Calendar.YEAR) == year
        }.sortedByDescending { it.date }
    }

    fun getMonthlyTotal(type: TransactionType, month: Int, year: Int): Double {
        val txs = getTransactionsForMonth(month, year)
        return txs.filter { it.type == type }.sumOf { it.amount }
    }

    fun getCategoryData(type: TransactionType, month: Int, year: Int): Map<String, Double> {
        val txs = getTransactionsForMonth(month, year).filter { it.type == type }
        val map = mutableMapOf<String, Double>()
        for (tx in txs) {
            map[tx.category] = (map[tx.category] ?: 0.0) + tx.amount
        }
        return map
    }

    fun getAllMonthlyFinancialHealth(): List<Map<String, Any>> {
        val cal = Calendar.getInstance()
        val monthYearSet = mutableSetOf<Pair<Int, Int>>()

        val nowMonth = cal.get(Calendar.MONTH) + 1
        val nowYear = cal.get(Calendar.YEAR)
        monthYearSet.add(Pair(nowMonth, nowYear))

        for (tx in activeTransactions.value) {
            cal.timeInMillis = tx.date
            monthYearSet.add(Pair(cal.get(Calendar.MONTH) + 1, cal.get(Calendar.YEAR)))
        }

        val sortedList = monthYearSet.sortedWith(compareByDescending<Pair<Int, Int>> { it.second }.thenByDescending { it.first })

        return sortedList.map { (m, y) ->
            val inc = getMonthlyTotal(TransactionType.INCOME, m, y)
            val exp = getMonthlyTotal(TransactionType.EXPENSE, m, y)
            val isCurrent = (m == nowMonth && y == nowYear)
            mapOf(
                "month" to m,
                "year" to y,
                "income" to inc,
                "expense" to exp,
                "savings" to (inc - exp),
                "isCurrentMonth" to isCurrent
            )
        }
    }

    fun getYearlyMonthlySummaries(year: Int): Map<Int, Map<String, Double>> {
        val map = mutableMapOf<Int, Map<String, Double>>()
        for (m in 1..12) {
            val inc = getMonthlyTotal(TransactionType.INCOME, m, year)
            val exp = getMonthlyTotal(TransactionType.EXPENSE, m, year)
            if (inc > 0 || exp > 0) {
                map[m] = mapOf(
                    "income" to inc,
                    "expense" to exp,
                    "balance" to (inc - exp)
                )
            }
        }
        return map.toSortedMap(compareByDescending { it })
    }

    fun addTransaction(tx: TransactionEntity) {
        viewModelScope.launch {
            repository.addTransaction(tx)
        }
    }

    fun deleteTransaction(tx: TransactionEntity) {
        viewModelScope.launch {
            repository.deleteTransaction(tx)
        }
    }

    fun restoreTransaction(tx: TransactionEntity) {
        viewModelScope.launch {
            repository.restoreTransaction(tx)
        }
    }

    fun permanentDeleteTransaction(tx: TransactionEntity) {
        viewModelScope.launch {
            repository.permanentDeleteTransaction(tx)
        }
    }

    fun emptyTrash() {
        viewModelScope.launch {
            repository.emptyTrash()
        }
    }

    fun addWallet(wallet: WalletEntity) {
        viewModelScope.launch {
            repository.addWallet(wallet)
        }
    }

    fun updateWallet(wallet: WalletEntity) {
        viewModelScope.launch {
            repository.updateWallet(wallet)
        }
    }

    fun deleteWallet(id: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                repository.deleteWallet(id)
                onSuccess()
            } catch (e: Exception) {
                onError(e.message ?: "Failed to delete wallet.")
            }
        }
    }

    fun addCategory(category: CategoryEntity) {
        viewModelScope.launch {
            repository.addCategory(category)
        }
    }

    fun deleteCategory(id: String) {
        viewModelScope.launch {
            repository.deleteCategory(id)
        }
    }

    fun clearSelectiveData(month: Int?, year: Int?, clearIncome: Boolean, clearExpense: Boolean, clearWallets: Boolean) {
        viewModelScope.launch {
            repository.clearSelectiveData(month, year, clearIncome, clearExpense, clearWallets)
        }
    }

    fun reload() {
        viewModelScope.launch {
            repository.reload()
        }
    }
}
