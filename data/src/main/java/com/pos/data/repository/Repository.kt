package com.pos.data.repository

import com.pos.data.db.AppDatabase
import com.pos.data.db.DbHelper
import com.pos.data.db.entities.Transaction
import com.pos.data.network.ApiService
import com.pos.data.network.SafeApiCall
import javax.inject.Inject

class Repository @Inject constructor(
    private val apiService: ApiService,
    private val appDatabase: AppDatabase
) : SafeApiCall, DbHelper {
    fun userLogin(username: String, password: String) = safeApiCall {
        apiService.userLogin(username, password)
    }

    fun fetchEnuDetails(enumerationNo: String) = safeApiCall {
        apiService.fetchEnuDetails(enumerationNo)
    }

    fun saveTransactionDetails(data: String) = safeApiCall {
        apiService.saveTransactionDetails(data)
    }

    fun saveTransactionDetailsToDb(transaction: Transaction) = dbHelper {
        appDatabase.transactionDao().saveTransaction(transaction)
    }

    fun getAllTransactionsFromDb() = dbHelper {
        appDatabase.transactionDao().getAllTransactions()
    }

     fun deleteTransactionFromDb(transaction: Transaction) = dbHelper {
        appDatabase.transactionDao().deleteTransaction(transaction)
    }


}