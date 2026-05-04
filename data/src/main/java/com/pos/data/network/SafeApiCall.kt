package com.pos.data.network

import com.pos.ui.contextutils.helper.showELog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import retrofit2.HttpException

interface SafeApiCall {

    fun <T> safeApiCall(apiCall: suspend () -> T): Flow<Result<T>> {
        return flow<Result<T>> {
            emit(Result.Success(apiCall()))
        }
            .catch { throwable ->
                showELog("API Call Failed: ${throwable.message}")
                when (throwable) {
                    is HttpException -> {
                        emit(
                            Result.Failure(
                                isNetworkError = false,
                                errorCode = throwable.code(),
                                errorBody = throwable.response()?.errorBody()
                            )
                        )

                    }

                    else -> {
                        emit(
                            Result.Failure(
                                isNetworkError = true,
                                errorCode = null,
                                errorBody = null
                            )
                        )

                    }
                }
            }
            .flowOn(Dispatchers.IO) // Ensure network calls happen on IO thread
    }
}
