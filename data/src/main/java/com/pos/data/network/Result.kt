package com.pos.data.network

import okhttp3.ResponseBody

sealed class Result<out T> {
    data class Success<T>(val value: T) : Result<T>()
    data class Failure(
        val isNetworkError: Boolean,
        val errorCode: Int?,
        val errorBody: ResponseBody?
    ) : Result<Nothing>()
}