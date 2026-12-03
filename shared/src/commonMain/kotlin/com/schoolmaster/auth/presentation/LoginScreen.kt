package com.schoolmaster.auth.presentation

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.web.schoolmaster.shared.Res
import com.web.schoolmaster.shared.app_name
import com.web.schoolmaster.shared.demo_hint
import com.web.schoolmaster.shared.email_label
import com.web.schoolmaster.shared.email_placeholder
import com.web.schoolmaster.shared.forgot_password
import com.web.schoolmaster.shared.login_headline
import com.web.schoolmaster.shared.login_illustration
import com.web.schoolmaster.shared.login_subtitle
import com.web.schoolmaster.shared.password_label
import com.web.schoolmaster.shared.password_placeholder
import com.web.schoolmaster.shared.school_master_logo
import com.web.schoolmaster.shared.sign_in
import com.web.schoolmaster.shared.sign_in_subtitle
import com.web.schoolmaster.shared.welcome_back
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    onLoginSuccess: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(state.isLoginSuccessful) {
        if (state.isLoginSuccessful) {
            onLoginSuccess()
        }
    }

    // Form fade-in piece by piece states
    var titleVisible by remember { mutableStateOf(false) }
    var subtitleVisible by remember { mutableStateOf(false) }
    var emailVisible by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }
    var rememberVisible by remember { mutableStateOf(false) }
    var buttonVisible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        titleVisible = true
        delay(100L.milliseconds)
        subtitleVisible = true
        delay(100L.milliseconds)
        emailVisible = true
        delay(100L.milliseconds)
        passwordVisible = true
        delay(100L.milliseconds)
        rememberVisible = true
        delay(100L.milliseconds)
        buttonVisible = true
    }

    // Shake animation on error
    val shakeOffset = remember { Animatable(0f) }
    LaunchedEffect(state.generalError) {
        if (state.generalError != null) {
            repeat(3) {
                shakeOffset.animateTo(10f, animationSpec = tween(50))
                shakeOffset.animateTo(-10f, animationSpec = tween(50))
            }
            shakeOffset.animateTo(0f, animationSpec = tween(50))
        }
    }

    // Gentle floating and pulsing animations for illustration & plus button
    val infiniteTransition = rememberInfiniteTransition(label = "illustrationAnimation")
    val floatOffset by infiniteTransition.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float"
    )
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Left Column (Dark Navy Branding Panel)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(Color(0xFF101942))
                .padding(48.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top: Logo
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Image(
                        painter = painterResource(Res.drawable.school_master_logo),
                        contentDescription = "UserBase Logo",
                        modifier = Modifier.size(36.dp)
                    )
                    Text(
                        text = stringResource(Res.string.app_name),
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Center: Login Illustration Graphic with floating & pulsing plus button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .offset(y = floatOffset.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(Res.drawable.login_illustration),
                        contentDescription = "Login Illustration",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )

                    // Pulsing plus button badge on illustration
                    /*Surface(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(end = 40.dp, top = 20.dp)
                            .size(42.dp)
                            .scale(pulseScale),
                        shape = CircleShape,
                        color = Color(0xFF38BDF8),
                        shadowElevation = 8.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            PlusIcon(tint = Color.White)
                        }
                    }*/
                }

                // Bottom: Headline & Subtitle
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = stringResource(Res.string.login_headline),
                        color = Color.White,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 38.sp
                    )
                    Text(
                        text = stringResource(Res.string.login_subtitle),
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 15.sp,
                        lineHeight = 22.sp
                    )
                }
            }
        }

        // Right Column (White Login Form Panel with Shake on Error)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth()
                    .offset(x = shakeOffset.value.dp)
                    .padding(48.dp),
                horizontalAlignment = Alignment.Start
            ) {
                // Form piece-by-piece fade in
                AnimatedVisibility(
                    visible = titleVisible,
                    enter = fadeIn(tween(400)) + slideInVertically(initialOffsetY = { 20 })
                ) {
                    Text(
                        text = stringResource(Res.string.welcome_back),
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                AnimatedVisibility(
                    visible = subtitleVisible,
                    enter = fadeIn(tween(400)) + slideInVertically(initialOffsetY = { 20 })
                ) {
                    Text(
                        text = stringResource(Res.string.sign_in_subtitle),
                        fontSize = 14.sp,
                        color = Color(0xFF64748B)
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                if (state.generalError != null) {
                    Surface(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = state.generalError!!,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(12.dp),
                            fontSize = 13.sp
                        )
                    }
                }

                AnimatedVisibility(
                    visible = emailVisible,
                    enter = fadeIn(tween(400)) + slideInVertically(initialOffsetY = { 20 })
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = stringResource(Res.string.email_label),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF334155),
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                        val isEmailValid = state.email.isNotBlank() && state.email.contains("@") && state.email.contains(".")
                        OutlinedTextField(
                            value = state.email,
                            onValueChange = { viewModel.onEvent(LoginUiEvent.EmailChanged(it)) },
                            placeholder = { Text(stringResource(Res.string.email_placeholder), color = Color(0xFF94A3B8)) },
                            isError = state.emailError != null,
                            supportingText = { if (state.emailError != null) Text(state.emailError!!, color = MaterialTheme.colorScheme.error) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                            keyboardActions = KeyboardActions(onDone = { viewModel.onEvent(LoginUiEvent.SubmitLogin) }),
                            trailingIcon = {
                                if (isEmailValid) {
                                    CheckIcon(tint = Color(0xFF10B981))
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF101942),
                                unfocusedBorderColor = Color(0xFFCBD5E1)
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                AnimatedVisibility(
                    visible = passwordVisible,
                    enter = fadeIn(tween(400)) + slideInVertically(initialOffsetY = { 20 })
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(Res.string.password_label),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF334155)
                            )
                        }

                        OutlinedTextField(
                            value = state.password,
                            onValueChange = { viewModel.onEvent(LoginUiEvent.PasswordChanged(it)) },
                            placeholder = { Text(stringResource(Res.string.password_placeholder), color = Color(0xFF94A3B8)) },
                            visualTransformation = if (state.isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            isError = state.passwordError != null,
                            supportingText = { if (state.passwordError != null) Text(state.passwordError!!, color = MaterialTheme.colorScheme.error) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { viewModel.onEvent(LoginUiEvent.SubmitLogin) }),
                            trailingIcon = {
                                IconButton(onClick = { viewModel.onEvent(LoginUiEvent.TogglePasswordVisibility) }) {
                                    EyeIcon(visible = state.isPasswordVisible, tint = Color(0xFF64748B))
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF101942),
                                unfocusedBorderColor = Color(0xFFCBD5E1)
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                AnimatedVisibility(
                    visible = rememberVisible,
                    enter = fadeIn(tween(400)) + slideInVertically(initialOffsetY = { 20 })
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.clickable { viewModel.onEvent(LoginUiEvent.ToggleRememberMe(!state.rememberMe)) }
                        ) {
                            Checkbox(
                                checked = state.rememberMe,
                                onCheckedChange = { viewModel.onEvent(LoginUiEvent.ToggleRememberMe(it)) },
                                colors = CheckboxDefaults.colors(checkedColor = Color(0xFF101942))
                            )
                            Text(
                                text = "Remember me",
                                fontSize = 13.sp,
                                color = Color(0xFF334155),
                                fontWeight = FontWeight.Medium
                            )
                        }

                        TextButton(
                            onClick = { /* Handle Forgot Password */ },
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text(
                                text = stringResource(Res.string.forgot_password),
                                fontSize = 13.sp,
                                color = Color(0xFF101942),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                AnimatedVisibility(
                    visible = buttonVisible,
                    enter = fadeIn(tween(400)) + slideInVertically(initialOffsetY = { 20 })
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { viewModel.onEvent(LoginUiEvent.SubmitLogin) },
                            enabled = !state.isLoading,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF101942),
                                contentColor = Color.White
                            )
                        ) {
                            if (state.isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text(text = stringResource(Res.string.sign_in), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Text(
                            text = stringResource(Res.string.demo_hint),
                            fontSize = 12.sp,
                            color = Color(0xFF64748B),
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CheckIcon(modifier: Modifier = Modifier, tint: Color = Color.Green) {
    Box(modifier = modifier.size(24.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(16.dp)) {
            val path = Path().apply {
                moveTo(size.width * 0.15f, size.height * 0.55f)
                lineTo(size.width * 0.4f, size.height * 0.8f)
                lineTo(size.width * 0.85f, size.height * 0.2f)
            }
            drawPath(
                path = path,
                color = tint,
                style = Stroke(width = 2.5f.dp.toPx(), cap = StrokeCap.Round)
            )
        }
    }
}

@Composable
fun EyeIcon(modifier: Modifier = Modifier, visible: Boolean, tint: Color = Color.Gray) {
    Box(modifier = modifier.size(24.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(18.dp)) {
            val strokeWidth = 2f.dp.toPx()
            drawArc(
                color = tint,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokeWidth)
            )
            drawCircle(
                color = tint,
                radius = size.width * 0.22f,
                center = center
            )
            if (!visible) {
                drawLine(
                    color = tint,
                    start = Offset(size.width * 0.1f, size.height * 0.1f),
                    end = Offset(size.width * 0.9f, size.height * 0.9f),
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

@Composable
fun PlusIcon(modifier: Modifier = Modifier, tint: Color = Color.White) {
    Box(modifier = modifier.size(24.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(16.dp)) {
            val strokeWidth = 2.5f.dp.toPx()
            drawLine(
                color = tint,
                start = Offset(size.width * 0.15f, size.height * 0.5f),
                end = Offset(size.width * 0.85f, size.height * 0.5f),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
            drawLine(
                color = tint,
                start = Offset(size.width * 0.5f, size.height * 0.15f),
                end = Offset(size.width * 0.5f, size.height * 0.85f),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
        }
    }
}
