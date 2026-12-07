package com.schoolmaster.network

import kotlinx.browser.window
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class JsNetworkConnectivityObserver : NetworkConnectivityObserver {
    private val _isConnected = MutableStateFlow(window.navigator.onLine)
    override val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

    init {
        window.addEventListener("online", { _isConnected.value = true })
        window.addEventListener("offline", { _isConnected.value = false })
    }
}
