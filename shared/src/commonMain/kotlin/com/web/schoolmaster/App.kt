package com.web.schoolmaster

import androidx.compose.runtime.*
import androidx.compose.ui.tooling.preview.Preview
import com.web.schoolmaster.theme.SchoolMasterTheme
import com.schoolmaster.auth.presentation.LoginScreen
import com.schoolmaster.auth.presentation.LoginViewModel
import com.schoolmaster.dashboard.presentation.CreateSchoolScreen
import com.schoolmaster.dashboard.presentation.DashboardScreen
import com.schoolmaster.dashboard.presentation.UpdateSchoolScreen

// Simple screen routes for app-level navigation.
private enum class AppScreen {
    Dashboard,
    CreateSchool,
    UpdateSchool
}

@Composable
@Preview
fun App() {
    SchoolMasterTheme {
        val loginViewModel = remember { LoginViewModel() }
        var isLoggedIn by remember { mutableStateOf(loginViewModel.isLoggedIn()) }
        var currentScreen by remember { mutableStateOf(AppScreen.Dashboard) }

        if (!isLoggedIn) {
            LoginScreen(
                viewModel = loginViewModel,
                onLoginSuccess = {
                    isLoggedIn = true
                    currentScreen = AppScreen.Dashboard
                }
            )
        } else {
            when (currentScreen) {
                AppScreen.Dashboard -> DashboardScreen(
                    viewModel = loginViewModel,
                    username = loginViewModel.uiState.value.username.ifBlank { "admin@example.com" },
                    onAddSchool = {
                        loginViewModel.clearCreateSchoolState()
                        currentScreen = AppScreen.CreateSchool
                    },
                    onUpdateSchool = { schoolId ->
                        loginViewModel.clearUpdateSchoolState()
                        loginViewModel.setSelectedSchoolId(schoolId)
                        currentScreen = AppScreen.UpdateSchool
                    },
                    onLogout = {
                        loginViewModel.reset()
                        isLoggedIn = false
                        currentScreen = AppScreen.Dashboard
                    }
                )

                AppScreen.CreateSchool -> CreateSchoolScreen(
                    viewModel = loginViewModel,
                    token = "Abcd1234!@#$",
                    userEmail = loginViewModel.uiState.value.email.ifBlank { "admin@example.com" },
                    onBackDashboard = { currentScreen = AppScreen.Dashboard },
                    onLogout = {
                        loginViewModel.reset()
                        isLoggedIn = false
                        currentScreen = AppScreen.Dashboard
                    },
                    onCreateSuccessfully = {
                        currentScreen = AppScreen.Dashboard
                    }
                )

                AppScreen.UpdateSchool -> UpdateSchoolScreen(
                    viewModel = loginViewModel,
                    userEmail = loginViewModel.uiState.value.email.ifBlank { "admin@example.com" },
                    onBackDashboard = { currentScreen = AppScreen.Dashboard },
                    onLogout = {
                        loginViewModel.reset()
                        isLoggedIn = false
                        currentScreen = AppScreen.Dashboard
                    },
                    onUpdateSuccessfully = {
                        currentScreen = AppScreen.Dashboard
                    }
                )
            }
        }
    }
}
