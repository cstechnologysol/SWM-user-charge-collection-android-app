package com.pos.auth.login

import com.pos.data.models.LogInDataModel
import com.pos.data.network.Result

data class LoginUIState(
    val loading: Boolean=false,
    val success: Boolean=false,
    val failureResult: Result.Failure?=null,
    val value: LogInDataModel.Response = LogInDataModel.Response(),
)
