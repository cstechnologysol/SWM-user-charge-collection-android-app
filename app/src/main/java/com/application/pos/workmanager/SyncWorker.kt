package com.application.pos.workmanager

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.application.pos.notification.NotificationHelper
import com.pos.data.db.DbStatus
import com.pos.data.network.EncryptionManager
import com.pos.data.repository.Repository
import com.pos.ui.contextutils.helper.showDLog
import com.pos.ui.contextutils.helper.showELog
import com.pos.ui.contextutils.helper.showILog
import com.pos.utils.Network
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first


@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val repository: Repository,
    private val encryptionManager: EncryptionManager,
    private val notificationHelper: NotificationHelper
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {

        showILog("SyncWorker is starts working...")
        try {
            val transactions = repository.getAllTransactionsFromDb().first()

            when (transactions) {
                is DbStatus.Failure -> {
                    showILog("SyncWorker get transactions db failed ${transactions.message}")
                }

                is DbStatus.Success -> {
                    transactions.value.forEach { transaction ->

                        val encryptTransactionDetails = transaction.transactionDetails

                        showDLog("SyncWorker ENCRYPTED DATA :: $encryptTransactionDetails")
                        showDLog(
                            "SyncWorker DECRYPTED DATA :: ${
                                encryptionManager.decrypt(
                                    encryptTransactionDetails
                                )
                            }"
                        )

                        val saveTransactions =
                            repository.saveTransactionDetails(encryptTransactionDetails).first()

                        when (saveTransactions) {
                            is com.pos.data.network.Result.Failure -> {
                                showILog("SyncWorker api failed, ${saveTransactions.errorCode}, ${saveTransactions.isNetworkError}")

                                if (!saveTransactions.isNetworkError) {
                                    notificationHelper.sendNotification(
                                        "Sync Failed",
                                        "Sync failed with code ${saveTransactions.errorCode}. Please contact the administrator."
                                    )
                                } else {
                                    return Result.retry()
                                }
                            }

                            is com.pos.data.network.Result.Success -> {

                                if (saveTransactions.value.status == Network.SUCCESS) {

                                    val deleteTransaction =
                                        repository.deleteTransactionFromDb(transaction).first()

                                    when (deleteTransaction) {
                                        is DbStatus.Failure -> showILog("SyncWorker delete transactions db failed ${deleteTransaction.message}")
                                        is DbStatus.Success -> showILog("SyncWorker delete transactions db success")
                                    }

                                } else {
                                    showILog(
                                        "SyncWorker api unsuccessful ${saveTransactions.value.status}, " +
                                                "${saveTransactions.value.message}, ${saveTransactions.value.code}"
                                    )
                                }
                            }
                        }
                    }
                }
            }
            showILog("SyncWorker work completed")
        } catch (e: Exception) {
            notificationHelper.sendNotification(
                "Sync Failed",
                "Sync failed.Please contact the administrator."
            )
            showELog("SyncWorker failed: ${e.message}")
        }

        return Result.success()
    }
}