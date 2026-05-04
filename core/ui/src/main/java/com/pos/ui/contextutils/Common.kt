package com.pos.ui.contextutils

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.widget.Toast

object Common {

    fun Context.showShortToast(message: String) =
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()


    fun haveInternetConnection(context: Context): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork ?: run {
            context.showShortToast("No internet connection available")
            return false
        }

        val networkCapabilities = connectivityManager.getNetworkCapabilities(network) ?: run {
            context.showShortToast("No internet connection available")
            return false
        }

        val isConnected = networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)

        if (!isConnected) {
            context.showShortToast("No internet connection available")
        }

        return isConnected
    }


    fun isPackageExisted(context: Context, targetPackage: String?): Boolean {
        val packages: MutableList<ApplicationInfo>?
        val pm: PackageManager = context.packageManager
        packages = pm.getInstalledApplications(0)
        for (packageInfo in packages) {
            if (packageInfo.packageName == targetPackage) return true
        }
        return false
    }

}