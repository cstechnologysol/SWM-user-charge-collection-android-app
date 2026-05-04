package com.pos.feesdetails

import com.pos.data.models.BaseResponse
import com.pos.data.models.EnuDetailsDataModel
import com.pos.data.network.Result

data class CustomerDetailsUIState(
    val loading: Boolean = false,
    val success: Boolean = false,
    val failureResult: Result.Failure?= null,
    val saveTransactionValue : BaseResponse = BaseResponse(),
    val value: EnuDetailsDataModel.Response = EnuDetailsDataModel.Response(),
)
