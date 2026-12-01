package com.schoolmaster.auth.domain.repository

import com.schoolmaster.auth.domain.model.User

interface AuthRepository {
    suspend fun login(email: String, password: String): Result<User>
    suspend fun getCurrentUser(): User?
    suspend fun logout()
}
