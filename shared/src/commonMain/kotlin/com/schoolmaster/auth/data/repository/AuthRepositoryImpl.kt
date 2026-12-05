package com.schoolmaster.auth.data.repository

import com.schoolmaster.auth.data.model.CreateSchoolRequest
import com.schoolmaster.auth.data.model.CreateSchoolResponse
import com.schoolmaster.auth.data.source.AuthLocalDataSource
import com.schoolmaster.auth.domain.model.User
import com.schoolmaster.auth.domain.repository.AuthRepository

class AuthRepositoryImpl(
    private val localDataSource: AuthLocalDataSource
) : AuthRepository {

    override suspend fun login(email: String, password: String): Result<User> {
        return try {
            // Simulate network request / API call
            if (email == "admin@schoolmaster.com" && password == "password123") {
                val user = User(
                    id = "usr_12345",
                    email = email,
                    name = "Admin User",
                    role = "Administrator"
                )
                localDataSource.saveSession("mock_jwt_token_xyz789", email)
                Result.success(user)
            } else {
                Result.failure(Exception("Invalid email or password"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getCurrentUser(): User? {
        val email = localDataSource.getEmail() ?: return null
        return User(
            id = "usr_12345",
            email = email,
            name = "Admin User",
            role = "Administrator"
        )
    }

    override suspend fun logout() {
        localDataSource.clearSession()
    }

    override suspend fun createSchool(request: CreateSchoolRequest): Result<CreateSchoolResponse> {
        TODO("Not yet implemented")
    }
}
