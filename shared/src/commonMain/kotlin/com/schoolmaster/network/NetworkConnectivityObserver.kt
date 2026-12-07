package com.schoolmaster.network

import kotlinx.coroutines.flow.StateFlow

interface NetworkConnectivityObserver {
    val isConnected: StateFlow<Boolean>
}

expect fun getNetworkConnectivityObserver(): NetworkConnectivityObserver
