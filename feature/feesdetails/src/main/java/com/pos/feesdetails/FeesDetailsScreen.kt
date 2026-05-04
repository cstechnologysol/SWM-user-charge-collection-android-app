package com.pos.feesdetails

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.pos.data.models.EnuDetailsDataModel
import com.pos.ui.component.CustomerDetails
import com.pos.ui.component.GlobalBack
import com.pos.ui.component.HeaderText
import com.pos.ui.contextutils.Common.showShortToast
import com.pos.ui.theme.PosBody
import com.pos.ui.theme.PosPrimary
import com.pos.ui.theme.PosSecondary
import com.pos.utils.Utils.format
import com.pos.utils.Utils.getMonth
import kotlinx.serialization.Serializable

@Serializable
data class FeesDetailsRoute(
    val customerDetails: List<String>,
    val dueDetails: List<EnuDetailsDataModel.DueDetail>
)



@SuppressLint("MutableCollectionMutableState")
@Composable
fun FeesDetails(
    customerDetails: List<String>,
    dueDetails: List<EnuDetailsDataModel.DueDetail>,
    onPayClick: (amount: String,customerDetails: List<String>,checkedFees: Map<String, String>) -> Unit,
    onBack: () -> Unit = {}
) {

    val context = LocalContext.current
    var payAmount by remember { mutableDoubleStateOf(0.0) }
    val checkedStatus = remember { mutableStateListOf(*Array(dueDetails.size) { false }) }
    val checkedFees by remember { mutableStateOf(LinkedHashMap<String, String>()) }
    ConstraintLayout(
        modifier = Modifier
            .fillMaxSize()
            .background(color = PosBody)
    ) {

        val (header, back, enumerationDetails, feesItem, pay) = createRefs()
        HeaderText(
            text = "Due Fees Details",
            modifier = Modifier.constrainAs(header) {
                top.linkTo(parent.top)
                start.linkTo(parent.start)
                end.linkTo(parent.end)
            })

        GlobalBack(modifier = Modifier.constrainAs(back) {
            top.linkTo(header.top)
            bottom.linkTo(header.bottom)
            start.linkTo(header.start)
        }) { onBack() }

        CustomerDetails(
            modifier = Modifier
                .fillMaxWidth()
                .constrainAs(enumerationDetails) {
                    top.linkTo(header.bottom, margin = 10.dp)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                }
                .padding(horizontal = 5.dp),
            customerDetails = customerDetails
        )

        Column(
            modifier = Modifier
                .constrainAs(feesItem) {
                    top.linkTo(enumerationDetails.bottom, margin = 10.dp)
                    bottom.linkTo(pay.top, margin = 10.dp)
                    start.linkTo(enumerationDetails.start)
                    end.linkTo(enumerationDetails.end)
                    height = Dimension.fillToConstraints
                }
                .padding(horizontal = 5.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(30.dp)
                    .background(PosPrimary)
                    .border(1.dp, color = PosPrimary),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Year",
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    modifier = Modifier.weight(1f)
                )
                VerticalDivider(modifier = Modifier.fillMaxHeight())
                Text(
                    "Month",
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    modifier = Modifier.weight(1f)
                )
                VerticalDivider(modifier = Modifier.fillMaxHeight())
                Text(
                    "Fees",
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    modifier = Modifier.weight(1f)
                )
                VerticalDivider(modifier = Modifier.fillMaxHeight())
                Text(
                    "",
                    fontSize = 16.sp,
                    textAlign = TextAlign.Center,
                    color = Color.White,
                    modifier = Modifier.size(45.dp)
                )
            }
            LazyColumn {

                itemsIndexed(dueDetails) { index, details ->
                    FeesItem(checkedStatus[index], details, index) { isChecked, i ->
                        when (isChecked) {
                            true -> {
                                if (i == dueDetails.size - 1 || (i < dueDetails.size - 1 && checkedStatus[i + 1])) {
                                    checkedStatus[i] = true
                                    payAmount += details.dueAmount.toDouble()
                                    checkedFees["${details.forMonth}T${details.forYear}"] =
                                        "₹${details.dueAmount.toDouble().format()}"
                                } else {
                                    context.showShortToast("Select previous month first")
                                }
                            }

                            false -> {
                                if (i == 0 || (i > 0 && !checkedStatus[i - 1])) {
                                    checkedStatus[i] = false
                                    payAmount -= details.dueAmount.toDouble()
                                    checkedFees.remove("${details.forMonth}T${details.forYear}")
                                } else {
                                    context.showShortToast("Unselect next month first")
                                }
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .background(PosSecondary)
                .constrainAs(pay) {
                    bottom.linkTo(parent.bottom)
                },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Pay Amount: ${payAmount.format()}",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Start,
                modifier = Modifier
                    .weight(1.8f)
                    .padding(horizontal = 10.dp)
            )
            TextButton(
                onClick = {
                    if (payAmount > 0) onPayClick(payAmount.format(),customerDetails,checkedFees)
                },
                shape = RectangleShape,
                colors = ButtonDefaults.textButtonColors().copy(containerColor = PosPrimary),
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(0.8f)
            ) {
                Text(
                    text = "Pay",
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = Color.White
                )
            }
        }
    }
}


@Composable
private fun FeesItem(
    isChecked: Boolean,
    dueDetail: EnuDetailsDataModel.DueDetail,
    index: Int,
    onCheckedChange: (Boolean, Int) -> Unit
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(35.dp)
            .border(1.dp, Color.Gray),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = dueDetail.forYear,
            textAlign = TextAlign.Center,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .weight(1f)
        )
        Text(
            text = dueDetail.forMonth.getMonth(),
            textAlign = TextAlign.Center,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .weight(1f)
        )
        Text(
            text = dueDetail.dueAmount.toDouble().format(),
            textAlign = TextAlign.Center,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .weight(1f)
        )

        Checkbox(
            checked = isChecked,
            onCheckedChange = { onCheckedChange(it, index) },
            colors = CheckboxDefaults.colors().copy(uncheckedBorderColor = PosPrimary)
        )

    }
}