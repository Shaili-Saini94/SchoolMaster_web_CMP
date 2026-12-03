package com.web.schoolmaster

import androidx.compose.runtime.*
import androidx.compose.ui.tooling.preview.Preview
import com.web.schoolmaster.theme.SchoolMasterTheme
import com.schoolmaster.auth.presentation.LoginScreen
import com.schoolmaster.auth.presentation.LoginViewModel
import com.schoolmaster.dashboard.presentation.CreateSchoolScreen
import com.schoolmaster.dashboard.presentation.DashboardScreen

// Simple screen routes for app-level navigation.
// Add more entries here as the app grows (e.g. Settings, Profile).
private enum class AppScreen {
    Dashboard,
    CreateSchool
}

@Composable
@Preview
fun App() {
    SchoolMasterTheme {
        var isLoggedIn by remember { mutableStateOf(false) }
        // Tracks which screen to show after login; defaults to Dashboard.
        var currentScreen by remember { mutableStateOf(AppScreen.Dashboard) }
        val loginViewModel = remember { LoginViewModel() }

        if (!isLoggedIn) {
            LoginScreen(
                viewModel = loginViewModel,
                onLoginSuccess = {
                    isLoggedIn = true
                    // Always land on Dashboard after a fresh login.
                    currentScreen = AppScreen.Dashboard
                }
            )
        } else {
            // Route to the active screen based on currentScreen state.
            when (currentScreen) {
                AppScreen.Dashboard -> DashboardScreen(
                    viewModel = loginViewModel,
                    userEmail = loginViewModel.uiState.value.email.ifBlank { "admin@example.com" },
                    // Navigate to Create School when "Add School" is clicked.
                    onAddSchool = { currentScreen = AppScreen.CreateSchool },
                    onLogout = {
                        loginViewModel.reset()
                        isLoggedIn = false
                        // Reset route so next login starts at Dashboard.
                        currentScreen = AppScreen.Dashboard
                    }
                )

                AppScreen.CreateSchool -> CreateSchoolScreen(
                    viewModel = loginViewModel,
                    token = "Abcd1234!@#$",
                    userEmail = loginViewModel.uiState.value.email.ifBlank { "admin@example.com" },
                    // Navigate back to Dashboard on "Back to dashboard" click.
                    onBackDashboard = { currentScreen = AppScreen.Dashboard },
                    onLogout = {
                        loginViewModel.reset()
                        isLoggedIn = false
                        currentScreen = AppScreen.Dashboard
                    }
                )
            }
        }
    }
}
