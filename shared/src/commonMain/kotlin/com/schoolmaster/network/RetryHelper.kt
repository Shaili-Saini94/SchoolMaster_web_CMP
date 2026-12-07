package com.schoolmaster.network

import kotlinx.coroutines.delay
import kotlinx.io.IOException

suspend fun <T> retryWithBackoff(
    times: Int = 3,
    initialDelay: Long = 1000, // 1 second
    maxDelay: Long = 5000,    // 5 seconds
    factor: Double = 2.0,
    block: suspend () -> T
): T {
    var currentDelay = initialDelay
    repeat(times - 1) {
        try {
            return block()
        } catch (e: IOException) {
            // Only retry on IOExceptions (Network issues)
        } catch (e: Exception) {
            // Check for Ktor generic network errors
            val message = e.message ?: ""
            if (!message.contains("Fail to fetch", ignoreCase = true) && 
                !message.contains("NetworkError", ignoreCase = true)) {
                throw e
            }
        }
        delay(currentDelay)
        currentDelay = (currentDelay * factor).toLong().coerceAtMost(maxDelay)
    }
    return block() // Last attempt
}
