package com.pos.payment

import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.pos.data.db.DbStatus
import com.pos.data.db.entities.Transaction
import com.pos.data.network.EncryptionManager
import com.pos.data.network.Result
import com.pos.data.repository.Repository
import com.pos.ui.contextutils.helper.showDLog
import com.pos.ui.contextutils.helper.showELog
import com.pos.ui.contextutils.helper.showILog
import com.pos.ui.contextutils.printer.MyPrinter
import com.pos.ui.contextutils.tts.TTSHelper
import com.pos.utils.Network
import com.pos.utils.PrefKey
import com.pos.utils.PrintInfo
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class PaymentViewModel @Inject constructor(
    private val repository: Repository,
    //private val myPrinter: MyPrinter,
    private val ttsHelper: TTSHelper,
    private val encryptionManager: EncryptionManager,
    private val pref: SharedPreferences
) : ViewModel() {

    private val _paymentDetailsUiState = MutableStateFlow(PaymentDetailsUIState())
    val paymentDetailsUiState: StateFlow<PaymentDetailsUIState> =
        _paymentDetailsUiState.asStateFlow()

    internal fun saveTransactionDetails(
        responseData: Map<String, Any>,
        customerDetails: List<String>,
        checkedFees: Map<String, String>
    ) = viewModelScope.launch {
        val enumNo = customerDetails[0].substringAfter("Enumeration No : ")
        val posUserId= pref.getString(PrefKey.USER_ID,"").toString()
        val payFor = checkedFees.entries.map {
            mapOf(
                "for_month" to it.key.split("T")[0],
                "for_year" to it.key.split("T")[1]
            )
        }


        val body = LinkedHashMap<String, Any>()
        val cleanedMap: Map<String, Any> = responseData.entries
            .distinctBy { it.key.lowercase() }
            .associate { it.key to it.value }

        body.putAll(cleanedMap)
        body["enumeration_no"] = enumNo
        body["user_id"] = posUserId
        body["pay_for"] = payFor

        val jsonBody = Gson().toJson(body)
        val transactionId = body["transaction_id"].toString()


        val encryptData = encryptionManager.encrypt(jsonBody)
        showDLog("ENCRYPTED DATA :: $encryptData")
        showDLog("DECRYPTED DATA :: ${encryptionManager.decrypt(encryptData)}")

        _paymentDetailsUiState.value = PaymentDetailsUIState(loading = true)
        repository.saveTransactionDetails(encryptData).collectLatest { result ->
            when (result) {
                is Result.Failure -> {
                    _paymentDetailsUiState.value = PaymentDetailsUIState(failureResult = result)
                    saveTransactionDetailsToDb(transactionId, encryptData)
                }

                is Result.Success -> {
                    _paymentDetailsUiState.value =
                        PaymentDetailsUIState(success = true, value = result.value)

                    if (result.value.status == Network.FAILED) {
                        saveTransactionDetailsToDb(transactionId, encryptData)
                    }
                }
            }
        }
    }

    private fun saveTransactionDetailsToDb(
        transactionId: String,
        transactionDetails: String
    ) = viewModelScope.launch {


        val transaction = Transaction(
            transactionId = transactionId,
            transactionDetails = transactionDetails
        )
        showDLog("TRANSACTION DATA :: $transaction")
        repository.saveTransactionDetailsToDb(transaction).collectLatest { result ->
            when (result) {
                is DbStatus.Failure -> {
                    showELog("Transaction save failed ${result.message}")
                }

                is DbStatus.Success -> {
                    showILog("Transaction saved successfully")
                }
            }
        }
    }

    internal fun speak(message: String) {
        ttsHelper.speak(message)
    }

    internal fun print(
        responseData: Map<String, Any>,
        customerDetails: List<String>,
        checkedFees: Map<String, String>,
        printerStatus: (String) -> Unit
    ) {

        val printInfo = mutableMapOf<String, String>()
        printInfo[PrintInfo.TRANSACTION_DATE] =
            responseData["in_app_date_time"].toString().split(" ")[0]
        printInfo[PrintInfo.TRANSACTION_TIME] =
            responseData["in_app_date_time"].toString().split(" ")[1]
        printInfo[PrintInfo.MID] = (responseData["MID"] ?: "Nil").toString()
        printInfo[PrintInfo.TID] = (responseData["TID"] ?: "Nil").toString()
        printInfo[PrintInfo.TRANSACTION_ID] = responseData["transaction_id"].toString()
        printInfo[PrintInfo.PAYMENT_MODE] = responseData["card_type"].toString()
        printInfo[PrintInfo.RRN] = (responseData["rrn"]?: "Nil").toString()
        printInfo[PrintInfo.TOTAL] = responseData["amount"].toString()


        printInfo[PrintInfo.ENU_NUM] = customerDetails[0].substringAfter("Enumeration No : ","").trim()
        printInfo[PrintInfo.LOCATION] = customerDetails[1].substringAfter("Location : ","").trim()
        printInfo[PrintInfo.EST_NAME] = customerDetails[2].substringAfter("Establishment Name : ","").trim()
        printInfo[PrintInfo.EST_TYPE] = customerDetails[3].substringAfter("Establishment Type : ","").trim()
        printInfo[PrintInfo.WARD_NO] = customerDetails[4].substringAfter("Ward No : ","").trim()
        printInfo[PrintInfo.NAME] = customerDetails[5].substringAfter("Head Of Family : ","").trim()

        val mobile = customerDetails[6].substringAfter("Mobile No : ","").trim()

        printInfo[PrintInfo.MOB_NUM] = if (mobile.length >= 7) {
            mobile.replaceRange(3, 7, "****")
        } else {
            mobile
        }

        /*myPrinter.onPrintClick(printInfo, checkedFees) { status ->
            printerStatus(status)
        }*/
    }
}