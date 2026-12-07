package com.schoolmaster.network

actual fun getNetworkConnectivityObserver(): NetworkConnectivityObserver {
    return JsNetworkConnectivityObserver()
}
