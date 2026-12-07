package com.schoolmaster.network

import android.content.Context

private lateinit var appContext: Context

fun initNetworkObserver(context: Context) {
    appContext = context.applicationContext
}

actual fun getNetworkConnectivityObserver(): NetworkConnectivityObserver {
    return AndroidNetworkConnectivityObserver(appContext)
}
