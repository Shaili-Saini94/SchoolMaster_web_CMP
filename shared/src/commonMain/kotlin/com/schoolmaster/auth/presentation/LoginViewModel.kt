package com.schoolmaster.auth.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.schoolmaster.auth.data.model.CreateSchoolRequest
import com.schoolmaster.auth.data.model.LoginRequest
import com.schoolmaster.auth.data.source.AuthApiService
import com.schoolmaster.auth.data.source.AuthLocalDataSource
import com.schoolmaster.network.ApiClient
import com.schoolmaster.network.AppError
import com.schoolmaster.network.NetworkResult
import com.schoolmaster.network.safeApiCall
import com.schoolmaster.network.toUserFriendlyMessage
import com.schoolmaster.utils.AESEncryption.encryptAES
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Clock

class LoginViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    private val _uiCreateState = MutableStateFlow(CreateSchoolUiState())
    private val _uiUpdateState = MutableStateFlow(CreateSchoolUiState())

    private val _uiFilterState = MutableStateFlow(FilterSchoolUiState())

    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()
    val uiCreateSchoolState: StateFlow<CreateSchoolUiState> = _uiCreateState.asStateFlow()
    val uiUpdateSchoolState: StateFlow<CreateSchoolUiState> = _uiUpdateState.asStateFlow()

    val uiFilterSchoolState: StateFlow<FilterSchoolUiState> = _uiFilterState.asStateFlow()

    private val authApiService = AuthApiService(ApiClient.instance)
    private val localDataSource = AuthLocalDataSource() // In a real app, this should be injected

    init {
        // Restore the logged-in user's email so it is available after a page reload.
        val savedEmail = localDataSource.getEmail().orEmpty()
        if (savedEmail.isNotBlank()) {
            _uiState.update { it.copy(email = savedEmail) }
        }
    }

    fun getToken(): String? = localDataSource.getToken()

    fun isLoggedIn(): Boolean = !localDataSource.getToken().isNullOrBlank()

    var selectedSchoolId: String = localDataSource.getSelectedSchoolId().orEmpty()
        private set

    fun setSelectedSchoolId(id: String) {
        selectedSchoolId = id
        localDataSource.saveSelectedSchoolId(id)
    }

    fun getSavedCurrentScreen(): String? = localDataSource.getCurrentScreen()
    fun saveCurrentScreen(screen: String) {
        localDataSource.saveCurrentScreen(screen)
    }

    fun reset() {
        _uiState.value = LoginUiState()
        _uiCreateState.value = CreateSchoolUiState()
        _uiUpdateState.value = CreateSchoolUiState()
        localDataSource.clearSession()
    }

    fun clearCreateSchoolState() {
        _uiCreateState.value = CreateSchoolUiState()
    }

    fun clearUpdateSchoolState() {
        _uiUpdateState.value = CreateSchoolUiState()
    }

    fun clearFilteredSchoolState() {
        _uiFilterState.value = FilterSchoolUiState()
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

            val encryptedPassword = password.encryptAES().toString().trim()
            val encryptedUserName = usernameTrimmed.encryptAES().toString().trim()

            val result = safeApiCall {
                authApiService.getUserLoginWithPassword(
                    LoginRequest(
                        usernameOrEmail = encryptedUserName,
                        password = encryptedPassword
                    )
                )
            }

            when (result) {
                is NetworkResult.Success -> {
                    val response = result.data
                    val isSuccess = response.statusCode == 200 ||
                            response.status == true ||
                            response.data?.effectiveAccessToken != null ||
                            response.response?.effectiveAccessToken != null ||
                            response.message?.equals("Success", ignoreCase = true) == true

                    if (isSuccess) {
                        val dataObj = response.data ?: response.response
                        val token = dataObj?.effectiveAccessToken ?: ""
                        val refreshToken = dataObj?.refreshToken ?: ""
                        val user = dataObj?.user
                        val name = user?.name ?: user?.username ?: usernameTrimmed
                        val username = user?.username ?: usernameTrimmed
                        val email = user?.email ?: usernameTrimmed
                        val mobile = user?.mobile ?: ""
                        val role = user?.role ?: ""
                        val userId = user?.id ?: ""

                        localDataSource.saveSession(
                            token = token,
                            name = name,
                            username = username,
                            email = email,
                            mobile = mobile,
                            role = role,
                            userId = userId,
                            refreshToken = refreshToken
                        )
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                isLoginSuccessful = true,
                                email = email
                            )
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                generalError = response.message ?: "Invalid username or password"
                            )
                        }
                    }
                }

                is NetworkResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            generalError = result.error.toUserFriendlyMessage()
                        )
                    }
                }

                NetworkResult.Loading -> { /* Handled manually */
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

            is CreateSchoolUiEvent.SchoolCategorySelected -> {
                _uiCreateState.update {
                    it.copy(
                        schoolCategoryName = event.name,
                        selectedSchoolCategoryId = event.id,
                        schoolCategoryNameError = null,
                        generalError = null,
                        isCreateSuccessful = false,
                        schoolTypeName = "",
                        selectedSchoolTypeId = "",
                        schoolTypeOptions = emptyList()
                    )
                }
                loadSchoolTypes(force = true)
            }

            CreateSchoolUiEvent.LoadSchoolCategories -> {
                loadSchoolCategories()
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

            is CreateSchoolUiEvent.SchoolTypeSelected -> {
                _uiCreateState.update {
                    it.copy(
                        schoolTypeName = event.name,
                        selectedSchoolTypeId = event.id,
                        schoolTypeNameError = null,
                        generalError = null,
                        isCreateSuccessful = false,
                        stateName = "",
                        selectedStateId = "",
                        stateOptions = emptyList()
                    )
                }
                loadStates(force = true)
            }

            CreateSchoolUiEvent.LoadSchoolTypes -> {
                loadSchoolTypes()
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

            is CreateSchoolUiEvent.StateSelected -> {
                _uiCreateState.update {
                    it.copy(
                        stateName = event.name,
                        selectedStateId = event.id,
                        stateNameError = null,
                        generalError = null,
                        isCreateSuccessful = false,
                        districtName = "",
                        selectedDistrictId = "",
                        districtOptions = emptyList(),
                        blockName = "",
                        selectedBlockId = "",
                        blockOptions = emptyList()
                    )
                }
                loadDistricts(event.id)
            }

            CreateSchoolUiEvent.LoadStates -> {
                loadStates()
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

            is CreateSchoolUiEvent.DistrictSelected -> {
                _uiCreateState.update {
                    it.copy(
                        districtName = event.name,
                        selectedDistrictId = event.id,
                        districtNameError = null,
                        generalError = null,
                        isCreateSuccessful = false,
                        blockName = "",
                        selectedBlockId = "",
                        blockOptions = emptyList()
                    )
                }
                loadBlocks(event.id)
            }

            CreateSchoolUiEvent.LoadDistricts -> {
                loadDistricts()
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

            is CreateSchoolUiEvent.BlockSelected -> {
                _uiCreateState.update {
                    it.copy(
                        blockName = event.name,
                        selectedBlockId = event.id,
                        blockNameError = null,
                        generalError = null,
                        isCreateSuccessful = false,
                        locationName = "",
                        selectedLocationId = "",
                        locationOptions = emptyList()
                    )
                }
                loadLocations(force = true)
            }

            CreateSchoolUiEvent.LoadBlocks -> {
                loadBlocks()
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

            is CreateSchoolUiEvent.LocationSelected -> {
                _uiCreateState.update {
                    it.copy(
                        locationName = event.name,
                        selectedLocationId = event.id,
                        locationNameError = null,
                        generalError = null,
                        isCreateSuccessful = false,
                        stateManagementName = "",
                        selectedStateManagementId = "",
                        stateManagementOptions = emptyList()
                    )
                }
                loadStateManagement(force = true)
            }

            CreateSchoolUiEvent.LoadLocations -> {
                loadLocations()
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

            is CreateSchoolUiEvent.StateManagementSelected -> {
                _uiCreateState.update {
                    it.copy(
                        stateManagementName = event.name,
                        selectedStateManagementId = event.id,
                        stateManagementError = null,
                        generalError = null,
                        isCreateSuccessful = false,
                        nationalManagementName = "",
                        selectedNationalManagementId = "",
                        nationalManagementOptions = emptyList()
                    )
                }
                loadNationalManagement(force = true)
            }

            CreateSchoolUiEvent.LoadStateManagement -> {
                loadStateManagement()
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

            is CreateSchoolUiEvent.NationalManagementSelected -> {
                _uiCreateState.update {
                    it.copy(
                        nationalManagementName = event.name,
                        selectedNationalManagementId = event.id,
                        nationalManagementError = null,
                        generalError = null,
                        isCreateSuccessful = false,
                        schoolStatusName = "",
                        selectedSchoolStatusId = "",
                        schoolStatusOptions = emptyList()
                    )
                }
                loadSchoolStatus(force = true)
            }

            CreateSchoolUiEvent.LoadNationalManagement -> {
                loadNationalManagement()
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

            is CreateSchoolUiEvent.SchoolStatusSelected -> {
                _uiCreateState.update {
                    it.copy(
                        schoolStatusName = event.name,
                        selectedSchoolStatusId = event.id,
                        schoolStatusNameError = null,
                        generalError = null,
                        isCreateSuccessful = false,
                        regionName = "",
                        selectedRegionId = "",
                        regionOptions = emptyList()
                    )
                }
                loadRegions(force = true)
            }

            CreateSchoolUiEvent.LoadSchoolStatus -> {
                loadSchoolStatus()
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

            is CreateSchoolUiEvent.RegionSelected -> {
                _uiCreateState.update {
                    it.copy(
                        regionName = event.name,
                        selectedRegionId = event.id,
                        regionNameError = null,
                        generalError = null,
                        isCreateSuccessful = false
                    )
                }
            }

            CreateSchoolUiEvent.LoadRegions -> {
                loadRegions()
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

    fun onUpdateSchoolEvent(event: UpdateSchoolUiEvent) {
        when (event) {
            UpdateSchoolUiEvent.GETSchoolDetails -> {
                fetchSchoolDetails(selectedSchoolId)
            }

            is UpdateSchoolUiEvent.SchoolNameChanged -> {
                _uiUpdateState.update {
                    it.copy(
                        schoolName = event.schoolName,
                        schoolNameError = null,
                        generalError = null,
                        isCreateSuccessful = false
                    )
                }
            }

            is UpdateSchoolUiEvent.UdiseCodeChanged -> {
                _uiUpdateState.update {
                    it.copy(
                        usdiseCode = event.udiseCode,
                        usdiseCodeError = null,
                        generalError = null,
                        isCreateSuccessful = false
                    )
                }
            }

            is UpdateSchoolUiEvent.SchoolCategoryChanged -> {
                _uiUpdateState.update {
                    it.copy(
                        schoolCategoryName = event.schoolCategory,
                        schoolCategoryNameError = null,
                        generalError = null,
                        isCreateSuccessful = false
                    )
                }
            }

            is UpdateSchoolUiEvent.SchoolCategorySelected -> {
                _uiUpdateState.update {
                    it.copy(
                        schoolCategoryName = event.name,
                        selectedSchoolCategoryId = event.id,
                        schoolCategoryNameError = null,
                        generalError = null,
                        isCreateSuccessful = false,
                        schoolTypeName = "",
                        selectedSchoolTypeId = "",
                        schoolTypeOptions = emptyList()
                    )
                }
                loadSchoolTypes(force = true, isUpdate = true)
            }

            UpdateSchoolUiEvent.LoadSchoolCategories -> {
                loadSchoolCategories(isUpdate = true)
            }

            is UpdateSchoolUiEvent.SchoolTypeChanged -> {
                _uiUpdateState.update {
                    it.copy(
                        schoolTypeName = event.schoolType,
                        schoolTypeNameError = null,
                        generalError = null,
                        isCreateSuccessful = false
                    )
                }
            }

            is UpdateSchoolUiEvent.SchoolTypeSelected -> {
                _uiUpdateState.update {
                    it.copy(
                        schoolTypeName = event.name,
                        selectedSchoolTypeId = event.id,
                        schoolTypeNameError = null,
                        generalError = null,
                        isCreateSuccessful = false,
                        stateName = "",
                        selectedStateId = "",
                        stateOptions = emptyList()
                    )
                }
                loadStates(force = true, isUpdate = true)
            }

            UpdateSchoolUiEvent.LoadSchoolTypes -> {
                loadSchoolTypes(isUpdate = true)
            }

            is UpdateSchoolUiEvent.StateChanged -> {
                _uiUpdateState.update {
                    it.copy(
                        stateName = event.state,
                        stateNameError = null,
                        generalError = null,
                        isCreateSuccessful = false
                    )
                }
            }

            is UpdateSchoolUiEvent.StateSelected -> {
                _uiUpdateState.update {
                    it.copy(
                        stateName = event.name,
                        selectedStateId = event.id,
                        stateNameError = null,
                        generalError = null,
                        isCreateSuccessful = false,
                        districtName = "",
                        selectedDistrictId = "",
                        districtOptions = emptyList(),
                        blockName = "",
                        selectedBlockId = "",
                        blockOptions = emptyList()
                    )
                }
                loadDistricts(event.id, isUpdate = true)
            }

            UpdateSchoolUiEvent.LoadStates -> {
                loadStates(isUpdate = true)
            }

            is UpdateSchoolUiEvent.DistrictChanged -> {
                _uiUpdateState.update {
                    it.copy(
                        districtName = event.district,
                        districtNameError = null,
                        generalError = null,
                        isCreateSuccessful = false
                    )
                }
            }

            is UpdateSchoolUiEvent.DistrictSelected -> {
                _uiUpdateState.update {
                    it.copy(
                        districtName = event.name,
                        selectedDistrictId = event.id,
                        districtNameError = null,
                        generalError = null,
                        isCreateSuccessful = false,
                        blockName = "",
                        selectedBlockId = "",
                        blockOptions = emptyList()
                    )
                }
                loadBlocks(event.id, isUpdate = true)
            }

            UpdateSchoolUiEvent.LoadDistricts -> {
                loadDistricts(isUpdate = true)
            }

            is UpdateSchoolUiEvent.BlockChanged -> {
                _uiUpdateState.update {
                    it.copy(
                        blockName = event.block,
                        blockNameError = null,
                        generalError = null,
                        isCreateSuccessful = false
                    )
                }
            }

            is UpdateSchoolUiEvent.BlockSelected -> {
                _uiUpdateState.update {
                    it.copy(
                        blockName = event.name,
                        selectedBlockId = event.id,
                        blockNameError = null,
                        generalError = null,
                        isCreateSuccessful = false,
                        locationName = "",
                        selectedLocationId = "",
                        locationOptions = emptyList()
                    )
                }
                loadLocations(force = true, isUpdate = true)
            }

            UpdateSchoolUiEvent.LoadBlocks -> {
                loadBlocks(isUpdate = true)
            }

            is UpdateSchoolUiEvent.VillageChanged -> {
                _uiUpdateState.update {
                    it.copy(
                        villageName = event.village,
                        villageNameError = null,
                        generalError = null,
                        isCreateSuccessful = false
                    )
                }
            }

            is UpdateSchoolUiEvent.ClusterChanged -> {
                _uiUpdateState.update {
                    it.copy(
                        clusterName = event.cluster,
                        clusterNameError = null,
                        generalError = null,
                        isCreateSuccessful = false
                    )
                }
            }

            is UpdateSchoolUiEvent.LocationChanged -> {
                _uiUpdateState.update {
                    it.copy(
                        locationName = event.location,
                        locationNameError = null,
                        generalError = null,
                        isCreateSuccessful = false
                    )
                }
            }

            is UpdateSchoolUiEvent.LocationSelected -> {
                _uiUpdateState.update {
                    it.copy(
                        locationName = event.name,
                        selectedLocationId = event.id,
                        locationNameError = null,
                        generalError = null,
                        isCreateSuccessful = false,
                        stateManagementName = "",
                        selectedStateManagementId = "",
                        stateManagementOptions = emptyList()
                    )
                }
                loadStateManagement(force = true, isUpdate = true)
            }

            UpdateSchoolUiEvent.LoadLocations -> {
                loadLocations(isUpdate = true)
            }

            is UpdateSchoolUiEvent.StateManagementChanged -> {
                _uiUpdateState.update {
                    it.copy(
                        stateManagementName = event.stateManagement,
                        stateManagementError = null,
                        generalError = null,
                        isCreateSuccessful = false
                    )
                }
            }

            is UpdateSchoolUiEvent.StateManagementSelected -> {
                _uiUpdateState.update {
                    it.copy(
                        stateManagementName = event.name,
                        selectedStateManagementId = event.id,
                        stateManagementError = null,
                        generalError = null,
                        isCreateSuccessful = false,
                        nationalManagementName = "",
                        selectedNationalManagementId = "",
                        nationalManagementOptions = emptyList()
                    )
                }
                loadNationalManagement(force = true, isUpdate = true)
            }

            UpdateSchoolUiEvent.LoadStateManagement -> {
                loadStateManagement(isUpdate = true)
            }

            is UpdateSchoolUiEvent.NationalManagementChanged -> {
                _uiUpdateState.update {
                    it.copy(
                        nationalManagementName = event.nationalManagement,
                        nationalManagementError = null,
                        generalError = null,
                        isCreateSuccessful = false
                    )
                }
            }

            is UpdateSchoolUiEvent.NationalManagementSelected -> {
                _uiUpdateState.update {
                    it.copy(
                        nationalManagementName = event.name,
                        selectedNationalManagementId = event.id,
                        nationalManagementError = null,
                        generalError = null,
                        isCreateSuccessful = false,
                        schoolStatusName = "",
                        selectedSchoolStatusId = "",
                        schoolStatusOptions = emptyList()
                    )
                }
                loadSchoolStatus(force = true, isUpdate = true)
            }

            UpdateSchoolUiEvent.LoadNationalManagement -> {
                loadNationalManagement(isUpdate = true)
            }

            is UpdateSchoolUiEvent.SchoolStatusChanged -> {
                _uiUpdateState.update {
                    it.copy(
                        schoolStatusName = event.schoolStatus,
                        schoolStatusNameError = null,
                        generalError = null,
                        isCreateSuccessful = false
                    )
                }
            }

            is UpdateSchoolUiEvent.SchoolStatusSelected -> {
                _uiUpdateState.update {
                    it.copy(
                        schoolStatusName = event.name,
                        selectedSchoolStatusId = event.id,
                        schoolStatusNameError = null,
                        generalError = null,
                        isCreateSuccessful = false,
                        regionName = "",
                        selectedRegionId = "",
                        regionOptions = emptyList()
                    )
                }
                loadRegions(force = true, isUpdate = true)
            }

            UpdateSchoolUiEvent.LoadSchoolStatus -> {
                loadSchoolStatus(isUpdate = true)
            }

            is UpdateSchoolUiEvent.RegionChanged -> {
                _uiUpdateState.update {
                    it.copy(
                        regionName = event.region,
                        regionNameError = null,
                        generalError = null,
                        isCreateSuccessful = false
                    )
                }
            }

            is UpdateSchoolUiEvent.RegionSelected -> {
                _uiUpdateState.update {
                    it.copy(
                        regionName = event.name,
                        selectedRegionId = event.id,
                        regionNameError = null,
                        generalError = null,
                        isCreateSuccessful = false
                    )
                }
            }

            UpdateSchoolUiEvent.LoadRegions -> {
                loadRegions(isUpdate = true)
            }

            is UpdateSchoolUiEvent.IsPmShriChanged -> {
                _uiUpdateState.update {
                    it.copy(
                        isPmShriName = event.isPmShri,
                        isPmShriNameError = null,
                        generalError = null,
                        isCreateSuccessful = false
                    )
                }
            }

            UpdateSchoolUiEvent.UpdateSchoolDetails -> {
                validateAndUpdateSchool(selectedSchoolId)
            }

            UpdateSchoolUiEvent.ClearError -> {
                clearUpdateSchoolState()
            }
        }
    }

    fun onFilterSchoolEvent(event: FilterSchoolUiEvent) {
        when (event) {
            is FilterSchoolUiEvent.StateChanged -> {
                _uiFilterState.update {
                    it.copy(
                        stateName = event.state,
                        stateNameError = null,
                        generalError = null
                    )
                }
            }

            is FilterSchoolUiEvent.StateSelected -> {
                _uiFilterState.update {
                    it.copy(
                        stateName = event.name,
                        selectedStateId = event.id,
                        stateNameError = null,
                        generalError = null,
                        districtName = "",
                        selectedDistrictId = "",
                        districtOptions = emptyList(),
                        blockName = "",
                        selectedBlockId = "",
                        blockOptions = emptyList()
                    )
                }
                loadDistricts(event.id, isFilter = true)
            }

            FilterSchoolUiEvent.LoadStates -> {
                loadStates(isFilter = true)
            }

            is FilterSchoolUiEvent.DistrictChanged -> {
                _uiFilterState.update {
                    it.copy(
                        districtName = event.district,
                        districtNameError = null,
                        generalError = null
                    )
                }
            }

            is FilterSchoolUiEvent.DistrictSelected -> {
                _uiFilterState.update {
                    it.copy(
                        districtName = event.name,
                        selectedDistrictId = event.id,
                        districtNameError = null,
                        generalError = null,
                        blockName = "",
                        selectedBlockId = "",
                        blockOptions = emptyList()
                    )
                }
                loadBlocks(event.id, isFilter = true)
            }

            FilterSchoolUiEvent.LoadDistricts -> {
                loadDistricts(isFilter = true)
            }

            is FilterSchoolUiEvent.BlockChanged -> {
                _uiFilterState.update {
                    it.copy(
                        blockName = event.block,
                        blockNameError = null,
                        generalError = null
                    )
                }
            }

            is FilterSchoolUiEvent.BlockSelected -> {
                _uiFilterState.update {
                    it.copy(
                        blockName = event.name,
                        selectedBlockId = event.id,
                        blockNameError = null,
                        generalError = null
                    )
                }
            }

            FilterSchoolUiEvent.LoadBlocks -> {
                loadBlocks(isFilter = true)
            }

            FilterSchoolUiEvent.FilterSchoolDetails -> {
                validateAndFilterSchool()
            }

            is FilterSchoolUiEvent.SchoolNameChanged -> {
                _uiFilterState.update {
                    it.copy(
                        schoolName = event.name,
                        schoolNameError = null,
                        generalError = null,
                        onFilterSuccessful = false
                    )
                }
            }

            FilterSchoolUiEvent.ClearError -> {
                clearFilteredSchoolState()
            }
        }
    }

    private fun fetchSchoolDetails(schoolId: String) {
        viewModelScope.launch {
            _uiUpdateState.update { it.copy(isLoading = true, generalError = null) }

            val token = localDataSource.getToken() ?: ""
            val result = safeApiCall { authApiService.getSchoolById(schoolId, token) }

            when (result) {
                is NetworkResult.Success -> {
                    val response = result.data
                    if (response.statusCode == 200 && response.data != null) {
                        val data = response.data
                        _uiUpdateState.update {
                            it.copy(
                                isLoading = false,
                                schoolName = data.name ?: "",
                                usdiseCode = data.udisecode ?: "",
                                selectedSchoolCategoryId = data.schoolcategoryid ?: "",
                                selectedSchoolTypeId = data.schooltypeid ?: "",
                                selectedStateId = data.stateid ?: "",
                                selectedDistrictId = data.districtid ?: "",
                                selectedBlockId = data.blockid ?: "",
                                villageName = data.village ?: "",
                                clusterName = data.cluster ?: "",
                                selectedLocationId = data.locationid ?: "",
                                selectedStateManagementId = data.statemanagementid ?: "",
                                selectedNationalManagementId = data.nationalmanagementid ?: "",
                                selectedSchoolStatusId = data.schoolstatusid ?: "",
                                selectedRegionId = data.regionid ?: "",
                                isPmShriName = data.ispmshri?.toString() ?: "false",
                                stateName = data.statename ?: "",
                                districtName = data.districtname ?: "",
                                blockName = data.blockname ?: ""
                            )
                        }
                        // Trigger loading dependent lists
                        loadSchoolCategories(isUpdate = true)
                        loadSchoolTypes(force = true, isUpdate = true)
                        loadStates(force = true, isUpdate = true)
                        loadDistricts(isUpdate = true)
                        loadBlocks(isUpdate = true)
                        loadLocations(force = true, isUpdate = true)
                        loadStateManagement(force = true, isUpdate = true)
                        loadNationalManagement(force = true, isUpdate = true)
                        loadSchoolStatus(force = true, isUpdate = true)
                        loadRegions(force = true, isUpdate = true)
                    } else {
                        _uiUpdateState.update {
                            it.copy(
                                isLoading = false,
                                generalError = response.message ?: "Failed to fetch school details"
                            )
                        }
                    }
                }

                is NetworkResult.Error -> {
                    _uiUpdateState.update {
                        it.copy(
                            isLoading = false,
                            generalError = result.error.toUserFriendlyMessage()
                        )
                    }
                }

                NetworkResult.Loading -> {}
            }
        }
    }

    private fun loadSchoolCategories(isUpdate: Boolean = false) {
        val stateFlow = if (isUpdate) _uiUpdateState else _uiCreateState
        val currentState = stateFlow.value
        if (currentState.isSchoolCategoriesLoading || currentState.schoolCategoryOptions.isNotEmpty()) {
            return
        }

        viewModelScope.launch {
            stateFlow.update {
                it.copy(
                    isSchoolCategoriesLoading = true,
                    schoolCategoriesError = null
                )
            }

            val token = localDataSource.getToken() ?: ""
            val result = safeApiCall { authApiService.getSchoolCategoryMasters(token) }

            when (result) {
                is NetworkResult.Success -> {
                    val response = result.data
                    if (response.statusCode == 200) {
                        stateFlow.update { state ->
                            val selectedName = if (state.selectedSchoolCategoryId.isNotBlank()) {
                                response.data.find { it.id == state.selectedSchoolCategoryId }?.name
                                    ?: state.schoolCategoryName
                            } else {
                                state.schoolCategoryName
                            }
                            state.copy(
                                isSchoolCategoriesLoading = false,
                                schoolCategoryOptions = response.data,
                                schoolCategoryName = selectedName,
                                schoolCategoriesError = null
                            )
                        }
                    } else {
                        stateFlow.update {
                            it.copy(
                                isSchoolCategoriesLoading = false,
                                schoolCategoriesError = response.message
                                    ?: "Unable to load school categories"
                            )
                        }
                    }
                }

                is NetworkResult.Error -> {
                    stateFlow.update {
                        it.copy(
                            isSchoolCategoriesLoading = false,
                            schoolCategoriesError = result.error.toUserFriendlyMessage()
                        )
                    }
                }

                NetworkResult.Loading -> {}
            }
        }
    }

    private fun loadSchoolTypes(force: Boolean = false, isUpdate: Boolean = false) {
        val stateFlow = if (isUpdate) _uiUpdateState else _uiCreateState
        val currentState = stateFlow.value
        if (currentState.selectedSchoolCategoryId.isBlank()) return
        if (!force && (currentState.isSchoolTypesLoading || currentState.schoolTypeOptions.isNotEmpty())) {
            return
        }

        viewModelScope.launch {
            stateFlow.update {
                it.copy(
                    isSchoolTypesLoading = true,
                    schoolTypesError = null,
                    schoolTypeOptions = emptyList()
                )
            }

            val token = localDataSource.getToken() ?: ""
            val result = safeApiCall { authApiService.getSchoolTypeMasters(token) }

            when (result) {
                is NetworkResult.Success -> {
                    val response = result.data
                    if (response.statusCode == 200 || response.data.isNotEmpty()) {
                        stateFlow.update { state ->
                            val selectedName = if (state.selectedSchoolTypeId.isNotBlank()) {
                                response.data.find { it.id == state.selectedSchoolTypeId }?.name
                                    ?: state.schoolTypeName
                            } else {
                                state.schoolTypeName
                            }
                            state.copy(
                                isSchoolTypesLoading = false,
                                schoolTypeOptions = response.data,
                                schoolTypeName = selectedName,
                                schoolTypesError = null
                            )
                        }
                    } else {
                        stateFlow.update {
                            it.copy(
                                isSchoolTypesLoading = false,
                                schoolTypesError = response.message ?: "Unable to load school types"
                            )
                        }
                    }
                }

                is NetworkResult.Error -> {
                    stateFlow.update {
                        it.copy(
                            isSchoolTypesLoading = false,
                            schoolTypesError = result.error.toUserFriendlyMessage()
                        )
                    }
                }

                NetworkResult.Loading -> {}
            }
        }
    }

    private fun loadStates(
        force: Boolean = false,
        isUpdate: Boolean = false,
        isFilter: Boolean = false
    ) {
        if (isFilter) {
            val currentState = _uiFilterState.value
            if (!force && (currentState.isStatesLoading || currentState.stateOptions.isNotEmpty())) {
                return
            }

            viewModelScope.launch {
                _uiFilterState.update {
                    it.copy(
                        isStatesLoading = true,
                        statesError = null,
                        stateOptions = emptyList()
                    )
                }

                val token = localDataSource.getToken() ?: ""
                val result = safeApiCall { authApiService.getStateMasters(token) }

                when (result) {
                    is NetworkResult.Success -> {
                        val response = result.data
                        if (response.statusCode == 200) {
                            _uiFilterState.update { state ->
                                val selectedName = if (state.selectedStateId.isNotBlank()) {
                                    response.data.find { it.id == state.selectedStateId }?.name
                                        ?: state.stateName
                                } else {
                                    state.stateName
                                }
                                state.copy(
                                    isStatesLoading = false,
                                    stateOptions = response.data,
                                    stateName = selectedName,
                                    statesError = null
                                )
                            }
                        } else {
                            _uiFilterState.update {
                                it.copy(
                                    isStatesLoading = false,
                                    statesError = response.message ?: "Unable to load states"
                                )
                            }
                        }
                    }

                    is NetworkResult.Error -> {
                        _uiFilterState.update {
                            it.copy(
                                isStatesLoading = false,
                                statesError = result.error.toUserFriendlyMessage()
                            )
                        }
                    }

                    NetworkResult.Loading -> {}
                }
            }
            return
        }

        val stateFlow = if (isUpdate) _uiUpdateState else _uiCreateState
        val currentState = stateFlow.value
        if (currentState.selectedSchoolTypeId.isBlank()) return
        if (!force && (currentState.isStatesLoading || currentState.stateOptions.isNotEmpty())) {
            return
        }

        viewModelScope.launch {
            stateFlow.update {
                it.copy(
                    isStatesLoading = true,
                    statesError = null,
                    stateOptions = emptyList()
                )
            }

            val token = localDataSource.getToken() ?: ""
            val result = safeApiCall { authApiService.getStateMasters(token) }

            when (result) {
                is NetworkResult.Success -> {
                    val response = result.data
                    if (response.statusCode == 200) {
                        stateFlow.update { state ->
                            val selectedName = if (state.selectedStateId.isNotBlank()) {
                                response.data.find { it.id == state.selectedStateId }?.name
                                    ?: state.stateName
                            } else {
                                state.stateName
                            }
                            state.copy(
                                isStatesLoading = false,
                                stateOptions = response.data,
                                stateName = selectedName,
                                statesError = null
                            )
                        }
                    } else {
                        stateFlow.update {
                            it.copy(
                                isStatesLoading = false,
                                statesError = response.message ?: "Unable to load states"
                            )
                        }
                    }
                }

                is NetworkResult.Error -> {
                    stateFlow.update {
                        it.copy(
                            isStatesLoading = false,
                            statesError = result.error.toUserFriendlyMessage()
                        )
                    }
                }

                NetworkResult.Loading -> {}
            }
        }
    }

    private fun loadDistricts(
        stateId: String? = null,
        isUpdate: Boolean = false,
        isFilter: Boolean = false
    ) {
        if (isFilter) {
            val idToLoad = stateId ?: _uiFilterState.value.selectedStateId
            if (idToLoad.isBlank()) return

            viewModelScope.launch {
                _uiFilterState.update {
                    it.copy(
                        isDistrictsLoading = true,
                        districtsError = null,
                        districtOptions = emptyList()
                    )
                }

                val token = localDataSource.getToken() ?: ""
                val result = safeApiCall { authApiService.getDistrictMasters(idToLoad, token) }

                when (result) {
                    is NetworkResult.Success -> {
                        val response = result.data
                        if (response.statusCode == 200) {
                            _uiFilterState.update { state ->
                                val selectedName = if (state.selectedDistrictId.isNotBlank()) {
                                    response.data.find { it.id == state.selectedDistrictId }?.name
                                        ?: state.districtName
                                } else {
                                    state.districtName
                                }
                                state.copy(
                                    isDistrictsLoading = false,
                                    districtOptions = response.data,
                                    districtName = selectedName,
                                    districtsError = null
                                )
                            }
                        } else {
                            _uiFilterState.update {
                                it.copy(
                                    isDistrictsLoading = false,
                                    districtsError = response.message ?: "Unable to load districts"
                                )
                            }
                        }
                    }

                    is NetworkResult.Error -> {
                        _uiFilterState.update {
                            it.copy(
                                isDistrictsLoading = false,
                                districtsError = result.error.toUserFriendlyMessage()
                            )
                        }
                    }

                    NetworkResult.Loading -> {}
                }
            }
            return
        }

        val stateFlow = if (isUpdate) _uiUpdateState else _uiCreateState
        val idToLoad = stateId ?: stateFlow.value.selectedStateId
        if (idToLoad.isBlank()) return

        viewModelScope.launch {
            stateFlow.update {
                it.copy(
                    isDistrictsLoading = true,
                    districtsError = null,
                    districtOptions = emptyList()
                )
            }

            val token = localDataSource.getToken() ?: ""
            val result = safeApiCall { authApiService.getDistrictMasters(idToLoad, token) }

            when (result) {
                is NetworkResult.Success -> {
                    val response = result.data
                    if (response.statusCode == 200) {
                        stateFlow.update { state ->
                            val selectedName = if (state.selectedDistrictId.isNotBlank()) {
                                response.data.find { it.id == state.selectedDistrictId }?.name
                                    ?: state.districtName
                            } else {
                                state.districtName
                            }
                            state.copy(
                                isDistrictsLoading = false,
                                districtOptions = response.data,
                                districtName = selectedName,
                                districtsError = null
                            )
                        }
                    } else {
                        stateFlow.update {
                            it.copy(
                                isDistrictsLoading = false,
                                districtsError = response.message ?: "Unable to load districts"
                            )
                        }
                    }
                }

                is NetworkResult.Error -> {
                    stateFlow.update {
                        it.copy(
                            isDistrictsLoading = false,
                            districtsError = result.error.toUserFriendlyMessage()
                        )
                    }
                }

                NetworkResult.Loading -> {}
            }
        }
    }

    private fun loadBlocks(
        districtId: String? = null,
        isUpdate: Boolean = false,
        isFilter: Boolean = false
    ) {
        if (isFilter) {
            val idToLoad = districtId ?: _uiFilterState.value.selectedDistrictId
            if (idToLoad.isBlank()) return

            viewModelScope.launch {
                _uiFilterState.update {
                    it.copy(
                        isBlocksLoading = true,
                        blocksError = null,
                        blockOptions = emptyList()
                    )
                }

                val token = localDataSource.getToken() ?: ""
                val result = safeApiCall { authApiService.getBlockMasters(idToLoad, token) }

                when (result) {
                    is NetworkResult.Success -> {
                        val response = result.data
                        if (response.statusCode == 200) {
                            _uiFilterState.update { state ->
                                val selectedName = if (state.selectedBlockId.isNotBlank()) {
                                    response.data.find { it.id == state.selectedBlockId }?.name
                                        ?: state.blockName
                                } else {
                                    state.blockName
                                }
                                state.copy(
                                    isBlocksLoading = false,
                                    blockOptions = response.data,
                                    blockName = selectedName,
                                    blocksError = null
                                )
                            }
                        } else {
                            _uiFilterState.update {
                                it.copy(
                                    isBlocksLoading = false,
                                    blocksError = response.message ?: "Unable to load blocks"
                                )
                            }
                        }
                    }

                    is NetworkResult.Error -> {
                        _uiFilterState.update {
                            it.copy(
                                isBlocksLoading = false,
                                blocksError = result.error.toUserFriendlyMessage()
                            )
                        }
                    }

                    NetworkResult.Loading -> {}
                }
            }
            return
        }

        val stateFlow = if (isUpdate) _uiUpdateState else _uiCreateState
        val idToLoad = districtId ?: stateFlow.value.selectedDistrictId
        if (idToLoad.isBlank()) return

        viewModelScope.launch {
            stateFlow.update {
                it.copy(
                    isBlocksLoading = true,
                    blocksError = null,
                    blockOptions = emptyList()
                )
            }

            val token = localDataSource.getToken() ?: ""
            val result = safeApiCall { authApiService.getBlockMasters(idToLoad, token) }

            when (result) {
                is NetworkResult.Success -> {
                    val response = result.data
                    if (response.statusCode == 200) {
                        stateFlow.update { state ->
                            val selectedName = if (state.selectedBlockId.isNotBlank()) {
                                response.data.find { it.id == state.selectedBlockId }?.name
                                    ?: state.blockName
                            } else {
                                state.blockName
                            }
                            state.copy(
                                isBlocksLoading = false,
                                blockOptions = response.data,
                                blockName = selectedName,
                                blocksError = null
                            )
                        }
                    } else {
                        stateFlow.update {
                            it.copy(
                                isBlocksLoading = false,
                                blocksError = response.message ?: "Unable to load blocks"
                            )
                        }
                    }
                }

                is NetworkResult.Error -> {
                    stateFlow.update {
                        it.copy(
                            isBlocksLoading = false,
                            blocksError = result.error.toUserFriendlyMessage()
                        )
                    }
                }

                NetworkResult.Loading -> {}
            }
        }
    }

    private fun loadLocations(force: Boolean = false, isUpdate: Boolean = false) {
        val stateFlow = if (isUpdate) _uiUpdateState else _uiCreateState
        val currentState = stateFlow.value
        if (!force && (currentState.isLocationsLoading || currentState.locationOptions.isNotEmpty())) {
            return
        }

        viewModelScope.launch {
            stateFlow.update {
                it.copy(
                    isLocationsLoading = true,
                    locationsError = null,
                    locationOptions = emptyList()
                )
            }

            val token = localDataSource.getToken() ?: ""
            val result = safeApiCall { authApiService.getLocationMasters(token) }

            when (result) {
                is NetworkResult.Success -> {
                    val response = result.data
                    if (response.statusCode == 200) {
                        stateFlow.update { state ->
                            val selectedName = if (state.selectedLocationId.isNotBlank()) {
                                response.data.find { it.id == state.selectedLocationId }?.name
                                    ?: state.locationName
                            } else {
                                state.locationName
                            }
                            state.copy(
                                isLocationsLoading = false,
                                locationOptions = response.data,
                                locationName = selectedName,
                                locationsError = null
                            )
                        }
                    } else {
                        stateFlow.update {
                            it.copy(
                                isLocationsLoading = false,
                                locationsError = response.message ?: "Unable to load locations"
                            )
                        }
                    }
                }

                is NetworkResult.Error -> {
                    stateFlow.update {
                        it.copy(
                            isLocationsLoading = false,
                            locationsError = result.error.toUserFriendlyMessage()
                        )
                    }
                }

                NetworkResult.Loading -> {}
            }
        }
    }

    private fun loadStateManagement(force: Boolean = false, isUpdate: Boolean = false) {
        val stateFlow = if (isUpdate) _uiUpdateState else _uiCreateState
        val currentState = stateFlow.value
        if (!force && (currentState.isStateManagementLoading || currentState.stateManagementOptions.isNotEmpty())) {
            return
        }

        viewModelScope.launch {
            stateFlow.update {
                it.copy(
                    isStateManagementLoading = true,
                    stateManagementApiError = null,
                    stateManagementOptions = emptyList()
                )
            }

            val token = localDataSource.getToken() ?: ""
            val result = safeApiCall { authApiService.getStateManagementMasters(token) }

            when (result) {
                is NetworkResult.Success -> {
                    val response = result.data
                    if (response.statusCode == 200) {
                        stateFlow.update { state ->
                            val selectedName = if (state.selectedStateManagementId.isNotBlank()) {
                                response.data.find { it.id == state.selectedStateManagementId }?.name
                                    ?: state.stateManagementName
                            } else {
                                state.stateManagementName
                            }
                            state.copy(
                                isStateManagementLoading = false,
                                stateManagementOptions = response.data,
                                stateManagementName = selectedName,
                                stateManagementApiError = null
                            )
                        }
                    } else {
                        stateFlow.update {
                            it.copy(
                                isStateManagementLoading = false,
                                stateManagementApiError = response.message
                                    ?: "Unable to load state management"
                            )
                        }
                    }
                }

                is NetworkResult.Error -> {
                    stateFlow.update {
                        it.copy(
                            isStateManagementLoading = false,
                            stateManagementApiError = result.error.toUserFriendlyMessage()
                        )
                    }
                }

                NetworkResult.Loading -> {}
            }
        }
    }

    private fun loadNationalManagement(force: Boolean = false, isUpdate: Boolean = false) {
        val stateFlow = if (isUpdate) _uiUpdateState else _uiCreateState
        val currentState = stateFlow.value
        if (!force && (currentState.isNationalManagementLoading || currentState.nationalManagementOptions.isNotEmpty())) {
            return
        }

        viewModelScope.launch {
            stateFlow.update {
                it.copy(
                    isNationalManagementLoading = true,
                    nationalManagementApiError = null,
                    nationalManagementOptions = emptyList()
                )
            }

            val token = localDataSource.getToken() ?: ""
            val result = safeApiCall { authApiService.getNationalManagementMasters(token) }

            when (result) {
                is NetworkResult.Success -> {
                    val response = result.data
                    if (response.statusCode == 200) {
                        stateFlow.update { state ->
                            val selectedName =
                                if (state.selectedNationalManagementId.isNotBlank()) {
                                    response.data.find { it.id == state.selectedNationalManagementId }?.name
                                        ?: state.nationalManagementName
                                } else {
                                    state.nationalManagementName
                                }
                            state.copy(
                                isNationalManagementLoading = false,
                                nationalManagementOptions = response.data,
                                nationalManagementName = selectedName,
                                nationalManagementApiError = null
                            )
                        }
                    } else {
                        stateFlow.update {
                            it.copy(
                                isNationalManagementLoading = false,
                                nationalManagementApiError = response.message
                                    ?: "Unable to load national management"
                            )
                        }
                    }
                }

                is NetworkResult.Error -> {
                    stateFlow.update {
                        it.copy(
                            isNationalManagementLoading = false,
                            nationalManagementApiError = result.error.toUserFriendlyMessage()
                        )
                    }
                }

                NetworkResult.Loading -> {}
            }
        }
    }

    private fun loadSchoolStatus(force: Boolean = false, isUpdate: Boolean = false) {
        val stateFlow = if (isUpdate) _uiUpdateState else _uiCreateState
        val currentState = stateFlow.value
        if (!force && (currentState.isSchoolStatusLoading || currentState.schoolStatusOptions.isNotEmpty())) {
            return
        }

        viewModelScope.launch {
            stateFlow.update {
                it.copy(
                    isSchoolStatusLoading = true,
                    schoolStatusApiError = null,
                    schoolStatusOptions = emptyList()
                )
            }

            val token = localDataSource.getToken() ?: ""
            val result = safeApiCall { authApiService.getSchoolStatusMasters(token) }

            when (result) {
                is NetworkResult.Success -> {
                    val response = result.data
                    if (response.statusCode == 200) {
                        stateFlow.update { state ->
                            val selectedName = if (state.selectedSchoolStatusId.isNotBlank()) {
                                response.data.find { it.id == state.selectedSchoolStatusId }?.name
                                    ?: state.schoolStatusName
                            } else {
                                state.schoolStatusName
                            }
                            state.copy(
                                isSchoolStatusLoading = false,
                                schoolStatusOptions = response.data,
                                schoolStatusName = selectedName,
                                schoolStatusApiError = null
                            )
                        }
                    } else {
                        stateFlow.update {
                            it.copy(
                                isSchoolStatusLoading = false,
                                schoolStatusApiError = response.message
                                    ?: "Unable to load school status"
                            )
                        }
                    }
                }

                is NetworkResult.Error -> {
                    stateFlow.update {
                        it.copy(
                            isSchoolStatusLoading = false,
                            schoolStatusApiError = result.error.toUserFriendlyMessage()
                        )
                    }
                }

                NetworkResult.Loading -> {}
            }
        }
    }

    private fun loadRegions(force: Boolean = false, isUpdate: Boolean = false) {
        val stateFlow = if (isUpdate) _uiUpdateState else _uiCreateState
        val currentState = stateFlow.value
        if (!force && (currentState.isRegionsLoading || currentState.regionOptions.isNotEmpty())) {
            return
        }

        viewModelScope.launch {
            stateFlow.update {
                it.copy(
                    isRegionsLoading = true,
                    regionsError = null,
                    regionOptions = emptyList()
                )
            }

            val token = localDataSource.getToken() ?: ""
            val result = safeApiCall { authApiService.getRegionMasters(token) }

            when (result) {
                is NetworkResult.Success -> {
                    val response = result.data
                    if (response.statusCode == 200) {
                        stateFlow.update { state ->
                            val selectedName = if (state.selectedRegionId.isNotBlank()) {
                                response.data.find { it.id == state.selectedRegionId }?.name
                                    ?: state.regionName
                            } else {
                                state.regionName
                            }
                            state.copy(
                                isRegionsLoading = false,
                                regionOptions = response.data,
                                regionName = selectedName,
                                regionsError = null
                            )
                        }
                    } else {
                        stateFlow.update {
                            it.copy(
                                isRegionsLoading = false,
                                regionsError = response.message ?: "Unable to load regions"
                            )
                        }
                    }
                }

                is NetworkResult.Error -> {
                    stateFlow.update {
                        it.copy(
                            isRegionsLoading = false,
                            regionsError = result.error.toUserFriendlyMessage()
                        )
                    }
                }

                NetworkResult.Loading -> {}
            }
        }
    }

    private fun validateAndCreateSchool() {
        val currentState = _uiCreateState.value
        val school = currentState.schoolName.trim()
        val udiseCode = currentState.usdiseCode.trim()
        val schoolCategory = currentState.schoolCategoryName.trim()
        val schoolType = currentState.schoolTypeName.trim()
        val state = currentState.stateName.trim()
        val district = currentState.districtName.trim()
        val block = currentState.blockName.trim()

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
            _uiCreateState.update {
                it.copy(
                    isLoading = true,
                    generalError = null,
                    isCreateSuccessful = false
                )
            }

            val formattedDate = getCurrentDateTime()

            val request = CreateSchoolRequest(
                name = currentState.schoolName.trim(),
                udisecode = currentState.usdiseCode.trim(),
                schoolcategoryid = currentState.selectedSchoolCategoryId,
                schooltypeid = currentState.selectedSchoolTypeId,
                stateid = currentState.selectedStateId,
                districtid = currentState.selectedDistrictId,
                blockid = currentState.selectedBlockId,
                village = currentState.villageName.trim(),
                cluster = currentState.clusterName.trim(),
                locationid = currentState.selectedLocationId,
                statemanagementid = currentState.selectedStateManagementId,
                nationalmanagementid = currentState.selectedNationalManagementId,
                schoolstatusid = currentState.selectedSchoolStatusId,
                status = 1,
                createdby = "1",
                createddate = formattedDate,
                regionid = currentState.selectedRegionId,
                ispmshri = currentState.isPmShriName.toBoolean()
            )

            val token = localDataSource.getToken() ?: ""
            val result = safeApiCall { authApiService.createSchool(request, token) }

            when (result) {
                is NetworkResult.Success -> {
                    val response = result.data
                    if (response.statusCode == 201 || response.statusCode == 200) {
                        _uiCreateState.update {
                            it.copy(
                                isLoading = false,
                                isCreateSuccessful = true
                            )
                        }
                    } else {
                        _uiCreateState.update {
                            it.copy(
                                isLoading = false,
                                generalError = response.message ?: "Failed to create school"
                            )
                        }
                    }
                }

                is NetworkResult.Error -> {
                    _uiCreateState.update {
                        it.copy(
                            isLoading = false,
                            generalError = result.error.toUserFriendlyMessage()
                        )
                    }
                }

                NetworkResult.Loading -> {}
            }
        }
    }

    private fun validateAndUpdateSchool(schoolId: String) {
        val currentState = _uiUpdateState.value
        val school = currentState.schoolName.trim()
        val udiseCode = currentState.usdiseCode.trim()
        val schoolCategory = currentState.schoolCategoryName.trim()
        val schoolType = currentState.schoolTypeName.trim()
        val state = currentState.stateName.trim()
        val district = currentState.districtName.trim()
        val block = currentState.blockName.trim()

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
            _uiUpdateState.update {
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
            _uiUpdateState.update {
                it.copy(
                    isLoading = true,
                    generalError = null,
                    isCreateSuccessful = false
                )
            }

            val formattedDate = getCurrentDateTime()

            val request = CreateSchoolRequest(
                name = currentState.schoolName.trim(),
                udisecode = currentState.usdiseCode.trim(),
                schoolcategoryid = currentState.selectedSchoolCategoryId,
                schooltypeid = currentState.selectedSchoolTypeId,
                stateid = currentState.selectedStateId,
                districtid = currentState.selectedDistrictId,
                blockid = currentState.selectedBlockId,
                village = currentState.villageName.trim(),
                cluster = currentState.clusterName.trim(),
                locationid = currentState.selectedLocationId,
                statemanagementid = currentState.selectedStateManagementId,
                nationalmanagementid = currentState.selectedNationalManagementId,
                schoolstatusid = currentState.selectedSchoolStatusId,
                status = 1,
                createdby = "1",
                createddate = formattedDate,
                regionid = currentState.selectedRegionId,
                ispmshri = currentState.isPmShriName.toBoolean()
            )

            val token = localDataSource.getToken() ?: ""
            val result = safeApiCall { authApiService.updateSchool(request, schoolId, token) }

            when (result) {
                is NetworkResult.Success -> {
                    val response = result.data
                    if (response.statusCode == 201 || response.statusCode == 200) {
                        _uiUpdateState.update {
                            it.copy(
                                isLoading = false,
                                isCreateSuccessful = true
                            )
                        }
                    } else {
                        _uiUpdateState.update {
                            it.copy(
                                isLoading = false,
                                generalError = response.message ?: "Failed to update school"
                            )
                        }
                    }
                }

                is NetworkResult.Error -> {
                    _uiUpdateState.update {
                        it.copy(
                            isLoading = false,
                            generalError = result.error.toUserFriendlyMessage()
                        )
                    }
                }

                NetworkResult.Loading -> {}
            }
        }
    }

    fun searchSchoolByUdise(
        udiseCode: String,
        onSuccess: (List<com.schoolmaster.dashboard.presentation.SchoolItem>) -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            val token = localDataSource.getToken() ?: ""
            val result = safeApiCall { authApiService.getSchoolByUdiseCode(udiseCode, token) }

            when (result) {
                is NetworkResult.Success -> {
                    val response = result.data
                    if (response.status == 1 || response.errorCode == "200") {
                        val list = response.response.orEmpty().mapIndexed { index, item ->
                            com.schoolmaster.dashboard.presentation.SchoolItem(
                                id = item.schoolId?.toString() ?: "",
                                serialNumber = (index + 1).toString().padStart(2, '0'),
                                name = item.schoolName ?: "",
                                udiseCode = item.udiseCode ?: "",
                                schoolId = item.schoolId?.toString() ?: "",
                                state = item.stateName ?: "",
                                district = item.districtName ?: "",
                                block = item.blockName ?: ""
                            )
                        }
                        onSuccess(list)
                    } else {
                        onError(response.message ?: "School not found")
                    }
                }

                is NetworkResult.Error -> {
                    onError(result.error.toUserFriendlyMessage())
                }

                NetworkResult.Loading -> {}
            }
        }
    }

    fun searchSchoolById(
        schoolId: String,
        onSuccess: (List<com.schoolmaster.dashboard.presentation.SchoolItem>) -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            val token = localDataSource.getToken() ?: ""
            val result = safeApiCall { authApiService.getSchoolById(schoolId, token) }

            when (result) {
                is NetworkResult.Success -> {
                    val response = result.data
                    if (response.statusCode == 200) {
                        val data = response.data
                        if (data != null) {
                            val item = com.schoolmaster.dashboard.presentation.SchoolItem(
                                id = data.id ?: "",
                                serialNumber = "01",
                                name = data.name ?: "",
                                udiseCode = data.udisecode ?: "",
                                schoolId = data.id ?: "",
                                state = data.statename ?: "",
                                district = data.districtname ?: "",
                                block = data.blockname ?: ""
                            )
                            onSuccess(listOf(item))
                        } else {
                            onError("School not found")
                        }
                    } else {
                        onError(response.message ?: "School not found")
                    }
                }

                is NetworkResult.Error -> {
                    onError(result.error.toUserFriendlyMessage())
                }

                NetworkResult.Loading -> {}
            }
        }
    }

    private fun validateAndFilterSchool() {
        val currentState = _uiFilterState.value
        val query = currentState.schoolName.trim()
        val state = currentState.stateName.trim()
        val district = currentState.districtName.trim()
        val block = currentState.blockName.trim()

        val hasLocationFilter = state.isNotBlank() || district.isNotBlank() || block.isNotBlank()

        // Name/UDISE search takes precedence when provided.
        if (query.isNotBlank()) {
            val isUdiseCode = query.all { it.isDigit() }
            viewModelScope.launch {
                _uiFilterState.update {
                    it.copy(
                        isLoading = true,
                        generalError = null,
                        schoolNameError = null,
                        onFilterSuccessful = false,
                        filteredSchools = emptyList()
                    )
                }

                val token = localDataSource.getToken() ?: ""
                if (isUdiseCode) {
                    val result = safeApiCall { authApiService.getSchoolByUdiseCode(query, token) }
                    when (result) {
                        is NetworkResult.Success -> {
                            val response = result.data
                            if (response.status == 1 || response.errorCode == "200") {
                                val schools = response.response.orEmpty().mapIndexed { index, item ->
                                    SchoolItem(
                                        id = item.schoolId?.toString() ?: "",
                                        serialNumber = (index + 1).toString().padStart(2, '0'),
                                        name = item.schoolName ?: "",
                                        udiseCode = item.udiseCode ?: "",
                                        schoolId = item.schoolId?.toString() ?: "",
                                        state = item.stateName ?: "",
                                        district = item.districtName ?: "",
                                        block = item.blockName ?: ""
                                    )
                                }
                                _uiFilterState.update {
                                    it.copy(
                                        isLoading = false,
                                        onFilterSuccessful = true,
                                        filteredSchools = schools,
                                        generalError = if (schools.isEmpty()) "No school found" else null
                                    )
                                }
                            } else {
                                _uiFilterState.update {
                                    it.copy(
                                        isLoading = false,
                                        generalError = response.message ?: "No school found"
                                    )
                                }
                            }
                        }

                        is NetworkResult.Error -> {
                            _uiFilterState.update {
                                it.copy(
                                    isLoading = false,
                                    generalError = result.error.toUserFriendlyMessage()
                                )
                            }
                        }

                        NetworkResult.Loading -> {}
                    }
                } else {
                    // No name-search API exists in AuthApiService; fall back to block search + local name filter.
                    if (currentState.selectedBlockId.isBlank()) {
                        _uiFilterState.update {
                            it.copy(
                                isLoading = false,
                                schoolNameError = "Select block to search by school name (or enter UDISE code)"
                            )
                        }
                        return@launch
                    }

                    val blockId = currentState.selectedBlockId
                    val result = safeApiCall { authApiService.getSchoolByBlock(blockId, token) }
                    when (result) {
                        is NetworkResult.Success -> {
                            val response = result.data
                            if (response.statusCode == 200) {
                                val schools = response.data?.mapIndexed { index, data ->
                                    SchoolItem(
                                        id = data.id ?: "",
                                        serialNumber = (index + 1).toString().padStart(2, '0'),
                                        name = data.name ?: "",
                                        udiseCode = data.udisecode ?: "",
                                        schoolId = data.id ?: "",
                                        state = currentState.stateName,
                                        district = currentState.districtName,
                                        block = currentState.blockName
                                    )
                                }?.filter {
                                    it.name.contains(query, ignoreCase = true) ||
                                        it.udiseCode.contains(query, ignoreCase = true)
                                } ?: emptyList()

                                _uiFilterState.update {
                                    it.copy(
                                        isLoading = false,
                                        onFilterSuccessful = true,
                                        filteredSchools = schools,
                                        generalError = if (schools.isEmpty()) "No school found for '$query'" else null
                                    )
                                }
                            } else {
                                _uiFilterState.update {
                                    it.copy(
                                        isLoading = false,
                                        generalError = response.message ?: "Failed to filter school"
                                    )
                                }
                            }
                        }

                        is NetworkResult.Error -> {
                            _uiFilterState.update {
                                it.copy(
                                    isLoading = false,
                                    generalError = result.error.toUserFriendlyMessage()
                                )
                            }
                        }

                        NetworkResult.Loading -> {}
                    }
                }
            }
            return
        }

        val stateError = if (state.isBlank()) "Select state" else null
        val districtError = if (district.isBlank()) "Select district" else null
        val blockError = if (block.isBlank()) "Select block" else null

        if (stateError != null || districtError != null || blockError != null) {
            _uiFilterState.update {
                it.copy(
                    stateNameError = stateError,
                    districtNameError = districtError,
                    blockNameError = blockError,
                    onFilterSuccessful = false,
                    generalError = if (!hasLocationFilter) "Enter school name/UDISE code or select location filters" else null
                )
            }
            return
        }

        viewModelScope.launch {
            _uiFilterState.update {
                it.copy(
                    isLoading = true,
                    generalError = null,
                    onFilterSuccessful = false,
                    filteredSchools = emptyList()
                )
            }

            val blockId = currentState.selectedBlockId
            val token = localDataSource.getToken() ?: ""
            val result = safeApiCall { authApiService.getSchoolByBlock(blockId, token) }

            when (result) {
                is NetworkResult.Success -> {
                    val response = result.data
                    if (response.statusCode == 200) {
                        val schools = response.data?.mapIndexed { index, data ->
                            SchoolItem(
                                id = data.id ?: "",
                                serialNumber = (index + 1).toString().padStart(2, '0'),
                                name = data.name ?: "",
                                udiseCode = data.udisecode ?: "",
                                schoolId = data.id ?: "",
                                state = currentState.stateName,
                                district = currentState.districtName,
                                block = currentState.blockName
                            )
                        } ?: emptyList()

                        _uiFilterState.update {
                            it.copy(
                                isLoading = false,
                                onFilterSuccessful = true,
                                filteredSchools = schools,
                                generalError = if (schools.isEmpty()) "No schools found" else null
                            )
                        }
                    } else {
                        _uiFilterState.update {
                            it.copy(
                                isLoading = false,
                                generalError = response.message ?: "Failed to filter school"
                            )
                        }
                    }
                }

                is NetworkResult.Error -> {
                    _uiFilterState.update {
                        it.copy(
                            isLoading = false,
                            generalError = result.error.toUserFriendlyMessage()
                        )
                    }
                }

                NetworkResult.Loading -> {}
            }
        }
    }

    fun resetFilterSuccessState() {
        _uiFilterState.update { currentState ->
            currentState.copy(
                onFilterSuccessful = false
            )
        }
    }
}

fun getCurrentDateTime(): String {
    return Clock.System.now().toString()
}
