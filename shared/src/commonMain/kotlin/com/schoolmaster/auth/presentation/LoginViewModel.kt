package com.schoolmaster.auth.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEvent(event: LoginUiEvent) {
        when (event) {
            is LoginUiEvent.EmailChanged -> {
                _uiState.update { it.copy(email = event.email, emailError = null, generalError = null) }
            }
            is LoginUiEvent.PasswordChanged -> {
                _uiState.update { it.copy(password = event.password, passwordError = null, generalError = null) }
            }
            LoginUiEvent.TogglePasswordVisibility -> {
                _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
            }
            is LoginUiEvent.ToggleRememberMe -> {
                _uiState.update { it.copy(rememberMe = event.checked) }
            }
            LoginUiEvent.SubmitLogin -> {
                validateAndLogin()
            }
            LoginUiEvent.ClearError -> {
                _uiState.update { it.copy(generalError = null, emailError = null, passwordError = null) }
            }
        }
    }

    private fun validateAndLogin() {
        val currentState = _uiState.value
        val emailTrimmed = currentState.email.trim()

        val emailError = when {
            emailTrimmed.isBlank() -> "Email cannot be empty"
            !emailTrimmed.contains("@") || !emailTrimmed.contains(".") -> "Enter a valid email address"
            else -> null
        }

        val passwordError = when {
            currentState.password.length < 6 -> "Password must be at least 6 characters"
            else -> null
        }

        if (emailError != null || passwordError != null) {
            _uiState.update { it.copy(emailError = emailError, passwordError = passwordError) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, generalError = null) }
            try {
                // Simulate network authentication request
                kotlinx.coroutines.delay(1500)

                if (emailTrimmed == "admin@schoolmaster.com" && currentState.password == "password123") {
                    _uiState.update { it.copy(isLoading = false, isLoginSuccessful = true) }
                } else {
                    _uiState.update { it.copy(isLoading = false, generalError = "Invalid email or password (try admin@schoolmaster.com / password123)") }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, generalError = e.message ?: "An unexpected error occurred") }
            }
        }
    }
}
