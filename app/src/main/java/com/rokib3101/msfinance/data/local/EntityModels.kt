package com.rokib3101.msfinance.data.local

import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val amount: Double,
    val category: String,
    val date: Long = System.currentTimeMillis(),
    val note: String = "",
    val type: TransactionType,
    val walletId: String,
    val toWalletId: String? = null,
    val isDeleted: Boolean = false,
    val deletedAt: Long? = null
)

@Entity(tableName = "wallets")
data class WalletEntity(
    @PrimaryKey val id: String,
    val name: String,
    val balance: Double,
    val icon: String = "account_balance_wallet"
)

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey val id: String,
    val name: String,
    val type: TransactionType
)

@Entity(tableName = "assets")
data class AssetEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val amount: Double,
    val lastModified: Long = System.currentTimeMillis()
)

@Entity(tableName = "market_lists")
data class MarketListEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "market_items")
data class MarketItemEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val listId: String,
    val name: String,
    val quantity: Double = 1.0,
    val unit: String = "",
    val unitPrice: Double = 0.0,
    val isBought: Boolean = false,
    val boughtPrice: Double = 0.0
) {
    @get:Ignore
    val total: Double get() = quantity * unitPrice

    @get:Ignore
    val actualBoughtPrice: Double get() = if (boughtPrice > 0) boughtPrice else unitPrice

    @get:Ignore
    val boughtTotal: Double get() = quantity * actualBoughtPrice
}

@Entity(tableName = "comparator_lists")
data class ComparatorListEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "comparator_items")
data class ComparatorItemEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val listId: String,
    val name: String,
    val quantity: Double = 0.0,
    val unit: String = "",
    val totalPrice: Double = 0.0
) {
    @get:Ignore
    val unitPrice: Double get() = if (quantity > 0) totalPrice / quantity else 0.0
}
