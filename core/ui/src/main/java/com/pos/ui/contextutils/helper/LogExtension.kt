package com.pos.ui.contextutils.helper

import android.util.Log
import com.pos.ui.BuildConfig

fun Any.showELog(message: String) {
    Log.e(this::class.simpleName, message)
}

fun Any.showILog(message: String) {
    Log.i(this::class.simpleName, message)
}

fun Any.showDLog(message: String) {
    if (BuildConfig.DEBUG)
        Log.d(this::class.simpleName, message)
}
