package com.schoolmaster.auth.presentation

import com.schoolmaster.auth.data.model.BlockMaster
import com.schoolmaster.auth.data.model.DistrictMaster
import com.schoolmaster.auth.data.model.LocationMaster
import com.schoolmaster.auth.data.model.NationalManagementMaster
import com.schoolmaster.auth.data.model.RegionMaster
import com.schoolmaster.auth.data.model.SchoolCategoryMaster
import com.schoolmaster.auth.data.model.SchoolStatusMaster
import com.schoolmaster.auth.data.model.SchoolTypeMaster
import com.schoolmaster.auth.data.model.StateManagementMaster
import com.schoolmaster.auth.data.model.StateMaster

data class SchoolItem(
    val id: String,
    val serialNumber: String,
    val name: String,
    val udiseCode: String,
    val schoolId: String,
    val state: String,
    val district: String,
    val block: String
)

data class LoginUiState(
    val username: String = "",
    val email: String = "",
    val usernameError: String? = null,
    val password: String = "",
    val passwordError: String? = null,
    val isPasswordVisible: Boolean = false,
    val rememberMe: Boolean = false,
    val isLoading: Boolean = false,
    val generalError: String? = null,
    val isLoginSuccessful: Boolean = false
)

data class CreateSchoolUiState(
    val schoolName: String = "",
    val schoolNameError: String? = null,
    val usdiseCode: String = "",
    val usdiseCodeError: String? = null,
    val schoolCategoryName: String = "",
    val schoolCategoryNameError: String? = null,
    val selectedSchoolCategoryId: String = "",
    val schoolCategoryOptions: List<SchoolCategoryMaster> = emptyList(),
    val isSchoolCategoriesLoading: Boolean = false,
    val schoolCategoriesError: String? = null,
    val schoolTypeName: String = "",
    val schoolTypeNameError: String? = null,
    val selectedSchoolTypeId: String = "",
    val schoolTypeOptions: List<SchoolTypeMaster> = emptyList(),
    val isSchoolTypesLoading: Boolean = false,
    val schoolTypesError: String? = null,
    val stateName: String = "",
    val stateNameError: String? = null,
    val selectedStateId: String = "",
    val stateOptions: List<StateMaster> = emptyList(),
    val isStatesLoading: Boolean = false,
    val statesError: String? = null,
    val districtName: String = "",
    val districtNameError: String? = null,
    val selectedDistrictId: String = "",
    val districtOptions: List<DistrictMaster> = emptyList(),
    val isDistrictsLoading: Boolean = false,
    val districtsError: String? = null,
    val blockName: String = "",
    val blockNameError: String? = null,
    val selectedBlockId: String = "",
    val blockOptions: List<BlockMaster> = emptyList(),
    val isBlocksLoading: Boolean = false,
    val blocksError: String? = null,
    val villageName: String = "",
    val villageNameError: String? = null,
    val clusterName: String = "",
    val clusterNameError: String? = null,
    val locationName: String = "",
    val locationNameError: String? = null,
    val selectedLocationId: String = "",
    val locationOptions: List<LocationMaster> = emptyList(),
    val isLocationsLoading: Boolean = false,
    val locationsError: String? = null,
    val stateManagementName: String = "",
    val stateManagementError: String? = null,
    val selectedStateManagementId: String = "",
    val stateManagementOptions: List<StateManagementMaster> = emptyList(),
    val isStateManagementLoading: Boolean = false,
    val stateManagementApiError: String? = null,
    val nationalManagementName: String = "",
    val nationalManagementError: String? = null,
    val selectedNationalManagementId: String = "",
    val nationalManagementOptions: List<NationalManagementMaster> = emptyList(),
    val isNationalManagementLoading: Boolean = false,
    val nationalManagementApiError: String? = null,
    val schoolStatusName: String = "",
    val schoolStatusNameError: String? = null,
    val selectedSchoolStatusId: String = "",
    val schoolStatusOptions: List<SchoolStatusMaster> = emptyList(),
    val isSchoolStatusLoading: Boolean = false,
    val schoolStatusApiError: String? = null,
    val regionName: String = "",
    val regionNameError: String? = null,
    val selectedRegionId: String = "",
    val regionOptions: List<RegionMaster> = emptyList(),
    val isRegionsLoading: Boolean = false,
    val regionsError: String? = null,
    val isPmShriName: String = "",
    val isPmShriNameError: String? = null,
    val isLoading: Boolean = false,
    val generalError: String? = null,
    val isCreateSuccessful: Boolean = false
)

