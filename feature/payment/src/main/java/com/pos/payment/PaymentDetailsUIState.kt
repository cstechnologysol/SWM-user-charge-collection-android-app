package com.pos.payment

import com.pos.data.models.BaseResponse
import com.pos.data.network.Result

data class PaymentDetailsUIState(
    val loading: Boolean = false,
    val success: Boolean = false,
    val failureResult: Result.Failure?= null,
    val value: BaseResponse = BaseResponse(),
)
