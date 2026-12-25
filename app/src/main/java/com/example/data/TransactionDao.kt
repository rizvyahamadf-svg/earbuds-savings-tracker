package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    @Query("SELECT * FROM savings_transactions ORDER BY timestamp DESC, id DESC")
    fun getAllTransactions(): Flow<List<SavingsTransaction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: SavingsTransaction): Long

    @Delete
    suspend fun deleteTransaction(transaction: SavingsTransaction)

    @Query("DELETE FROM savings_transactions WHERE id = :id")
    suspend fun deleteTransactionById(id: Long)
}
