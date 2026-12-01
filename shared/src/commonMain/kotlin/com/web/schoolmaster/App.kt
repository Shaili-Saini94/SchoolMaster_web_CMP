package com.web.schoolmaster

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import com.web.schoolmaster.theme.SchoolMasterTheme
import org.jetbrains.compose.resources.painterResource
import com.schoolmaster.auth.presentation.LoginScreen
import com.schoolmaster.auth.presentation.LoginViewModel

import web_schoolmaster.shared.generated.resources.Res
import web_schoolmaster.shared.generated.resources.compose_multiplatform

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
            var showContent by remember { mutableStateOf(false) }
            Column(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .safeContentPadding()
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("SchoolMaster Dashboard", style = MaterialTheme.typography.titleLarge)
                    Button(onClick = { isLoggedIn = false }) {
                        Text("Sign Out")
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = { showContent = !showContent }) {
                    Text("Click me!")
                }
                AnimatedVisibility(showContent) {
                    val greeting = remember { Greeting().greet() }
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Image(painterResource(Res.drawable.compose_multiplatform), null)
                        Text("Compose: $greeting")
                    }
                }
            }
        }
    }
}