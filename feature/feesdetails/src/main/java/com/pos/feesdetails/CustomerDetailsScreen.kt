package com.pos.feesdetails

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.SoftwareKeyboardController
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pos.data.models.EnuDetailsDataModel
import com.pos.ui.component.CircularLoader
import com.pos.ui.component.CustomerDetails
import com.pos.ui.component.GlobalBack
import com.pos.ui.component.HeaderText
import com.pos.ui.contextutils.Common.haveInternetConnection
import com.pos.ui.contextutils.Common.showShortToast
import com.pos.ui.theme.PosBody
import com.pos.ui.theme.PosPrimary
import com.pos.ui.theme.PosSecondary
import com.pos.utils.AlertMessage
import com.pos.utils.Network
import kotlinx.serialization.Serializable

@Serializable
data object CustomerDetailsScreenRoute


@Composable
fun CustomerDetailsScreen(
    viewModel: CustomerDetailsViewModel = hiltViewModel(),
    onButtonClick: (customerDetails: List<String>, dueDetailsList: List<EnuDetailsDataModel.DueDetail>) -> Unit,
    onBack: () -> Unit = {}
) {
    val keyboardController: SoftwareKeyboardController? = LocalSoftwareKeyboardController.current
    val listOfCustomerDetails = remember { mutableStateListOf<String>() }
    var textFieldValue by remember {
        mutableStateOf(TextFieldValue("", TextRange("".length))) // 01/TEST
    }
    var showNoData by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val uiState by viewModel.fetchEnuDetailsState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState) {
        if (uiState.success) {
            when (uiState.value.status) {
                Network.SUCCESS -> {
                    val basicDetails = uiState.value.basicDetails
                    listOfCustomerDetails.addAll(
                        listOf(
                            "Enumeration No : ${basicDetails.enumerationNo?:""}", // index=0
                            "Location : ${basicDetails.location?:""}", // index=1
                            "Establishment Name : ${basicDetails.establishmentName?:""}", // index=2
                            "Establishment Type : ${basicDetails.establishmentType?:""}", // index=3
                            "Ward No : ${basicDetails.wardNo?:""}", // index=4
                            "Head Of Family : ${basicDetails.headOfFamily?:""}", // index=5
                            "Mobile No : ${basicDetails.mobileNo?:""}" // index=6
                        )
                    )
                }

                Network.FAILED -> {
                    showNoData = true
                }
            }
        }

        uiState.failureResult?.let {
            if (it.isNetworkError)
                context.showShortToast(AlertMessage.POOR_INTERNET)
            else
                context.showShortToast("${AlertMessage.SOMETHING_WRONG} ${it.errorCode}")
        }
    }


    ConstraintLayout(
        modifier = Modifier
            .pointerInput(Unit) {
                detectTapGestures(onTap = {
                    keyboardController?.hide()
                    focusManager.clearFocus()
                })
            }
            .fillMaxSize()
            .background(color = PosBody)
    ) {
        val (header, back, loader, tvEnumeration, tfEnumeration, btnSearch, enumerationDetails, btnDue, noData) = createRefs()
        HeaderText(text = "Customer Details", modifier = Modifier.constrainAs(header) {
            top.linkTo(parent.top)
            start.linkTo(parent.start)
            end.linkTo(parent.end)
        })


        GlobalBack(modifier = Modifier.constrainAs(back) {
            top.linkTo(header.top)
            bottom.linkTo(header.bottom)
            start.linkTo(header.start)
        }) { onBack() }

        Text(
            text = "Enumeration No:",
            fontWeight = FontWeight.Medium,
            fontSize = 18.sp, modifier = Modifier
                .padding(top = 10.dp, start = 5.dp)
                .constrainAs(tvEnumeration) {
                    top.linkTo(header.bottom)
                    start.linkTo(parent.start)
                }
        )

        OutlinedTextField(
            modifier = Modifier
                .padding(start = 5.dp, top = 5.dp)
                .focusRequester(focusRequester)
                .constrainAs(tfEnumeration) {
                    top.linkTo(tvEnumeration.bottom)
                    start.linkTo(tvEnumeration.start)
                    end.linkTo(btnSearch.start, margin = 15.dp)
                    width = Dimension.fillToConstraints
                },
            value = textFieldValue,
            onValueChange = {
                if (it.text != textFieldValue.text) {
                    listOfCustomerDetails.clear()
                    showNoData = false
                }
                textFieldValue = it
            },
            textStyle = TextStyle(fontSize = 18.sp),
            colors = OutlinedTextFieldDefaults.colors()
                .copy(focusedIndicatorColor = PosPrimary, unfocusedIndicatorColor = PosPrimary),
            singleLine = true
        )

        LaunchedEffect(Unit) { focusRequester.requestFocus() }

        FilledIconButton(
            onClick = {
                keyboardController?.hide()
                listOfCustomerDetails.clear()
                focusManager.clearFocus()
                showNoData = false

                if (haveInternetConnection(context))
                    viewModel.fetchEnuDetails(textFieldValue.text)
            },
            modifier = Modifier
                .constrainAs(btnSearch) {
                    top.linkTo(tfEnumeration.top)
                    bottom.linkTo(tfEnumeration.bottom)
                    end.linkTo(parent.end, margin = 15.dp)
                    start.linkTo(tfEnumeration.end)
                }
                .size(45.dp),
            shape = RoundedCornerShape(5.dp),
            colors = IconButtonDefaults.filledIconButtonColors()
                .copy(containerColor = PosPrimary)) {
            Icon(imageVector = Icons.Default.Search, contentDescription = "Search")
        }

        if (listOfCustomerDetails.isNotEmpty()) {
            CustomerDetails(
                modifier = Modifier
                    .fillMaxWidth()
                    .constrainAs(enumerationDetails) {
                        top.linkTo(tfEnumeration.bottom, margin = 10.dp)
                        start.linkTo(parent.start)
                        end.linkTo(parent.end)
                    }
                    .padding(horizontal = 5.dp),
                customerDetails = listOfCustomerDetails
            )

            OutlinedButton(
                onClick = {
                    onButtonClick(listOfCustomerDetails, uiState.value.dueDetails)
                },
                modifier = Modifier
                    .constrainAs(btnDue) {
                        top.linkTo(enumerationDetails.bottom, margin = 5.dp)
                        start.linkTo(enumerationDetails.start)
                        end.linkTo(enumerationDetails.end)
                        width = Dimension.fillToConstraints
                    }
                    .padding(horizontal = 5.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = PosSecondary,
                    contentColor = Color.White
                ),
                border = BorderStroke(1.dp, PosPrimary),
                shape = RoundedCornerShape(5.dp)) {
                Text(text = "Due Fees Details >>")
            }
        }

        if (uiState.loading) {
            CircularLoader(modifier = Modifier.constrainAs(loader) {
                top.linkTo(tfEnumeration.bottom, margin = 70.dp)
                start.linkTo(parent.start)
                end.linkTo(parent.end)
            })
        }

        if (showNoData) {
            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .constrainAs(noData) {
                        top.linkTo(tfEnumeration.bottom, margin = 70.dp)
                        start.linkTo(parent.start)
                        end.linkTo(parent.end)
                    }, text = uiState.value.message, textAlign = TextAlign.Center
            )
        }
    }
}

