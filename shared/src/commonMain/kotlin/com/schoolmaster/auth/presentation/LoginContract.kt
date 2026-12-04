package com.schoolmaster.auth.presentation

data class LoginUiState(
    val username: String = "",
    val usernameError: String? = null,
    val password: String = "",
    val passwordError: String? = null,
    val isPasswordVisible: Boolean = false,
    val rememberMe: Boolean = false,
    val isLoading: Boolean = false,
    val generalError: String? = null,
    val isLoginSuccessful: Boolean = false
) {
    val email: String get() = username
}

data class CreateSchoolUiState(
    val schoolName: String = "",
    val schoolNameError: String? = null,
    val usdiseCode: String = "",
    val usdiseCodeError: String? = null,
    val schoolCategoryName: String = "",
    val schoolCategoryNameError: String? = null,
    val schoolTypeName: String = "",
    val schoolTypeNameError: String? = null,
    val stateName: String = "",
    val stateNameError: String? = null,
    val districtName: String = "",
    val districtNameError: String? = null,
    val blockName: String = "",
    val blockNameError: String? = null,
    val villageName: String = "",
    val villageNameError: String? = null,
    val clusterName: String = "",
    val clusterNameError: String? = null,
    val locationName: String = "",
    val locationNameError: String? = null,
    val stateManagementName: String = "",
    val stateManagementError: String? = null,
    val nationalManagementName: String = "",
    val nationalManagementError: String? = null,
    val schoolStatusName: String = "",
    val schoolStatusNameError: String? = null,
    val regionName: String = "",
    val regionNameError: String? = null,
    val isPmShriName: String = "",
    val isPmShriNameError: String? = null,
    val isLoading: Boolean = false,
    val generalError: String? = null,
    val isCreateSuccessful: Boolean = false
)

sealed interface LoginUiEvent {
    data class UsernameChanged(val username: String) : LoginUiEvent
    data class PasswordChanged(val password: String) : LoginUiEvent
    object TogglePasswordVisibility : LoginUiEvent
    data class ToggleRememberMe(val checked: Boolean) : LoginUiEvent
    object SubmitLogin : LoginUiEvent
    object ClearError : LoginUiEvent
}

sealed interface CreateSchoolUiEvent {
    data class SchoolNameChanged(val schoolName: String) : CreateSchoolUiEvent
    data class UdiseCodeChanged(val udiseCode: String) : CreateSchoolUiEvent
    data class SchoolCategoryChanged(val schoolCategory: String) : CreateSchoolUiEvent
    data class SchoolTypeChanged(val schoolType: String) : CreateSchoolUiEvent
    data class StateChanged(val state: String) : CreateSchoolUiEvent
    data class DistrictChanged(val district: String) : CreateSchoolUiEvent
    data class BlockChanged(val block: String) : CreateSchoolUiEvent
    data class VillageChanged(val village: String) : CreateSchoolUiEvent
    data class ClusterChanged(val cluster: String) : CreateSchoolUiEvent
    data class LocationChanged(val location: String) : CreateSchoolUiEvent
    data class StateManagementChanged(val stateManagement: String) : CreateSchoolUiEvent
    data class NationalManagementChanged(val nationalManagement: String) : CreateSchoolUiEvent
    data class SchoolStatusChanged(val schoolStatus: String) : CreateSchoolUiEvent
    data class RegionChanged(val region: String) : CreateSchoolUiEvent
    data class IsPmShriChanged(val isPmShri: String) : CreateSchoolUiEvent
    object SubmitSchoolDetails : CreateSchoolUiEvent
    object ClearError : CreateSchoolUiEvent
}
