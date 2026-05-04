package com.application.pos

import android.net.Uri
import android.os.Bundle
import androidx.navigation.NavType
import com.pos.data.models.EnuDetailsDataModel
import kotlinx.serialization.json.Json

object CustomNavType {

    val EnuDetailsType =
        object : NavType<List<EnuDetailsDataModel.DueDetail>>(isNullableAllowed = false) {
            override fun get(
                bundle: Bundle,
                key: String
            ): List<EnuDetailsDataModel.DueDetail>? {
                return Json.decodeFromString(bundle.getString(key) ?: return null)
            }

            override fun parseValue(value: String): List<EnuDetailsDataModel.DueDetail> {
                return Json.decodeFromString(Uri.decode(value))
            }

            override fun serializeAsValue(value: List<EnuDetailsDataModel.DueDetail>): String {
                return Uri.encode(Json.encodeToString(value))
            }

            override fun put(
                bundle: Bundle,
                key: String,
                value: List<EnuDetailsDataModel.DueDetail>
            ) {
                bundle.putString(key, Json.encodeToString(value))
            }

        }

    val CheckedFeesType =
        object : NavType<Map<String, String>>(isNullableAllowed = false) {
            override fun get(
                bundle: Bundle,
                key: String
            ): Map<String, String>? {
                return Json.decodeFromString(bundle.getString(key) ?: return null)
            }

            override fun parseValue(value: String): Map<String, String> {
                return Json.decodeFromString(Uri.decode(value))
            }

            override fun serializeAsValue(value: Map<String, String>): String {
                return Uri.encode(Json.encodeToString(value))
            }

            override fun put(
                bundle: Bundle,
                key: String,
                value: Map<String, String>
            ) {
                bundle.putString(key, Json.encodeToString(value))
            }

        }
}