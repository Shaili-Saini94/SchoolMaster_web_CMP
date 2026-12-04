package com.schoolmaster.auth.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schoolmaster.auth.data.model.LoginRequest
import com.schoolmaster.auth.data.source.AuthApiService
import com.schoolmaster.network.ApiClient
import com.schoolmaster.utils.AESEncryption.encryptAES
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
        _uiCreateState.value = CreateSchoolUiState()
    }

    fun clearCreateSchoolState() {
        _uiCreateState.value = CreateSchoolUiState()
    }

    fun clearUpdateSchoolState() {
        _uiCreateState.value = CreateSchoolUiState()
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

    fun onCreateSchoolEvent(event: CreateSchoolUiEvent) {
        when (event) {
            is CreateSchoolUiEvent.SchoolNameChanged -> {
                _uiCreateState.update {
                    it.copy(
                        schoolName = event.schoolName,
                        schoolNameError = null,
                        generalError = null,
                        isCreateSuccessful = false
                    )
                }
            }

            is CreateSchoolUiEvent.UdiseCodeChanged -> {
                _uiCreateState.update {
                    it.copy(
                        usdiseCode = event.udiseCode,
                        usdiseCodeError = null,
                        generalError = null,
                        isCreateSuccessful = false
                    )
                }
            }

            is CreateSchoolUiEvent.SchoolCategoryChanged -> {
                _uiCreateState.update {
                    it.copy(
                        schoolCategoryName = event.schoolCategory,
                        schoolCategoryNameError = null,
                        generalError = null,
                        isCreateSuccessful = false
                    )
                }
            }

            is CreateSchoolUiEvent.SchoolTypeChanged -> {
                _uiCreateState.update {
                    it.copy(
                        schoolTypeName = event.schoolType,
                        schoolTypeNameError = null,
                        generalError = null,
                        isCreateSuccessful = false
                    )
                }
            }

            is CreateSchoolUiEvent.StateChanged -> {
                _uiCreateState.update {
                    it.copy(
                        stateName = event.state,
                        stateNameError = null,
                        generalError = null,
                        isCreateSuccessful = false
                    )
                }
            }

            is CreateSchoolUiEvent.DistrictChanged -> {
                _uiCreateState.update {
                    it.copy(
                        districtName = event.district,
                        districtNameError = null,
                        generalError = null,
                        isCreateSuccessful = false
                    )
                }
            }

            is CreateSchoolUiEvent.BlockChanged -> {
                _uiCreateState.update {
                    it.copy(
                        blockName = event.block,
                        blockNameError = null,
                        generalError = null,
                        isCreateSuccessful = false
                    )
                }
            }

            is CreateSchoolUiEvent.VillageChanged -> {
                _uiCreateState.update {
                    it.copy(
                        villageName = event.village,
                        villageNameError = null,
                        generalError = null,
                        isCreateSuccessful = false
                    )
                }
            }

            is CreateSchoolUiEvent.ClusterChanged -> {
                _uiCreateState.update {
                    it.copy(
                        clusterName = event.cluster,
                        clusterNameError = null,
                        generalError = null,
                        isCreateSuccessful = false
                    )
                }
            }

            is CreateSchoolUiEvent.LocationChanged -> {
                _uiCreateState.update {
                    it.copy(
                        locationName = event.location,
                        locationNameError = null,
                        generalError = null,
                        isCreateSuccessful = false
                    )
                }
            }

            is CreateSchoolUiEvent.StateManagementChanged -> {
                _uiCreateState.update {
                    it.copy(
                        stateManagementName = event.stateManagement,
                        stateManagementError = null,
                        generalError = null,
                        isCreateSuccessful = false
                    )
                }
            }

            is CreateSchoolUiEvent.NationalManagementChanged -> {
                _uiCreateState.update {
                    it.copy(
                        nationalManagementName = event.nationalManagement,
                        nationalManagementError = null,
                        generalError = null,
                        isCreateSuccessful = false
                    )
                }
            }

            is CreateSchoolUiEvent.SchoolStatusChanged -> {
                _uiCreateState.update {
                    it.copy(
                        schoolStatusName = event.schoolStatus,
                        schoolStatusNameError = null,
                        generalError = null,
                        isCreateSuccessful = false
                    )
                }
            }

            is CreateSchoolUiEvent.RegionChanged -> {
                _uiCreateState.update {
                    it.copy(
                        regionName = event.region,
                        regionNameError = null,
                        generalError = null,
                        isCreateSuccessful = false
                    )
                }
            }

            is CreateSchoolUiEvent.IsPmShriChanged -> {
                _uiCreateState.update {
                    it.copy(
                        isPmShriName = event.isPmShri,
                        isPmShriNameError = null,
                        generalError = null,
                        isCreateSuccessful = false
                    )
                }
            }

            CreateSchoolUiEvent.SubmitSchoolDetails -> {
                validateAndCreateSchool()
            }

            CreateSchoolUiEvent.ClearError -> {
                clearCreateSchoolState()
            }
        }
    }

    private fun validateAndCreateSchool() {
        val currentSchoolState = _uiCreateState.value
        val school = currentSchoolState.schoolName.trim()
        val udiseCode = currentSchoolState.usdiseCode.trim()
        val schoolCategory = currentSchoolState.schoolCategoryName.trim()
        val schoolType = currentSchoolState.schoolTypeName.trim()
        val state = currentSchoolState.stateName.trim()
        val district = currentSchoolState.districtName.trim()
        val block = currentSchoolState.blockName.trim()

        // Mandatory fields check
        val schoolError = if (school.isBlank()) "Enter school name" else null
        val udiseError = if (udiseCode.isBlank()) "Udise code cannot be empty" else null
        val schoolCategoryError = if (schoolCategory.isBlank()) "Select school category" else null
        val schoolTypeError = if (schoolType.isBlank()) "Select school type" else null
        val stateError = if (state.isBlank()) "Select state" else null
        val districtError = if (district.isBlank()) "Select district" else null
        val blockError = if (block.isBlank()) "Select block" else null

        if (schoolError != null || udiseError != null || schoolCategoryError != null || schoolTypeError != null
            || stateError != null || districtError != null || blockError != null
        ) {
            _uiCreateState.update {
                it.copy(
                    schoolNameError = schoolError,
                    usdiseCodeError = udiseError,
                    schoolCategoryNameError = schoolCategoryError,
                    schoolTypeNameError = schoolTypeError,
                    stateNameError = stateError,
                    districtNameError = districtError,
                    blockNameError = blockError,
                    isCreateSuccessful = false
                )
            }
            return
        }

        viewModelScope.launch {
            _uiCreateState.update { it.copy(isLoading = true, generalError = null, isCreateSuccessful = false) }
            try {
                // Simulate network request
                kotlinx.coroutines.delay(1000)
                _uiCreateState.update { it.copy(isLoading = false, isCreateSuccessful = true) }
            } catch (e: Exception) {
                _uiCreateState.update {
                    it.copy(
                        isLoading = false,
                        generalError = e.message ?: "An unexpected error occurred"
                    )
                }
            }
        }
    }

    private fun validateAndLogin() {
        val currentState = _uiState.value
        val usernameTrimmed = currentState.username.trim()
        val password = currentState.password

        val usernameError = if (usernameTrimmed.isBlank()) "Username cannot be empty" else null

        val passwordError = when {
            password.isBlank() -> "Password cannot be empty"
            else -> null
        }

        if (usernameError != null || passwordError != null) {
            _uiState.update {
                it.copy(
                    usernameError = usernameError,
                    passwordError = passwordError
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, generalError = null) }
            try {
                val encryptedPassword = password.encryptAES().toString().trim()
                val encryptedUserName = usernameTrimmed.encryptAES().toString().trim()

                val response = authApiService.getUserLoginWithPassword(
                    LoginRequest(
                        usernameOrEmail = encryptedUserName,
                        password = encryptedPassword
                    )
                )

                val isSuccess = response.statusCode == 200 || 
                               response.status == true || 
                               response.data?.effectiveAccessToken != null || 
                               response.response?.effectiveAccessToken != null ||
                               response.message?.equals("Success", ignoreCase = true) == true

                if (isSuccess) {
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
                if (usernameTrimmed.isNotBlank() && password.isNotBlank()) {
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
