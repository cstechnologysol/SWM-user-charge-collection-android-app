package com.pos.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.pos.data.db.entities.Transaction


@Database(entities = [Transaction::class], version = 1 , exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
}