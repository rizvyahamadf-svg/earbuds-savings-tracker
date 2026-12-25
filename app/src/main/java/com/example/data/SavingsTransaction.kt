package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TransactionType {
    DEPOSIT,
    WITHDRAW,
}

@Entity(tableName = "savings_transactions")
data class SavingsTransaction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val amount: Int,
    val timestamp: Long,
    val dayOfWeek: String,
    val note: String,
    val type: TransactionType,
)
