package com.schoolmaster.auth.domain.usecase

import com.schoolmaster.auth.domain.model.User
import com.schoolmaster.auth.domain.repository.AuthRepository

class AuthenticateUserUseCase(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String): Result<User> {
        val trimmedEmail = email.trim()
        if (trimmedEmail.isBlank()) {
            return Result.failure(IllegalArgumentException("Email cannot be empty."))
        }
        if (password.length < 1) {
            return Result.failure(IllegalArgumentException("Password cannot be empty."))
        }
        return authRepository.login(trimmedEmail, password)
    }
}
