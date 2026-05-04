package com.pos.data.models

import kotlinx.serialization.Serializable

@Serializable
open class BaseResponse(
    val code: String = "",
    val status: String = "",
    val message: String = ""
)
