package com.schoolmaster.auth.presentation

data class LoginUiState(
    val email: String = "",
    val emailError: String? = null,
    val password: String = "",
    val passwordError: String? = null,
    val isPasswordVisible: Boolean = false,
    val rememberMe: Boolean = false,
    val isLoading: Boolean = false,
    val generalError: String? = null,
    val isLoginSuccessful: Boolean = false
)

sealed interface LoginUiEvent {
    data class EmailChanged(val email: String) : LoginUiEvent
    data class PasswordChanged(val password: String) : LoginUiEvent
    object TogglePasswordVisibility : LoginUiEvent
    data class ToggleRememberMe(val checked: Boolean) : LoginUiEvent
    object SubmitLogin : LoginUiEvent
    object ClearError : LoginUiEvent
}
