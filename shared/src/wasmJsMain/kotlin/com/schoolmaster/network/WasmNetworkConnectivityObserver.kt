package com.schoolmaster.network

import kotlinx.browser.window
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class WasmNetworkConnectivityObserver : NetworkConnectivityObserver {
    private val _isConnected = MutableStateFlow(true)
    override val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

    init {
        try {
            _isConnected.value = isOnline()
            window.addEventListener("online", { _isConnected.value = true })
            window.addEventListener("offline", { _isConnected.value = false })
        } catch (e: Exception) {
            // Fallback
        }
    }
}

@OptIn(kotlin.js.ExperimentalWasmJsInterop::class)
private fun isOnline(): Boolean = js("window.navigator.onLine")