data class FilterSchoolUiState(
    val stateName: String = "",
    val stateNameError: String? = null,
    val selectedStateId: String = "",
    val stateOptions: List<StateMaster> = emptyList(),
    val isStatesLoading: Boolean = false,
    val statesError: String? = null,
    val districtName: String = "",
    val districtNameError: String? = null,
    val selectedDistrictId: String = "",
    val districtOptions: List<DistrictMaster> = emptyList(),
    val isDistrictsLoading: Boolean = false,
    val districtsError: String? = null,
    val blockName: String = "",
    val blockNameError: String? = null,
    val selectedBlockId: String = "",
    val blockOptions: List<BlockMaster> = emptyList(),
    val isBlocksLoading: Boolean = false,
    val blocksError: String? = null,
    val schoolName: String = "",
    val schoolNameError: String? = null,
    val isLoading: Boolean = false,
    val generalError: String? = null,
    val onFilterSuccessful: Boolean = false,
    val filteredSchools: List<SchoolItem> = emptyList()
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
    data class SchoolCategorySelected(val id: String, val name: String) : CreateSchoolUiEvent
    object LoadSchoolCategories : CreateSchoolUiEvent
    data class SchoolTypeChanged(val schoolType: String) : CreateSchoolUiEvent
    data class SchoolTypeSelected(val id: String, val name: String) : CreateSchoolUiEvent
    object LoadSchoolTypes : CreateSchoolUiEvent
    data class StateChanged(val state: String) : CreateSchoolUiEvent
    data class StateSelected(val id: String, val name: String) : CreateSchoolUiEvent
    object LoadStates : CreateSchoolUiEvent
    data class DistrictChanged(val district: String) : CreateSchoolUiEvent
    data class DistrictSelected(val id: String, val name: String) : CreateSchoolUiEvent
    object LoadDistricts : CreateSchoolUiEvent
    data class BlockChanged(val block: String) : CreateSchoolUiEvent
    data class BlockSelected(val id: String, val name: String) : CreateSchoolUiEvent
    object LoadBlocks : CreateSchoolUiEvent
    data class VillageChanged(val village: String) : CreateSchoolUiEvent
    data class ClusterChanged(val cluster: String) : CreateSchoolUiEvent
    data class LocationChanged(val location: String) : CreateSchoolUiEvent
    data class LocationSelected(val id: String, val name: String) : CreateSchoolUiEvent
    object LoadLocations : CreateSchoolUiEvent
    data class StateManagementChanged(val stateManagement: String) : CreateSchoolUiEvent
    data class StateManagementSelected(val id: String, val name: String) : CreateSchoolUiEvent
    object LoadStateManagement : CreateSchoolUiEvent
    data class NationalManagementChanged(val nationalManagement: String) : CreateSchoolUiEvent
    data class NationalManagementSelected(val id: String, val name: String) : CreateSchoolUiEvent
    object LoadNationalManagement : CreateSchoolUiEvent
    data class SchoolStatusChanged(val schoolStatus: String) : CreateSchoolUiEvent
    data class SchoolStatusSelected(val id: String, val name: String) : CreateSchoolUiEvent
    object LoadSchoolStatus : CreateSchoolUiEvent
    data class RegionChanged(val region: String) : CreateSchoolUiEvent
    data class RegionSelected(val id: String, val name: String) : CreateSchoolUiEvent
    object LoadRegions : CreateSchoolUiEvent
    data class IsPmShriChanged(val isPmShri: String) : CreateSchoolUiEvent
    object SubmitSchoolDetails : CreateSchoolUiEvent
    object ClearError : CreateSchoolUiEvent
}

