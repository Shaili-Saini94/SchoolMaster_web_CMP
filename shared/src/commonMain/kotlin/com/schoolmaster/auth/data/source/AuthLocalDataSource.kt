package com.schoolmaster.auth.data.source

class AuthLocalDataSource {
    private val memoryStorage = mutableMapOf<String, String>()

    fun saveSession(token: String, email: String) {
        memoryStorage["auth_token"] = token
        memoryStorage["user_email"] = email
    }

    fun getToken(): String? = memoryStorage["auth_token"]

    fun getEmail(): String? = memoryStorage["user_email"]

    fun clearSession() {
        memoryStorage.clear()
    }
}
