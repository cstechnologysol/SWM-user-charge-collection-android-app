package com.pos.data.network

import com.pos.data.models.BaseResponse
import com.pos.data.models.EnuDetailsDataModel
import com.pos.data.models.LogInDataModel
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.POST

interface ApiService {

    @POST(EndPoint.LOGIN)
    @FormUrlEncoded
    suspend fun userLogin(
        @Field("user") username: String,
        @Field("pass") password: String
    ): LogInDataModel.Response

    @POST(EndPoint.ENU_DETAILS)
    @FormUrlEncoded
    suspend fun fetchEnuDetails(
        @Field("enumeration_no") enumerationNo: String,
    ): EnuDetailsDataModel.Response

    @POST(EndPoint.SAVE_TRANSACTION)
    @FormUrlEncoded
    suspend fun saveTransactionDetails(
        @Field("data") data: String,
    ): BaseResponse
}