sealed interface UpdateSchoolUiEvent {
    object GETSchoolDetails : UpdateSchoolUiEvent
    data class SchoolNameChanged(val schoolName: String) : UpdateSchoolUiEvent
    data class UdiseCodeChanged(val udiseCode: String) : UpdateSchoolUiEvent
    data class SchoolCategoryChanged(val schoolCategory: String) : UpdateSchoolUiEvent
    data class SchoolCategorySelected(val id: String, val name: String) : UpdateSchoolUiEvent
    object LoadSchoolCategories : UpdateSchoolUiEvent
    data class SchoolTypeChanged(val schoolType: String) : UpdateSchoolUiEvent
    data class SchoolTypeSelected(val id: String, val name: String) : UpdateSchoolUiEvent
    object LoadSchoolTypes : UpdateSchoolUiEvent
    data class StateChanged(val state: String) : UpdateSchoolUiEvent
    data class StateSelected(val id: String, val name: String) : UpdateSchoolUiEvent
    object LoadStates : UpdateSchoolUiEvent
    data class DistrictChanged(val district: String) : UpdateSchoolUiEvent
    data class DistrictSelected(val id: String, val name: String) : UpdateSchoolUiEvent
    object LoadDistricts : UpdateSchoolUiEvent
    data class BlockChanged(val block: String) : UpdateSchoolUiEvent
    data class BlockSelected(val id: String, val name: String) : UpdateSchoolUiEvent
    object LoadBlocks : UpdateSchoolUiEvent
    data class VillageChanged(val village: String) : UpdateSchoolUiEvent
    data class ClusterChanged(val cluster: String) : UpdateSchoolUiEvent
    data class LocationChanged(val location: String) : UpdateSchoolUiEvent
    data class LocationSelected(val id: String, val name: String) : UpdateSchoolUiEvent
    object LoadLocations : UpdateSchoolUiEvent
    data class StateManagementChanged(val stateManagement: String) : UpdateSchoolUiEvent
    data class StateManagementSelected(val id: String, val name: String) : UpdateSchoolUiEvent
    object LoadStateManagement : UpdateSchoolUiEvent
    data class NationalManagementChanged(val nationalManagement: String) : UpdateSchoolUiEvent
    data class NationalManagementSelected(val id: String, val name: String) : UpdateSchoolUiEvent
    object LoadNationalManagement : UpdateSchoolUiEvent
    data class SchoolStatusChanged(val schoolStatus: String) : UpdateSchoolUiEvent
    data class SchoolStatusSelected(val id: String, val name: String) : UpdateSchoolUiEvent
    object LoadSchoolStatus : UpdateSchoolUiEvent
    data class RegionChanged(val region: String) : UpdateSchoolUiEvent
    data class RegionSelected(val id: String, val name: String) : UpdateSchoolUiEvent
    object LoadRegions : UpdateSchoolUiEvent
    data class IsPmShriChanged(val isPmShri: String) : UpdateSchoolUiEvent
    object UpdateSchoolDetails : UpdateSchoolUiEvent
    object ClearError : UpdateSchoolUiEvent
}

sealed interface FilterSchoolUiEvent {
    data class StateChanged(val state: String) : FilterSchoolUiEvent
    data class StateSelected(val id: String, val name: String) : FilterSchoolUiEvent
    object LoadStates : FilterSchoolUiEvent
    data class DistrictChanged(val district: String) : FilterSchoolUiEvent
    data class DistrictSelected(val id: String, val name: String) : FilterSchoolUiEvent
    object LoadDistricts : FilterSchoolUiEvent
    data class BlockChanged(val block: String) : FilterSchoolUiEvent
    data class BlockSelected(val id: String, val name: String) : FilterSchoolUiEvent
    object LoadBlocks : FilterSchoolUiEvent
    object FilterSchoolDetails : FilterSchoolUiEvent

    data class SchoolNameChanged(val name: String) : FilterSchoolUiEvent
    object ClearError : FilterSchoolUiEvent
}