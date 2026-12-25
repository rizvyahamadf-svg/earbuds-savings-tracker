package com.example.data

import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.TextStyle
import java.util.Locale

class SavingsRepository(
    private val transactionDao: TransactionDao,
    private val preferencesManager: PreferencesManager,
) {
    val transactions: Flow<List<SavingsTransaction>> = transactionDao.getAllTransactions()
    val settings: Flow<UserSettings> = preferencesManager.settingsFlow

    suspend fun recordTransaction(
        amount: Int,
        type: TransactionType,
        note: String = "",
        timestamp: Long = System.currentTimeMillis(),
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): SavingsTransaction {
        val localDate = java.time.Instant.ofEpochMilli(timestamp).atZone(zoneId).toLocalDate()
        val dayName = localDate.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.ENGLISH)
        val transaction = SavingsTransaction(
            amount = amount,
            timestamp = timestamp,
            dayOfWeek = dayName,
            note = note.trim(),
            type = type,
        )
        val insertedId = transactionDao.insertTransaction(transaction)
        return transaction.copy(id = insertedId)
    }

    suspend fun restoreTransaction(transaction: SavingsTransaction) {
        transactionDao.insertTransaction(transaction)
    }

    suspend fun deleteTransactionById(id: Long) {
        transactionDao.deleteTransactionById(id)
    }

    suspend fun deleteTransaction(transaction: SavingsTransaction) {
        transactionDao.deleteTransaction(transaction)
    }

    suspend fun updateOraimoTarget(amount: Int) {
        preferencesManager.updateOraimoTarget(amount)
    }

    suspend fun updateQcyTarget(amount: Int) {
        preferencesManager.updateQcyTarget(amount)
    }

    suspend fun updateDailyRate(rate: Int) {
        preferencesManager.updateDailyRate(rate)
    }

    suspend fun updateThemeMode(mode: ThemeMode) {
        preferencesManager.updateThemeMode(mode)
    }

    fun todayDate(zoneId: ZoneId = ZoneId.systemDefault()): LocalDate = LocalDate.now(zoneId)
}
