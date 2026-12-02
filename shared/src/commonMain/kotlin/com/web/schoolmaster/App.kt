package com.web.schoolmaster

import androidx.compose.runtime.*
import androidx.compose.ui.tooling.preview.Preview
import com.web.schoolmaster.theme.SchoolMasterTheme
import com.schoolmaster.auth.presentation.LoginScreen
import com.schoolmaster.auth.presentation.LoginViewModel
import com.schoolmaster.dashboard.presentation.DashboardScreen

@Composable
@Preview
fun App() {
    SchoolMasterTheme {
        var isLoggedIn by remember { mutableStateOf(false) }
        val loginViewModel = remember { LoginViewModel() }

        if (!isLoggedIn) {
            LoginScreen(
                viewModel = loginViewModel,
                onLoginSuccess = { isLoggedIn = true }
            )
        } else {
            DashboardScreen(
                userEmail = loginViewModel.uiState.value.email.ifBlank { "admin@example.com" },
                onLogout = { isLoggedIn = false }
            )
        }
    }
}
