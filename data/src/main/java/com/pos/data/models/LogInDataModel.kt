package com.pos.data.models

class LogInDataModel {
    data class Response(
        val terminal_id: String="",
        val user_name: String="",
        val user_type: String=""
    ): BaseResponse()
}