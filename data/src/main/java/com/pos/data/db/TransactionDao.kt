package com.pos.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.pos.data.db.entities.Transaction


@Dao
interface TransactionDao {

    @Insert
    fun saveTransaction(vararg transaction: Transaction)

    @Query("SELECT * FROM transactions")
    fun getAllTransactions(): List<Transaction>

    @Delete
    fun deleteTransaction(transaction: Transaction)
}