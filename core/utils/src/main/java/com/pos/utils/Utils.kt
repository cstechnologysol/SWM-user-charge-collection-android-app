package com.pos.utils

import java.text.DecimalFormat
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

object Utils {

    fun Double.format(): String {
        return DecimalFormat("#0.00").format(this)
    }

    fun LocalDate.formatDate(): String {
        val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy") // "21/04/2025"
        return format(dateFormatter)
    }

    fun LocalTime.formatTime(): String {
        val timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss") // "13:25:19"
        return format(timeFormatter)
    }

    fun String.getMonth(): String {
        val monthMap = mapOf(
            "01" to "Jan",
            "02" to "Feb",
            "03" to "Mar",
            "04" to "Apr",
            "05" to "May",
            "06" to "Jun",
            "07" to "Jul",
            "08" to "Aug",
            "09" to "Sep",
            "10" to "Oct",
            "11" to "Nov",
            "12" to "Dec"
        )
        return monthMap[this] ?: "Invalid"
    }
}