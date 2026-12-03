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

    private val _uiCreateState = MutableStateFlow(CreateSchoolUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    val uiCreateSchoolState: StateFlow<CreateSchoolUiState> = _uiCreateState.asStateFlow()

    fun reset() {
        _uiState.value = LoginUiState()
    }

    fun onEvent(event: LoginUiEvent) {
        when (event) {
            is LoginUiEvent.EmailChanged -> {
                _uiState.update {
                    it.copy(
                        email = event.email,
                        emailError = null,
                        generalError = null
                    )
                }
            }

            is LoginUiEvent.PasswordChanged -> {
                _uiState.update {
                    it.copy(
                        password = event.password,
                        passwordError = null,
                        generalError = null
                    )
                }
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
                _uiState.update {
                    it.copy(
                        generalError = null,
                        emailError = null,
                        passwordError = null
                    )
                }
            }
        }
    }

    private fun validateAndLogin() {
        val currentState = _uiState.value
        val emailTrimmed = currentState.email.trim()
        val password = currentState.password

        val emailRegex = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
        val emailError = when {
            emailTrimmed.isBlank() -> "Email cannot be empty"
            !emailRegex.matches(emailTrimmed) -> "Enter a valid email address"
            else -> null
        }

        val hasLength = password.length >= 6
        val hasUppercase = password.any { it.isUpperCase() }
        val hasSpecial = password.any { !it.isLetterOrDigit() }
        val hasDigit = password.any { it.isDigit() }

        val passwordError = when {
            password.isBlank() -> "Password cannot be empty"
            !hasLength || !hasUppercase || !hasSpecial || !hasDigit ->
                "Must be ≥ 6 chars, with 1 capital letter, 1 special character & 1 digit"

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

                // Accept any valid email and properly validated password
                _uiState.update { it.copy(isLoading = false, isLoginSuccessful = true) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        generalError = e.message ?: "An unexpected error occurred"
                    )
                }
            }
        }
    }
}
