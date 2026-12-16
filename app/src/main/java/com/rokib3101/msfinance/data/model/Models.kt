package com.rokib3101.msfinance.data.model

import java.util.UUID

/*
 * All persisted models.
 *
 * Property names are the JSON field names and must not be renamed: they match the files written by
 * earlier versions of the app and the backup format. Every constructor parameter has a default
 * so Gson (which uses the no-arg constructor) fills in fields missing from older files.
 */

fun newId(): String = UUID.randomUUID().toString()

enum class TransactionType { INCOME, EXPENSE, TRANSFER }

data class Transaction(
    val id: String = newId(),
    val amount: Double = 0.0,
    val category: String = "",
    val date: Long = System.currentTimeMillis(),
    val note: String = "",
    val type: TransactionType = TransactionType.EXPENSE,
    val walletId: String = "",
    val toWalletId: String? = null,
    val isDeleted: Boolean = false,
    val deletedAt: Long? = null
)

data class Wallet(
    val id: String = newId(),
    val name: String = "",
    val balance: Double = 0.0,
    val icon: String = "account_balance_wallet"
)

data class Category(
    val id: String = newId(),
    val name: String = "",
    val type: TransactionType = TransactionType.EXPENSE
)

/** An asset (positive amount) or a liability (negative amount). */
data class Asset(
    val id: String = newId(),
    val name: String = "",
    val amount: Double = 0.0,
    val lastModified: Long = System.currentTimeMillis()
)

data class MarketList(
    val id: String = newId(),
    val title: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

data class MarketItem(
    val id: String = newId(),
    val listId: String = "",
    val name: String = "",
    val quantity: Double = 1.0,
    val unit: String = "",
    val unitPrice: Double = 0.0,
    val isBought: Boolean = false,
    val boughtPrice: Double = 0.0
) {
    /** Budgeted total for this line. */
    val total: Double get() = quantity * unitPrice

    /** Price actually paid per unit; falls back to the budgeted price. */
    val effectiveBoughtPrice: Double get() = if (boughtPrice > 0) boughtPrice else unitPrice

    val boughtTotal: Double get() = quantity * effectiveBoughtPrice
}

data class ComparatorList(
    val id: String = newId(),
    val title: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

data class ComparatorItem(
    val id: String = newId(),
    val listId: String = "",
    val name: String = "",
    val quantity: Double = 0.0,
    val unit: String = "",
    val totalPrice: Double = 0.0
) {
    val unitPrice: Double get() = if (quantity > 0) totalPrice / quantity else 0.0
}

object DefaultData {
    val wallets = listOf(
        Wallet("bank", "Bank", 0.0, "account_balance"),
        Wallet("cash", "Cash", 0.0, "money")
    )
    val categories = listOf(
        Category("inc_01_salary", "Salary", TransactionType.INCOME),
        Category("inc_02_business", "Business", TransactionType.INCOME),
        Category("exp_01_food", "Food", TransactionType.EXPENSE),
        Category("exp_02_medicine", "Medicine", TransactionType.EXPENSE),
        Category("exp_03_transport", "Transport", TransactionType.EXPENSE),
        Category("exp_04_utilities", "Utilities", TransactionType.EXPENSE),
        Category("exp_05_others", "Others", TransactionType.EXPENSE)
    )
}
