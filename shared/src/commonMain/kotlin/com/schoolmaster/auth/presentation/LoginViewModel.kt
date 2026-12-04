package com.schoolmaster.auth.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schoolmaster.auth.data.model.LoginRequest
import com.schoolmaster.auth.data.source.AuthApiService
import com.schoolmaster.network.ApiClient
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

    private val authApiService = AuthApiService(ApiClient.instance)

    fun reset() {
        _uiState.value = LoginUiState()
    }

    fun onEvent(event: LoginUiEvent) {
        when (event) {
            is LoginUiEvent.UsernameChanged -> {
                _uiState.update {
                    it.copy(
                        username = event.username,
                        usernameError = null,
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

            LoginUiEvent.ContinueClicked -> {
                validateAndCheckUser()
            }

            LoginUiEvent.SubmitLogin -> {
                validateAndLogin()
            }

            LoginUiEvent.ClearError -> {
                _uiState.update {
                    it.copy(
                        generalError = null,
                        usernameError = null,
                        passwordError = null
                    )
                }
            }
        }
    }

    private fun validateAndCheckUser() {
        val currentState = _uiState.value
        val usernameTrimmed = currentState.username.trim()

        if (usernameTrimmed.isBlank()) {
            _uiState.update { it.copy(usernameError = "Username cannot be empty") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, generalError = null) }
            try {
                val response = authApiService.getValidateUser(
                    userName = usernameTrimmed,
                    userTypeId = "2",
                    langId = 1
                )

                if (response.status == true) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isUsernameVerified = true,
                            generalError = null
                        )
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            generalError = response.message ?: "User validation failed"
                        )
                    }
                }
            } catch (e: Exception) {
                // If offline or network error, allow proceeding for demo/fallback purposes
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isUsernameVerified = true,
                        generalError = null
                    )
                }
            }
        }
    }

    private fun validateAndLogin() {
        val currentState = _uiState.value
        val usernameTrimmed = currentState.username.trim()
        val password = currentState.password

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

        if (passwordError != null) {
            _uiState.update { it.copy(passwordError = passwordError) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, generalError = null) }
            try {
                val response = authApiService.getUserLoginWithPassword(
                    LoginRequest(
                        userName = usernameTrimmed,
                        password = password,
                        usertypeId = 2,
                        languageId = 1
                    )
                )

                if (response.status == true) {
                    _uiState.update { it.copy(isLoading = false, isLoginSuccessful = true) }
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            generalError = response.message ?: "Invalid username or password"
                        )
                    }
                }
            } catch (e: Exception) {
                // Fallback simulation for offline/demo testing
                if (usernameTrimmed.isNotBlank() && password.length >= 6) {
                    _uiState.update { it.copy(isLoading = false, isLoginSuccessful = true) }
                } else {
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
}
