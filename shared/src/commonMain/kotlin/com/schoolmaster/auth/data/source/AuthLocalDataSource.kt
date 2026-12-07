package com.schoolmaster.auth.data.source

class AuthLocalDataSource {
    private val storage = PlatformStorage()

    fun saveSession(
        token: String,
        name: String?,
        username: String?,
        email: String?,
        mobile: String?,
        role: String?,
        userId: String?,
        refreshToken: String?
    ) {
        storage.setItem("auth_token", token)
        storage.setItem("user_name", name ?: "")
        storage.setItem("user_username", username ?: "")
        storage.setItem("user_email", email ?: "")
        storage.setItem("user_mobile", mobile ?: "")
        storage.setItem("user_role", role ?: "")
        storage.setItem("user_id", userId ?: "")
        storage.setItem("refresh_token", refreshToken ?: "")
    }

    fun saveSession(token: String, email: String) {
        saveSession(token, null, null, email, null, null, null, null)
    }

    fun getToken(): String? = storage.getItem("auth_token")?.ifBlank { null }
    fun getRefreshToken(): String? = storage.getItem("refresh_token")?.ifBlank { null }
    fun getName(): String? = storage.getItem("user_name")?.ifBlank { null }
    fun getUsername(): String? = storage.getItem("user_username")?.ifBlank { null }
    fun getEmail(): String? = storage.getItem("user_email")?.ifBlank { null }
    fun getMobile(): String? = storage.getItem("user_mobile")?.ifBlank { null }
    fun getRole(): String? = storage.getItem("user_role")?.ifBlank { null }
    fun getUserId(): String? = storage.getItem("user_id")?.ifBlank { null }

    fun saveCurrentScreen(screen: String) {
        storage.setItem("current_screen", screen)
    }

    fun getCurrentScreen(): String? = storage.getItem("current_screen")?.ifBlank { null }

    fun saveSelectedSchoolId(id: String) {
        storage.setItem("selected_school_id", id)
    }

    fun getSelectedSchoolId(): String? = storage.getItem("selected_school_id")?.ifBlank { null }

    fun clearSession() {
        storage.clear()
    }
}
