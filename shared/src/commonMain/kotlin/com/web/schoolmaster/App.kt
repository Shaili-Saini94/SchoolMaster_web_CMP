package com.web.schoolmaster

import androidx.compose.runtime.*
import androidx.compose.ui.tooling.preview.Preview
import com.web.schoolmaster.theme.SchoolMasterTheme
import com.schoolmaster.auth.presentation.LoginScreen
import com.schoolmaster.auth.presentation.LoginViewModel
import com.schoolmaster.dashboard.presentation.CreateBulkSchoolScreen
import com.schoolmaster.dashboard.presentation.CreateSchoolScreen
import com.schoolmaster.dashboard.presentation.DashboardScreen
import com.schoolmaster.dashboard.presentation.SchoolFilterListScreen
import com.schoolmaster.dashboard.presentation.UpdateSchoolScreen

// Simple screen routes for app-level navigation.
private enum class AppScreen {
    Dashboard,
    CreateSchool,
    UpdateSchool,
    SchoolFilterList,

    CreateBulkSchool
}

@Composable
@Preview
fun App() {
    SchoolMasterTheme {
        val loginViewModel = remember { LoginViewModel() }
        var isLoggedIn by remember { mutableStateOf(loginViewModel.isLoggedIn()) }

        var currentScreen by remember {
            mutableStateOf(
                when (loginViewModel.getSavedCurrentScreen()) {
                    "CreateSchool" -> AppScreen.CreateSchool
                    "UpdateSchool" -> AppScreen.UpdateSchool
                    "SchoolFilterList" -> AppScreen.SchoolFilterList
                    "CreateBulkSchool" -> AppScreen.CreateBulkSchool
                    else -> AppScreen.Dashboard
                }
            )
        }

        var previousScreen by remember { mutableStateOf<AppScreen?>(null) }

        fun navigateTo(screen: AppScreen) {
            previousScreen = currentScreen
            currentScreen = screen
            loginViewModel.saveCurrentScreen(
                when (screen) {
                    AppScreen.CreateSchool -> "CreateSchool"
                    AppScreen.UpdateSchool -> "UpdateSchool"
                    AppScreen.SchoolFilterList -> "SchoolFilterList"
                    AppScreen.CreateBulkSchool -> "CreateBulkSchool"
                    else -> "Dashboard"
                }
            )
        }

        if (!isLoggedIn) {
            LoginScreen(
                viewModel = loginViewModel,
                onLoginSuccess = {
                    isLoggedIn = true
                    navigateTo(AppScreen.Dashboard)
                }
            )
        } else {
            when (currentScreen) {
                AppScreen.Dashboard -> DashboardScreen(
                    viewModel = loginViewModel,
                    username = loginViewModel.uiState.value.username.ifBlank { "admin" },
                    onAllSchool = {
                        loginViewModel.clearFilteredSchoolState()
                        navigateTo(AppScreen.SchoolFilterList)
                    },
                    onAddSchool = {
                        loginViewModel.clearCreateSchoolState()
                        navigateTo(AppScreen.CreateSchool)
                    },
                    onCreateBulkSchool = {
                        loginViewModel.clearCreateSchoolState()
                        navigateTo(AppScreen.CreateBulkSchool)
                    },
                    onUpdateSchool = { schoolId ->
                        loginViewModel.clearUpdateSchoolState()
                        loginViewModel.setSelectedSchoolId(schoolId)
                        navigateTo(AppScreen.UpdateSchool)
                    },
                    onLogout = {
                        loginViewModel.reset()
                        isLoggedIn = false
                        navigateTo(AppScreen.Dashboard)
                    }
                )

                AppScreen.CreateSchool -> CreateSchoolScreen(
                    viewModel = loginViewModel,
                    token = "",
                    userEmail = loginViewModel.uiState.value.username.ifBlank { "admin" },
                    onBackDashboard = { navigateTo(AppScreen.Dashboard) },
                    onLogout = {
                        loginViewModel.reset()
                        isLoggedIn = false
                        navigateTo(AppScreen.Dashboard)
                    },
                    onCreateSuccessfully = {
                        navigateTo(AppScreen.Dashboard)
                    }
                )

                AppScreen.UpdateSchool -> UpdateSchoolScreen(
                    viewModel = loginViewModel,
                    userEmail = loginViewModel.uiState.value.username.ifBlank { "admin" },
                    isFromFilterList = previousScreen == AppScreen.SchoolFilterList,
                    onBackDashboard = {
                        navigateTo(AppScreen.Dashboard)
                    },
                    onBackSchoolList = { navigateTo(AppScreen.SchoolFilterList) },
                    onLogout = {
                        loginViewModel.reset()
                        isLoggedIn = false
                        navigateTo(AppScreen.Dashboard)
                    },
                    onUpdateSuccessfully = {
                        if (previousScreen == AppScreen.SchoolFilterList) {
                            navigateTo(AppScreen.SchoolFilterList)
                        } else {
                            navigateTo(AppScreen.Dashboard)
                        }
                    }
                )

                AppScreen.SchoolFilterList -> SchoolFilterListScreen(
                    viewModel = loginViewModel,
                    userEmail = loginViewModel.uiState.value.username.ifBlank { "admin" },
                    onBackDashboard = { navigateTo(AppScreen.Dashboard) },
                    onUpdateSchool = { schoolId ->
                        loginViewModel.clearUpdateSchoolState()
                        loginViewModel.setSelectedSchoolId(schoolId)
                        navigateTo(AppScreen.UpdateSchool)
                    },
                    onLogout = {
                        loginViewModel.reset()
                        isLoggedIn = false
                        navigateTo(AppScreen.Dashboard)
                    },
                    onFilterSuccessfully = {
                        // Handle the success case if needed
                    }
                )

                AppScreen.CreateBulkSchool -> CreateBulkSchoolScreen(
                    viewModel = loginViewModel,
                    userEmail = loginViewModel.uiState.value.username.ifBlank { "admin" },
                    onBackDashboard = { navigateTo(AppScreen.Dashboard) },
                    onLogout = {
                        loginViewModel.reset()
                        isLoggedIn = false
                        navigateTo(AppScreen.Dashboard)
                    },
                    onCreateSchoolSuccessfully = {
                        // Handle the success case if needed
                    }
                )
            }
        }
    }
}
