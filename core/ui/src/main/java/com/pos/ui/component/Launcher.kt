package com.pos.ui.component

import android.app.Activity
import android.content.Intent
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.pos.ui.contextutils.Common.showShortToast

@Composable
fun activityLauncher(
    onFailed: () -> Unit,
    onSuccess: (respData: String) -> Unit
): ManagedActivityResultLauncher<Intent, ActivityResult> {
    val context = LocalContext.current
    val launcher =
        rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result: ActivityResult ->
            when (result.resultCode) {
                Activity.RESULT_OK -> {
                    val data = result.data
                    data?.let {
                        val respData = it.getStringExtra("resp_data")
                        val resultCode = it.getBooleanExtra("result_code", false)
                        if (resultCode) onSuccess(respData.toString()) else onFailed()
                    }
                }

                Activity.RESULT_CANCELED -> {
                    context.showShortToast("Result failed")
                }

                else -> {
                    context.showShortToast("Contact WLPAY APPLICATION")
                }
            }
        }
    return launcher
}


@Composable
fun permissionLauncher(result: (Boolean) -> Unit): ManagedActivityResultLauncher<String, Boolean> {
    val launcher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted  ->
            result(isGranted )
        }
    return launcher
}