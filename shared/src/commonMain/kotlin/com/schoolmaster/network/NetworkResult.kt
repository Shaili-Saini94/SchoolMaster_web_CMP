package com.schoolmaster.network

sealed interface NetworkResult<out T> {
    data class Success<T>(val data: T) : NetworkResult<T>
    data class Error(val error: AppError) : NetworkResult<Nothing>
    data object Loading : NetworkResult<Nothing>
}
