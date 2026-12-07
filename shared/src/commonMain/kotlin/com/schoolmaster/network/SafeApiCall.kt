package com.schoolmaster.network

import io.ktor.client.call.NoTransformationFoundException
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.RedirectResponseException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.http.HttpStatusCode
import kotlinx.io.IOException

suspend fun <T> safeApiCall(block: suspend () -> T): NetworkResult<T> {
    return try {
        NetworkResult.Success(block())
    } catch (e: Exception) {
        NetworkResult.Error(mapExceptionToAppError(e))
    }
}

fun mapExceptionToAppError(e: Exception): AppError {
    return when (e) {
        is HttpRequestTimeoutException -> AppError.Timeout
        is IOException -> AppError.Network
        is ClientRequestException -> {
            mapHttpStatusCodeToAppError(e.response.status)
        }
        is ServerResponseException -> {
            AppError.ServerError(e.response.status.value, e.message)
        }
        is RedirectResponseException -> AppError.Unknown(e)
        is NoTransformationFoundException -> AppError.MalformedResponse(e.message)
        else -> {
            // Handle Ktor "Fail to fetch" which is often a generic Exception/Throwable in JS/Wasm
            val message = e.message ?: ""
            if (message.contains("Fail to fetch", ignoreCase = true) || 
                message.contains("Failed to fetch", ignoreCase = true) ||
                message.contains("NetworkError", ignoreCase = true)) {
                AppError.Network
            } else {
                AppError.Unknown(e)
            }
        }
    }
}

fun mapHttpStatusCodeToAppError(status: HttpStatusCode): AppError {
    return when (status) {
        HttpStatusCode.BadRequest -> AppError.ValidationError("Bad Request")
        HttpStatusCode.Unauthorized -> AppError.Unauthorized
        HttpStatusCode.Forbidden -> AppError.Forbidden
        HttpStatusCode.NotFound -> AppError.NotFound
        HttpStatusCode.Conflict -> AppError.Conflict
        HttpStatusCode.TooManyRequests -> AppError.TooManyRequests
        HttpStatusCode.UnprocessableEntity -> AppError.ValidationError("Validation Failed")
        else -> AppError.ServerError(status.value, status.description)
    }
}
