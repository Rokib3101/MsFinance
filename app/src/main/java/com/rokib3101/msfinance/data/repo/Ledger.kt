package com.rokib3101.msfinance.data.repo

import com.rokib3101.msfinance.data.model.Transaction
import com.rokib3101.msfinance.data.model.TransactionType
import com.rokib3101.msfinance.data.model.Wallet
import java.util.Calendar

/** Pure wallet-balance and date helpers (no Android dependencies, unit-tested). */
object Ledger {

    /**
     * Returns [wallets] with the balance effect of [tx] applied (or reversed when [reverse]).
     * INCOME adds to the wallet, EXPENSE subtracts, TRANSFER moves money between two wallets.
     * Deleted transactions have no effect.
     */
    fun apply(wallets: List<Wallet>, tx: Transaction, reverse: Boolean = false): List<Wallet> {
        if (tx.isDeleted) return wallets
        val sign = if (reverse) -1.0 else 1.0
        val deltas = HashMap<String, Double>()
        fun add(id: String?, delta: Double) {
            if (id != null) deltas[id] = (deltas[id] ?: 0.0) + delta
        }
        when (tx.type) {
            TransactionType.INCOME -> add(tx.walletId, sign * tx.amount)
            TransactionType.EXPENSE -> add(tx.walletId, -sign * tx.amount)
            TransactionType.TRANSFER -> {
                add(tx.walletId, -sign * tx.amount)
                add(tx.toWalletId, sign * tx.amount)
            }
        }
        return wallets.map { w -> deltas[w.id]?.let { w.copy(balance = w.balance + it) } ?: w }
    }

    fun monthOf(millis: Long): Int = Calendar.getInstance().apply { timeInMillis = millis }.get(Calendar.MONTH) + 1

    fun yearOf(millis: Long): Int = Calendar.getInstance().apply { timeInMillis = millis }.get(Calendar.YEAR)

    fun isInMonth(millis: Long, month: Int, year: Int): Boolean {
        val cal = Calendar.getInstance().apply { timeInMillis = millis }
        return cal.get(Calendar.MONTH) + 1 == month && cal.get(Calendar.YEAR) == year
    }

    data class MonthYear(val month: Int, val year: Int)

    /** Months that contain at least one transaction, plus the current month, newest first. */
    fun monthsWithData(transactions: List<Transaction>, now: Long = System.currentTimeMillis()): List<MonthYear> {
        val set = LinkedHashSet<MonthYear>()
        set.add(MonthYear(monthOf(now), yearOf(now)))
        transactions.forEach { set.add(MonthYear(monthOf(it.date), yearOf(it.date))) }
        return set.sortedWith(compareByDescending<MonthYear> { it.year }.thenByDescending { it.month })
    }

    fun total(transactions: List<Transaction>, type: TransactionType, month: Int, year: Int): Double =
        transactions.filter { it.type == type && isInMonth(it.date, month, year) }.sumOf { it.amount }

    fun expenseByCategory(transactions: List<Transaction>, month: Int, year: Int): Map<String, Double> =
        transactions
            .filter { it.type == TransactionType.EXPENSE && isInMonth(it.date, month, year) }
            .groupBy { it.category }
            .mapValues { (_, list) -> list.sumOf { it.amount } }
}
