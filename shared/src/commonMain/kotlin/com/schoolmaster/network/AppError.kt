package com.schoolmaster.network

sealed interface AppError {
    data object Network : AppError
    data object Timeout : AppError
    data object Unauthorized : AppError
    data object Forbidden : AppError
    data object NotFound : AppError
    data object Conflict : AppError
    data object TooManyRequests : AppError
    data class ServerError(val code: Int, val message: String?) : AppError
    data class ValidationError(val message: String?) : AppError
    data class Unknown(val throwable: Throwable? = null) : AppError
    data class MalformedResponse(val message: String?) : AppError
}

fun AppError.toUserFriendlyMessage(): String {
    return when (this) {
        AppError.Network -> "No internet connection. Please check your network settings."
        AppError.Timeout -> "The request timed out. Please try again later."
        AppError.Unauthorized -> "Your session has expired. Please log in again."
        AppError.Forbidden -> "You don't have permission to perform this action."
        AppError.NotFound -> "The requested resource was not found."
        AppError.Conflict -> "A conflict occurred. Please refresh and try again."
        AppError.TooManyRequests -> "Too many requests. Please wait a moment."
        is AppError.ServerError -> "A server error occurred (Error $code). Please try again later."
        is AppError.ValidationError -> message ?: "Please check the information you entered."
        is AppError.MalformedResponse -> "We received an unexpected response from the server."
        is AppError.Unknown -> "An unexpected error occurred. Please try again."
    }
}
