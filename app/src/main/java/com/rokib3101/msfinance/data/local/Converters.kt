package com.rokib3101.msfinance.data.local

import androidx.room.TypeConverter

enum class TransactionType {
    INCOME,
    EXPENSE,
    TRANSFER
}

class Converters {
    @TypeConverter
    fun fromTransactionType(value: TransactionType): String {
        return value.name
    }

    @TypeConverter
    fun toTransactionType(value: String): TransactionType {
        return try {
            TransactionType.valueOf(value)
        } catch (_: Exception) {
            TransactionType.EXPENSE
        }
    }
}
