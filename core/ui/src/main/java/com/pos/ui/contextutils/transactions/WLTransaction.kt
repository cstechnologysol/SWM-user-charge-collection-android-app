package com.pos.ui.contextutils.transactions

import android.content.Context
import android.content.Intent
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.result.ActivityResult
import com.pos.ui.contextutils.Common.isPackageExisted
import com.pos.ui.contextutils.transactions.ActionID.ACTIVATION
import com.pos.ui.contextutils.transactions.ActionID.CONFIGURATION
import com.pos.ui.contextutils.transactions.ActionID.NETWORK
import com.pos.ui.contextutils.transactions.Config.ACTION
import com.pos.ui.contextutils.transactions.Config.CUSTOM_ACTION
import com.pos.ui.contextutils.transactions.Config.IS_PACKAGE_CHECK
import com.pos.ui.contextutils.transactions.Config.NETWORK_CUSTOM_ACTION
import com.pos.ui.contextutils.transactions.Config.PACKAGE_NAME
import com.pos.ui.contextutils.transactions.Config.TID
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


class WLTransaction(
    val context: Context
) {
    inline fun checkMIDTIDConfig(
        launcher: ManagedActivityResultLauncher<Intent, ActivityResult>,
        packageNotExist: () -> Unit
    ) {
        if (isPackageExisted(context, IS_PACKAGE_CHECK)) {
            val i = Intent()
            i.action = CUSTOM_ACTION
            i.putExtra("actionId", CONFIGURATION)
            i.putExtra("action", ACTION)
            i.putExtra("package", PACKAGE_NAME)
            launcher.launch(i)
        } else {
            packageNotExist()
        }
    }

    inline fun changeNetwork(
        launcher: ManagedActivityResultLauncher<Intent, ActivityResult>,
        packageExist: (Boolean) -> Unit
    ) {
        if (isPackageExisted(context, IS_PACKAGE_CHECK)) {
            val i = Intent()
            i.action = NETWORK_CUSTOM_ACTION
            i.putExtra("actionId", NETWORK)
            i.putExtra("action", ACTION)
            i.putExtra("package", PACKAGE_NAME)
            launcher.launch(i)
        } else {
            packageExist(false)
        }
    }


    inline fun checkTerminalActivation(
        launcher: ManagedActivityResultLauncher<Intent, ActivityResult>,
        packageNotExist: () -> Unit
    ) {
        if (isPackageExisted(context, IS_PACKAGE_CHECK)) {
            val i = Intent()
            i.action = CUSTOM_ACTION
            i.putExtra("actionId", ACTIVATION)
            i.putExtra("tid", TID)
            i.putExtra("action", ACTION)
            i.putExtra("package", PACKAGE_NAME)
            launcher.launch(i)
        } else {
            packageNotExist()
        }
    }


    inline fun goUPI(
        launcher: ManagedActivityResultLauncher<Intent, ActivityResult>,
        amount: String,
        packageNotExist: () -> Unit
    ) {

        if (isPackageExisted(context, IS_PACKAGE_CHECK)) {
            val transactionId: String = getTransactionId()
            val i = Intent()
            i.action = CUSTOM_ACTION
            i.putExtra("package", PACKAGE_NAME)
            // [Mandatory] [Sting value] [Transaction amount]
            i.putExtra("amount", amount)
            // [Mandatory] [Always true]
            i.putExtra("result_mode", true)
            // [Mandatory] [inApp]
            i.putExtra("action", "inApp")
            // [Mandatory] [ture or false] [Receipt printing option]
            i.putExtra("receipt", "NO")
            // [Mandatory] [Int value] [Transaction type] [Refer ActionID file]
            i.putExtra("actionId", ActionID.QR_SALE_UPI)
            // [Mandatory] [Sting value] [Transaction reference number ]
            i.putExtra("transaction_id", transactionId)
            // [Optional] [Sting value] [Same value will be returned in response]
            i.putExtra("result_code", 600)
            launcher.launch(i)
        } else {
            packageNotExist()
        }
    }

    inline fun goSaleAction(
        launcher: ManagedActivityResultLauncher<Intent, ActivityResult>,
        amount: String,
        packageNotExist: () -> Unit
    ) {

        if (isPackageExisted(context, IS_PACKAGE_CHECK)) {
            val transactionId = getTransactionId()
            val i = Intent()
            i.action = CUSTOM_ACTION
            i.putExtra("package", PACKAGE_NAME)
            // [Mandatory] [Sting value] [Transaction amount]
            i.putExtra("amount", amount)
            // [Mandatory] [Always true]
            i.putExtra("result_mode", true)
            // [Mandatory] [inApp]
            i.putExtra("action", "inApp")
            // [Mandatory] [ture or false] [Receipt printing option]
            i.putExtra("receipt", "NO")
            // [Mandatory] [Int value] [Transaction type] [Refer ActionID file]
            i.putExtra("actionId", ActionID.SALE)
            // [Mandatory] [Sting value] [Transaction reference number ]
            i.putExtra("transaction_id", transactionId)
            // [Optional] [Sting value] [Same value will be returned in response]
            i.putExtra("result_code", 600)
            launcher.launch(i)
        } else {
            packageNotExist()
        }
    }

    fun getTransactionId(): String {
        val charPool = ('A'..'Z') + ('0'..'9') // Letters + Numbers
        val timestamp =
            SimpleDateFormat("yyMMddHHmmss", Locale.getDefault()).format(Date()) // Short timestamp
        val randomPart = (1..8)
            .map { SecureRandom().nextInt(charPool.size) }
            .map(charPool::get)
            .joinToString("")

        return "BM$randomPart$timestamp"
    }
}