package com.pos.data.models

import com.google.gson.annotations.SerializedName
import kotlinx.serialization.Serializable

class EnuDetailsDataModel {

    @Serializable
    data class Response(
        @SerializedName("Basic Details")
        val basicDetails: BasicDetails= BasicDetails(),
        @SerializedName("Due Details")
        val dueDetails: List<DueDetail> = listOf(),
    ): BaseResponse()


    @Serializable
    data class BasicDetails(
        @SerializedName("Enumeration No")
        val enumerationNo: String?="",
        @SerializedName("Establishment Name")
        val establishmentName: String?="",
        @SerializedName("Establishment Type")
        val establishmentType: String?="",
        @SerializedName("Head Of Family")
        val headOfFamily: String?="",
        @SerializedName("Location")
        val location: String?="",
        @SerializedName("Mobile No")
        val mobileNo: String?="",
        @SerializedName("Ward No")
        val wardNo: String?=""
    )


    @Serializable
    data class DueDetail(
        @SerializedName("Due Amount")
        val dueAmount: String,
        @SerializedName("For Month")
        val forMonth: String,
        @SerializedName("For Year")
        val forYear: String
    )
}