package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters

class SavingsConverters {
    @TypeConverter
    fun fromTransactionType(value: TransactionType): String = value.name

    @TypeConverter
    fun toTransactionType(value: String): TransactionType = runCatching {
        TransactionType.valueOf(value)
    }.getOrDefault(TransactionType.DEPOSIT)
}

@Database(
    entities = [SavingsTransaction::class],
    version = 1,
    exportSchema = false,
)
@TypeConverters(SavingsConverters::class)
abstract class SavingsDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao

    companion object {
        @Volatile
        private var INSTANCE: SavingsDatabase? = null

        fun getInstance(context: Context): SavingsDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SavingsDatabase::class.java,
                    "earbuds_savings.db",
                ).build().also { INSTANCE = it }
            }
        }
    }
}
