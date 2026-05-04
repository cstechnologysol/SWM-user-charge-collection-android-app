package com.pos.utils

object PrinterStatus {
    const val PRINTER_PRINTING = "Printing..."
    const val PRINTED_SUCCESSFULLY = "Printed successfully"
    const val PRINTER_BUSY = "Printer busy, try again later"
    const val PRINTER_PAPER_LACK = "Please insert paper roll"
    const val PRINTER_HIGH_TEMP = "Printer temperature is too high, try again later"
    const val PRINTER_NO_BATTERY = "Printer no battery detected, please check device battery"
    const val PRINTER_ERROR = "Printer error"
}

object PrintInfo{
    const val TRANSACTION_DATE="transaction_date"
    const val TRANSACTION_TIME="transaction_time"
    const val MID="mid"
    const val TID="tid"
    const val TRANSACTION_ID="transaction_id"
    const val PAYMENT_MODE="payment_mode"
    const val RRN="rrn"
    const val NAME="name"
    const val MOB_NUM="mob_num"
    const val ENU_NUM="enu_num"
    const val WARD_NO="ward_no"
    const val EST_NAME="est_name"
    const val EST_TYPE="est_type"
    const val LOCATION="location"
    const val TOTAL="total"
}

object AppData{
    const val DB_NAME="POS_db"
    const val BUILD_DATE="160925"
}

object PrefKey{
    const val USER_ID="user_id"
}

object Network{
    const val SUCCESS="Success"
    const val FAILED="Failed"
}

object AlertMessage{
    const val INSTALL_WLPAY="Please Install WLPAY Application"
    const val SOMETHING_WRONG="Something went wrong !"
    const val POOR_INTERNET="Poor internet connection"
    const val WLPAY_ERROR="WLPAY Error"
}

object Notification{
    const val CHANNEL_ID="100"
    const val CHANNEL_NAME="POS_NOTIFICATION"
}
