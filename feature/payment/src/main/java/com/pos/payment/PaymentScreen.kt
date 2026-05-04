package com.pos.payment

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Print
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.pos.ui.component.GlobalAlertDialog
import com.pos.ui.component.GlobalBack
import com.pos.ui.component.GlobalButton
import com.pos.ui.component.HeaderText
import com.pos.ui.component.MinimalDialog
import com.pos.ui.component.activityLauncher
import com.pos.ui.contextutils.Common.haveInternetConnection
import com.pos.ui.contextutils.Common.showShortToast
import com.pos.ui.contextutils.transactions.WLTransaction
import com.pos.ui.theme.PosBody
import com.pos.ui.theme.PosPrimary
import com.pos.utils.AlertMessage
import com.pos.utils.Network
import com.pos.utils.PrinterStatus
import com.pos.utils.Utils.formatDate
import com.pos.utils.Utils.formatTime
import kotlinx.serialization.Serializable
import java.time.LocalDate
import java.time.LocalTime

@Serializable
data class PaymentScreenRoute(
    val amount: String,
    val customerDetails: List<String>,
    val checkedFees: Map<String, String>
)

@Composable
fun PaymentScreen(
    viewModel: PaymentViewModel = hiltViewModel(),
    amount: String,
    customerDetails: List<String>,
    checkedFees: Map<String, String>,
    onPaymentSuccess: () -> Unit,
    onBack: () -> Unit = {}
) {
    val context = LocalContext.current
    val paymentOptionList = listOf("Cash", "Card", "UPI")
    var openWLPAYDialog by remember { mutableStateOf(false) }
    var selectedIndex by remember { mutableIntStateOf(-1) }
    var printerStatus by remember { mutableStateOf("") }
    var successInfo = remember { mutableStateMapOf<String, Any>() }
    val uiState by viewModel.paymentDetailsUiState.collectAsStateWithLifecycle()
    val wlTransaction = WLTransaction(context)




    LaunchedEffect(uiState) {
        if (uiState.success) {
            when (uiState.value.status) {
                Network.SUCCESS -> {
                    context.showShortToast("Payment successful")
                    onPaymentSuccess()
                }
                Network.FAILED -> {context.showShortToast("Transaction failed")}
            }
        }

        uiState.failureResult?.let { context.showShortToast(it.errorCode.toString()) }
    }


    val launcher = activityLauncher(
        onFailed = {
            viewModel.speak("Transaction failed")
        },
        onSuccess = { respData ->
            // ttsHelper.speak("${amount.toDouble().toInt()} rupees transaction successful")
            val type = object : TypeToken<Map<String, Any>>() {}.type
            val responseData: Map<String, Any> = Gson().fromJson(respData, type)

            successInfo.clear()
            successInfo.putAll(responseData)

            viewModel.saveTransactionDetails(successInfo, customerDetails, checkedFees)
            viewModel.print(successInfo, customerDetails, checkedFees) { printerStatus = it }

        }
    )

    LaunchedEffect(key1 = printerStatus, key2 = uiState) {
        if (printerStatus == PrinterStatus.PRINTED_SUCCESSFULLY &&
            printerStatus.isNotBlank() &&
            !uiState.loading
        ) {
            onPaymentSuccess()
        }
    }
    ConstraintLayout(
        modifier = Modifier
            .fillMaxSize()
            .background(color = PosBody)
    ) {
        if (printerStatus != PrinterStatus.PRINTED_SUCCESSFULLY && printerStatus.isNotBlank()) {

            GlobalAlertDialog(
                title = "Printer Status",
                text = printerStatus,
                icon = Icons.Filled.Print
            ) {
                printerStatus = PrinterStatus.PRINTED_SUCCESSFULLY
                viewModel.print(successInfo, customerDetails, checkedFees) { printerStatus = it }
            }
        }

        if (openWLPAYDialog)
            GlobalAlertDialog(
                title = AlertMessage.WLPAY_ERROR,
                text = AlertMessage.INSTALL_WLPAY,
                icon = Icons.Filled.Close
            ) { openWLPAYDialog = false }

        if (//printerStatus == PrinterStatus.PRINTED_SUCCESSFULLY &&
            //printerStatus.isNotBlank() &&
            uiState.loading
        ) {
            MinimalDialog()
        }


        val (header, back, radio, btnPay) = createRefs()
        HeaderText(text = "Payment Options", modifier = Modifier.constrainAs(header) {
            top.linkTo(parent.top)
            start.linkTo(parent.start)
            end.linkTo(parent.end)
        })

        GlobalBack(modifier = Modifier.constrainAs(back) {
            top.linkTo(header.top)
            bottom.linkTo(header.bottom)
            start.linkTo(header.start)
        }) { onBack() }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .constrainAs(radio) {
                    top.linkTo(header.bottom, margin = 15.dp)
                }
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            repeat(paymentOptionList.size) {
                PaymentOption(text = paymentOptionList[it], isSelect = it == selectedIndex) {
                    selectedIndex = it
                }
            }
        }


        GlobalButton(
            modifier = Modifier
                .fillMaxWidth()
                .constrainAs(btnPay) {
                    bottom.linkTo(parent.bottom)
                }
                .padding(10.dp),
            text = "Pay ₹$amount",
            enabled = selectedIndex >= 0) {

            if (haveInternetConnection(context)) {
                when (selectedIndex) {
                    0 -> {

                        val responseData = mapOf(
                            "in_app_date_time" to "${LocalDate.now().formatDate()} ${
                                LocalTime.now().formatTime()
                            }",
                            "amount" to amount,
                            "card_type" to "CASH",
                            "message" to "Success",
                            "transaction_id" to wlTransaction.getTransactionId()
                        )

                        successInfo.clear()
                        successInfo.putAll(responseData)

                        viewModel.saveTransactionDetails(successInfo, customerDetails, checkedFees)
                        /*viewModel.print(successInfo, customerDetails, checkedFees) {
                            printerStatus = it
                        }*/
                    }

                    1 -> context.showShortToast("Card payment is not available")//wlTransaction.goSaleAction(launcher, amount) { openWLPAYDialog = true }
                    2 -> context.showShortToast("UPI payment is not available")//wlTransaction.goUPI(launcher, amount) { openWLPAYDialog = true }
                }
            }
        }
    }
}


@Composable
private fun PaymentOption(
    text: String,
    isSelect: Boolean,
    onOptionSelected: () -> Unit = {}
) {
    Row(
        modifier = Modifier.wrapContentSize(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = isSelect,
            onClick = { onOptionSelected() },
            colors = RadioButtonDefaults.colors(unselectedColor = PosPrimary),
            modifier = Modifier.size(15.dp)
        )

        Text(
            text = text,
            fontSize = 20.sp,
            color = Color.Black,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(start = 5.dp)
        )
    }
}