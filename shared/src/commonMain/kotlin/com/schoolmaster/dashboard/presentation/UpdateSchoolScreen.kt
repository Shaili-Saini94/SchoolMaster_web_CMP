package com.schoolmaster.dashboard.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.schoolmaster.auth.presentation.LoginViewModel
import com.schoolmaster.auth.presentation.UpdateSchoolUiEvent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateSchoolScreen(
    viewModel: LoginViewModel,
    userEmail: String = "admin@example.com",
    isFromFilterList: Boolean = false,
    onBackDashboard: () -> Unit,
    onBackSchoolList: () -> Unit,
    onLogout: () -> Unit,
    onUpdateSuccessfully: () -> Unit
) {

    val shakeOffset = remember { Animatable(0f) }
    var emailVisible by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }
    var buttonVisible by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()
    var stateExpanded by remember { mutableStateOf(false) }
    var districtExpanded by remember { mutableStateOf(false) }
    var blockExpanded by remember { mutableStateOf(false) }
    var schoolCategoryExpanded by remember { mutableStateOf(false) }
    var schoolTypeExpanded by remember { mutableStateOf(false) }
    var locationExpanded by remember { mutableStateOf(false) }
    var stateManagementExpanded by remember { mutableStateOf(false) }
    var nationalManagementExpanded by remember { mutableStateOf(false) }
    var schoolStatusExpanded by remember { mutableStateOf(false) }
    var regionExpanded by remember { mutableStateOf(false) }

    val updateSchoolState by viewModel.uiUpdateSchoolState.collectAsState()
    LaunchedEffect(updateSchoolState.isCreateSuccessful) {
        if (updateSchoolState.isCreateSuccessful) {
            onUpdateSuccessfully()
        }
    }

    LaunchedEffect(Unit) {
        emailVisible = true
        passwordVisible = true
        buttonVisible = true
        viewModel.onUpdateSchoolEvent(UpdateSchoolUiEvent.GETSchoolDetails)
    }

    LaunchedEffect(updateSchoolState.generalError) {
        if (updateSchoolState.generalError != null) {
            repeat(3) {
                shakeOffset.animateTo(10f, animationSpec = tween(50))
                shakeOffset.animateTo(-10f, animationSpec = tween(50))
            }
            shakeOffset.animateTo(0f, animationSpec = tween(50))
        }
    }

    Scaffold(
        topBar = {
            Box(
                modifier = Modifier.fillMaxWidth().background(Color(0xFF101942))
                    .padding(horizontal = 32.dp, vertical = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Logo and Title
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color(0xFFFBBF24),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                SchoolIcon(tint = Color(0xFF101942))
                            }
                        }
                        Text(
                            text = "School Master",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Right User & Log out
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color(0xFF1E293B),
                            border = BorderStroke(1.dp, Color(0xFF334155))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color(0xFFF59E0B),
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = userEmail.take(1).uppercase(),
                                            color = Color.White,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Text(
                                    text = userEmail,
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = onLogout,
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = Color.White
                            ),
                            border = BorderStroke(1.dp, Color(0xFF334155))
                        ) {
                            LogoutIcon(tint = Color.White)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "Log out", fontSize = 13.sp)
                        }
                    }
                }
            }
        }, containerColor = Color(0xFFF8FAFC)
    ) { paddingValues ->
        Column(
            modifier = Modifier.fillMaxSize().padding(paddingValues)
                .padding(horizontal = 32.dp, vertical = 24.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(scrollState),
                horizontalAlignment = Alignment.Start
            ) {
                // 1. Title & Back button row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Text(
                            text = "Update/Edit School Details",
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "You can update your school by filling the detail below.",
                            fontSize = 14.sp,
                            color = Color(0xFF64748B)
                        )
                    }

                    Button(
                        onClick = {
                            if (isFromFilterList) {
                                onBackSchoolList()
                            } else {
                                onBackDashboard()
                            }
                        },
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF101942), contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(
                            horizontal = 16.dp, vertical = 12.dp
                        )
                    ) {
                        CreateBackIcon(tint = Color.White)

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(
                            text = if (isFromFilterList) "Back to school list" else "Back to dashboard",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // 2. Spacing between header and new UI
                Spacer(modifier = Modifier.height(32.dp))

                // 3. New UI below the Row
                Column(
                    modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.Start
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        AnimatedVisibility(
                            modifier = Modifier.weight(1f),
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
                                        text = buildAnnotatedString {
                                            append("School Name")
                                            pushStyle(SpanStyle(color = Color.Red))
                                            append("*")
                                            pop()
                                        },
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color(0xFF334155)
                                    )
                                }

                                OutlinedTextField(
                                    value = updateSchoolState.schoolName,
                                    onValueChange = { nameOfSchool ->
                                        viewModel.onUpdateSchoolEvent(
                                            UpdateSchoolUiEvent.SchoolNameChanged(
                                                nameOfSchool
                                            )
                                        )
                                    },
                                    placeholder = {
                                        Text(
                                            "Enter School Name", color = Color(0xFF94A3B8)
                                        )
                                    },
                                    isError = updateSchoolState.schoolNameError != null,
                                    supportingText = {
                                        if (updateSchoolState.schoolNameError != null) Text(
                                            updateSchoolState.schoolNameError!!,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Text, imeAction = ImeAction.Next
                                    ),
                                    keyboardActions = KeyboardActions(onDone = { }),
                                    trailingIcon = {},
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Color(0xFF101942),
                                        unfocusedBorderColor = Color(0xFFCBD5E1)
                                    )
                                )
                            }
                        }

                        AnimatedVisibility(
                            modifier = Modifier.weight(1f),
                            visible = emailVisible,
                            enter = fadeIn(tween(400)) + slideInVertically(initialOffsetY = { 20 })
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = buildAnnotatedString {
                                        append("School UDISE Code")
                                        pushStyle(SpanStyle(color = Color.Red))
                                        append("*")
                                        pop()
                                    },
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF334155),
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )

                                OutlinedTextField(
                                    value = updateSchoolState.usdiseCode,
                                    onValueChange = { udiseDoce ->
                                        viewModel.onUpdateSchoolEvent(
                                            UpdateSchoolUiEvent.UdiseCodeChanged(
                                                udiseDoce
                                            )
                                        )
                                    },
                                    placeholder = {
                                        Text(
                                            "Enter UDISE Code", color = Color(0xFF94A3B8)
                                        )
                                    },
                                    isError = updateSchoolState.usdiseCodeError != null,
                                    supportingText = {
                                        if (updateSchoolState.usdiseCodeError != null) Text(
                                            updateSchoolState.usdiseCodeError!!,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Text, imeAction = ImeAction.Next
                                    ),
                                    keyboardActions = KeyboardActions(onDone = {}),
                                    trailingIcon = {},
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Color(0xFF101942),
                                        unfocusedBorderColor = Color(0xFFCBD5E1)
                                    )
                                )
                            }
                        }

                        AnimatedVisibility(
                            modifier = Modifier.weight(1f),
                            visible = emailVisible,
                            enter = fadeIn(tween(400)) + slideInVertically(initialOffsetY = { 20 })
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = buildAnnotatedString {
                                        append("School Category")
                                        pushStyle(SpanStyle(color = Color.Red))
                                        append("*")
                                        pop()
                                    },
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF334155),
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )

                                ExposedDropdownMenuBox(
                                    expanded = schoolCategoryExpanded, onExpandedChange = {
                                        schoolCategoryExpanded = !schoolCategoryExpanded
                                        if (schoolCategoryExpanded) {
                                            viewModel.onUpdateSchoolEvent(UpdateSchoolUiEvent.LoadSchoolCategories)
                                        }
                                    }, modifier = Modifier.fillMaxWidth()
                                ) {
                                    OutlinedTextField(
                                        value = updateSchoolState.schoolCategoryName,
                                        onValueChange = { },
                                        readOnly = true,
                                        placeholder = {
                                            Text(
                                                text = "Select School Category",
                                                color = Color(0xFF94A3B8)
                                            )
                                        },
                                        isError = updateSchoolState.schoolCategoryNameError != null ||
                                                updateSchoolState.schoolCategoriesError != null,
                                        supportingText = {
                                            val errorText =
                                                updateSchoolState.schoolCategoryNameError
                                                    ?: updateSchoolState.schoolCategoriesError
                                            if (errorText != null) {
                                                Text(
                                                    text = errorText,
                                                    color = MaterialTheme.colorScheme.error
                                                )
                                            } else if (updateSchoolState.isSchoolCategoriesLoading) {
                                                Text(
                                                    text = "Loading school categories...",
                                                    color = Color(0xFF64748B)
                                                )
                                            }
                                        },
                                        singleLine = true,
                                        trailingIcon = {
                                            if (updateSchoolState.isSchoolCategoriesLoading) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(20.dp),
                                                    strokeWidth = 2.dp,
                                                    color = Color(0xFF101942)
                                                )
                                            } else {
                                                ExposedDropdownMenuDefaults.TrailingIcon(
                                                    expanded = schoolCategoryExpanded
                                                )
                                            }
                                        },
                                        modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                            .fillMaxWidth(),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = Color(0xFF101942),
                                            unfocusedBorderColor = Color(0xFFCBD5E1)
                                        )
                                    )

                                    ExposedDropdownMenu(
                                        expanded = schoolCategoryExpanded,
                                        onDismissRequest = { schoolCategoryExpanded = false }) {
                                        updateSchoolState.schoolCategoryOptions.forEach { schoolCategory ->
                                            DropdownMenuItem(text = {
                                                Text(text = schoolCategory.name)
                                            }, onClick = {
                                                viewModel.onUpdateSchoolEvent(
                                                    UpdateSchoolUiEvent.SchoolCategorySelected(
                                                        id = schoolCategory.id.orEmpty(),
                                                        name = schoolCategory.name
                                                    )
                                                )
                                                schoolCategoryExpanded = false
                                            })
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        AnimatedVisibility(
                            modifier = Modifier.weight(1f),
                            visible = emailVisible,
                            enter = fadeIn(tween(400)) + slideInVertically(initialOffsetY = { 20 })
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = buildAnnotatedString {
                                        append("School Type")
                                        pushStyle(SpanStyle(color = Color.Red))
                                        append("*")
                                        pop()
                                    },
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF334155),
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )

                                ExposedDropdownMenuBox(
                                    expanded = schoolTypeExpanded,
                                    onExpandedChange = {
                                        schoolTypeExpanded = !schoolTypeExpanded
                                        if (schoolTypeExpanded) {
                                            viewModel.onUpdateSchoolEvent(UpdateSchoolUiEvent.LoadSchoolTypes)
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    OutlinedTextField(
                                        value = updateSchoolState.schoolTypeName,
                                        onValueChange = {},
                                        readOnly = true,
                                        placeholder = {
                                            Text(
                                                text = "Select School Type",
                                                color = Color(0xFF94A3B8)
                                            )
                                        },
                                        isError = updateSchoolState.schoolTypeNameError != null ||
                                                updateSchoolState.schoolTypesError != null,
                                        supportingText = {
                                            val errorText = updateSchoolState.schoolTypeNameError
                                                ?: updateSchoolState.schoolTypesError
                                            if (errorText != null) {
                                                Text(
                                                    text = errorText,
                                                    color = MaterialTheme.colorScheme.error
                                                )
                                            } else if (updateSchoolState.isSchoolTypesLoading) {
                                                Text(
                                                    text = "Loading school types...",
                                                    color = Color(0xFF64748B)
                                                )
                                            }
                                        },
                                        singleLine = true,
                                        trailingIcon = {
                                            if (updateSchoolState.isSchoolTypesLoading) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(20.dp),
                                                    strokeWidth = 2.dp,
                                                    color = Color(0xFF101942)
                                                )
                                            } else {
                                                ExposedDropdownMenuDefaults.TrailingIcon(
                                                    expanded = schoolTypeExpanded
                                                )
                                            }
                                        },
                                        modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                            .fillMaxWidth(),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = Color(0xFF101942),
                                            unfocusedBorderColor = Color(0xFFCBD5E1)
                                        )
                                    )

                                    ExposedDropdownMenu(
                                        expanded = schoolTypeExpanded,
                                        onDismissRequest = { schoolTypeExpanded = false }) {
                                        updateSchoolState.schoolTypeOptions.forEach { schoolType ->
                                            DropdownMenuItem(text = {
                                                Text(text = schoolType.name)
                                            }, onClick = {
                                                viewModel.onUpdateSchoolEvent(
                                                    UpdateSchoolUiEvent.SchoolTypeSelected(
                                                        id = schoolType.id.orEmpty(),
                                                        name = schoolType.name
                                                    )
                                                )
                                                schoolTypeExpanded = false
                                            })
                                        }
                                    }
                                }
                            }
                        }

                        AnimatedVisibility(
                            modifier = Modifier.weight(1f),
                            visible = emailVisible,
                            enter = fadeIn(tween(400)) + slideInVertically(initialOffsetY = { 20 })
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = buildAnnotatedString {
                                        append("State Name")
                                        pushStyle(SpanStyle(color = Color.Red))
                                        append("*")
                                        pop()
                                    },
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF334155),
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )

                                ExposedDropdownMenuBox(
                                    expanded = stateExpanded,
                                    onExpandedChange = {
                                        stateExpanded = !stateExpanded
                                        if (stateExpanded) {
                                            viewModel.onUpdateSchoolEvent(UpdateSchoolUiEvent.LoadStates)
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    OutlinedTextField(
                                        value = updateSchoolState.stateName,
                                        onValueChange = {},
                                        readOnly = true,
                                        placeholder = {
                                            Text(
                                                text = "Select State", color = Color(0xFF94A3B8)
                                            )
                                        },
                                        isError = updateSchoolState.stateNameError != null ||
                                                updateSchoolState.statesError != null,
                                        supportingText = {
                                            val errorText = updateSchoolState.stateNameError
                                                ?: updateSchoolState.statesError
                                            if (errorText != null) {
                                                Text(
                                                    text = errorText,
                                                    color = MaterialTheme.colorScheme.error
                                                )
                                            } else if (updateSchoolState.isStatesLoading) {
                                                Text(
                                                    text = "Loading states...",
                                                    color = Color(0xFF64748B)
                                                )
                                            }
                                        },
                                        singleLine = true,
                                        trailingIcon = {
                                            if (updateSchoolState.isStatesLoading) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(20.dp),
                                                    strokeWidth = 2.dp,
                                                    color = Color(0xFF101942)
                                                )
                                            } else {
                                                ExposedDropdownMenuDefaults.TrailingIcon(
                                                    expanded = stateExpanded
                                                )
                                            }
                                        },
                                        modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                            .fillMaxWidth(),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = Color(0xFF101942),
                                            unfocusedBorderColor = Color(0xFFCBD5E1)
                                        )
                                    )

                                    ExposedDropdownMenu(
                                        expanded = stateExpanded,
                                        onDismissRequest = { stateExpanded = false }) {
                                        updateSchoolState.stateOptions.forEach { state ->
                                            DropdownMenuItem(text = {
                                                Text(text = state.name)
                                            }, onClick = {
                                                viewModel.onUpdateSchoolEvent(
                                                    UpdateSchoolUiEvent.StateSelected(
                                                        id = state.id.orEmpty(),
                                                        name = state.name
                                                    )
                                                )
                                                stateExpanded = false
                                            })
                                        }
                                    }
                                }
                            }
                        }

                        AnimatedVisibility(
                            modifier = Modifier.weight(1f),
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
                                        text = buildAnnotatedString {
                                            append("District Name")
                                            pushStyle(SpanStyle(color = Color.Red))
                                            append("*")
                                            pop()
                                        },
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color(0xFF334155)
                                    )
                                }

                                ExposedDropdownMenuBox(
                                    expanded = districtExpanded,
                                    onExpandedChange = {
                                        districtExpanded = !districtExpanded
                                        if (districtExpanded) {
                                            viewModel.onUpdateSchoolEvent(UpdateSchoolUiEvent.LoadDistricts)
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    OutlinedTextField(
                                        value = updateSchoolState.districtName,
                                        onValueChange = { },
                                        readOnly = true,
                                        placeholder = {
                                            Text(
                                                text = "Select District", color = Color(0xFF94A3B8)
                                            )
                                        },
                                        isError = updateSchoolState.districtNameError != null ||
                                                updateSchoolState.districtsError != null,
                                        supportingText = {
                                            val errorText = updateSchoolState.districtNameError
                                                ?: updateSchoolState.districtsError
                                            if (errorText != null) {
                                                Text(
                                                    text = errorText,
                                                    color = MaterialTheme.colorScheme.error
                                                )
                                            } else if (updateSchoolState.isDistrictsLoading) {
                                                Text(
                                                    text = "Loading districts...",
                                                    color = Color(0xFF64748B)
                                                )
                                            }
                                        },
                                        singleLine = true,
                                        trailingIcon = {
                                            if (updateSchoolState.isDistrictsLoading) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(20.dp),
                                                    strokeWidth = 2.dp,
                                                    color = Color(0xFF101942)
                                                )
                                            } else {
                                                ExposedDropdownMenuDefaults.TrailingIcon(
                                                    expanded = districtExpanded
                                                )
                                            }
                                        },
                                        modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                            .fillMaxWidth(),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = Color(0xFF101942),
                                            unfocusedBorderColor = Color(0xFFCBD5E1)
                                        )
                                    )

                                    ExposedDropdownMenu(
                                        expanded = districtExpanded,
                                        onDismissRequest = { districtExpanded = false }) {
                                        updateSchoolState.districtOptions.forEach { district ->
                                            DropdownMenuItem(text = {
                                                Text(text = district.name)
                                            }, onClick = {
                                                viewModel.onUpdateSchoolEvent(
                                                    UpdateSchoolUiEvent.DistrictSelected(
                                                        id = district.id.orEmpty(),
                                                        name = district.name
                                                    )
                                                )
                                                districtExpanded = false
                                            })
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        AnimatedVisibility(
                            modifier = Modifier.weight(1f),
                            visible = emailVisible,
                            enter = fadeIn(tween(400)) + slideInVertically(initialOffsetY = { 20 })
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = buildAnnotatedString {
                                        append("Block Name")
                                        pushStyle(SpanStyle(color = Color.Red))
                                        append("*")
                                        pop()
                                    },
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF334155),
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )

                                ExposedDropdownMenuBox(
                                    expanded = blockExpanded,
                                    onExpandedChange = {
                                        blockExpanded = !blockExpanded
                                        if (blockExpanded) {
                                            viewModel.onUpdateSchoolEvent(UpdateSchoolUiEvent.LoadBlocks)
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    OutlinedTextField(
                                        value = updateSchoolState.blockName,
                                        onValueChange = { },
                                        readOnly = true,
                                        placeholder = {
                                            Text(
                                                text = "Select Block", color = Color(0xFF94A3B8)
                                            )
                                        },
                                        isError = updateSchoolState.blockNameError != null ||
                                                updateSchoolState.blocksError != null,
                                        supportingText = {
                                            val errorText = updateSchoolState.blockNameError
                                                ?: updateSchoolState.blocksError
                                            if (errorText != null) {
                                                Text(
                                                    text = errorText,
                                                    color = MaterialTheme.colorScheme.error
                                                )
                                            } else if (updateSchoolState.isBlocksLoading) {
                                                Text(
                                                    text = "Loading blocks...",
                                                    color = Color(0xFF64748B)
                                                )
                                            }
                                        },
                                        singleLine = true,
                                        trailingIcon = {
                                            if (updateSchoolState.isBlocksLoading) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(20.dp),
                                                    strokeWidth = 2.dp,
                                                    color = Color(0xFF101942)
                                                )
                                            } else {
                                                ExposedDropdownMenuDefaults.TrailingIcon(
                                                    expanded = blockExpanded
                                                )
                                            }
                                        },
                                        modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                            .fillMaxWidth(),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = Color(0xFF101942),
                                            unfocusedBorderColor = Color(0xFFCBD5E1)
                                        )
                                    )

                                    ExposedDropdownMenu(
                                        expanded = blockExpanded,
                                        onDismissRequest = { blockExpanded = false }) {
                                        updateSchoolState.blockOptions.forEach { block ->
                                            DropdownMenuItem(text = {
                                                Text(text = block.name)
                                            }, onClick = {
                                                viewModel.onUpdateSchoolEvent(
                                                    UpdateSchoolUiEvent.BlockSelected(
                                                        id = block.id.orEmpty(),
                                                        name = block.name
                                                    )
                                                )
                                                blockExpanded = false
                                            })
                                        }
                                    }
                                }
                            }
                        }

                        AnimatedVisibility(
                            modifier = Modifier.weight(1f),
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
                                        text = "Village Name",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color(0xFF334155)
                                    )
                                }

                                OutlinedTextField(
                                    value = updateSchoolState.villageName,
                                    onValueChange = { village ->
                                        viewModel.onUpdateSchoolEvent(
                                            UpdateSchoolUiEvent.VillageChanged(
                                                village
                                            )
                                        )
                                    },
                                    placeholder = {
                                        Text(
                                            "Enter Village Name", color = Color(0xFF94A3B8)
                                        )
                                    },
                                    isError = updateSchoolState.villageNameError != null,
                                    supportingText = {
                                        if (updateSchoolState.villageNameError != null) Text(
                                            updateSchoolState.villageNameError!!,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Text, imeAction = ImeAction.Next
                                    ),
                                    keyboardActions = KeyboardActions(onDone = { }),
                                    trailingIcon = {},
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Color(0xFF101942),
                                        unfocusedBorderColor = Color(0xFFCBD5E1)
                                    )
                                )
                            }
                        }

                        AnimatedVisibility(
                            modifier = Modifier.weight(1f),
                            visible = emailVisible,
                            enter = fadeIn(tween(400)) + slideInVertically(initialOffsetY = { 20 })
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "Cluster Name",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF334155),
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )

                                OutlinedTextField(
                                    value = updateSchoolState.clusterName,
                                    onValueChange = { cluster ->
                                        viewModel.onUpdateSchoolEvent(
                                            UpdateSchoolUiEvent.ClusterChanged(
                                                cluster
                                            )
                                        )
                                    },
                                    placeholder = {
                                        Text(
                                            "Enter Cluster Name", color = Color(0xFF94A3B8)
                                        )
                                    },
                                    isError = updateSchoolState.clusterNameError != null,
                                    supportingText = {
                                        if (updateSchoolState.clusterNameError != null) Text(
                                            updateSchoolState.clusterNameError!!,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Text, imeAction = ImeAction.Next
                                    ),
                                    keyboardActions = KeyboardActions(onDone = {}),
                                    trailingIcon = {},
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Color(0xFF101942),
                                        unfocusedBorderColor = Color(0xFFCBD5E1)
                                    )
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        AnimatedVisibility(
                            modifier = Modifier.weight(1f),
                            visible = emailVisible,
                            enter = fadeIn(tween(400)) + slideInVertically(initialOffsetY = { 20 })
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "Location Name",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF334155),
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )

                                ExposedDropdownMenuBox(
                                    expanded = locationExpanded,
                                    onExpandedChange = {
                                        locationExpanded = !locationExpanded
                                        if (locationExpanded) {
                                            viewModel.onUpdateSchoolEvent(UpdateSchoolUiEvent.LoadLocations)
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    OutlinedTextField(
                                        value = updateSchoolState.locationName,
                                        onValueChange = { },
                                        readOnly = true,
                                        placeholder = {
                                            Text(
                                                text = "Select Location", color = Color(0xFF94A3B8)
                                            )
                                        },
                                        isError = updateSchoolState.locationNameError != null ||
                                                updateSchoolState.locationsError != null,
                                        supportingText = {
                                            val errorText = updateSchoolState.locationNameError
                                                ?: updateSchoolState.locationsError
                                            if (errorText != null) {
                                                Text(
                                                    text = errorText,
                                                    color = MaterialTheme.colorScheme.error
                                                )
                                            } else if (updateSchoolState.isLocationsLoading) {
                                                Text(
                                                    text = "Loading locations...",
                                                    color = Color(0xFF64748B)
                                                )
                                            }
                                        },
                                        singleLine = true,
                                        trailingIcon = {
                                            if (updateSchoolState.isLocationsLoading) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(20.dp),
                                                    strokeWidth = 2.dp,
                                                    color = Color(0xFF101942)
                                                )
                                            } else {
                                                ExposedDropdownMenuDefaults.TrailingIcon(
                                                    expanded = locationExpanded
                                                )
                                            }
                                        },
                                        modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                            .fillMaxWidth(),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = Color(0xFF101942),
                                            unfocusedBorderColor = Color(0xFFCBD5E1)
                                        )
                                    )

                                    ExposedDropdownMenu(
                                        expanded = locationExpanded,
                                        onDismissRequest = { locationExpanded = false }) {
                                        updateSchoolState.locationOptions.forEach { location ->
                                            DropdownMenuItem(text = {
                                                Text(text = location.name)
                                            }, onClick = {
                                                viewModel.onUpdateSchoolEvent(
                                                    UpdateSchoolUiEvent.LocationSelected(
                                                        id = location.id.orEmpty(),
                                                        name = location.name
                                                    )
                                                )
                                                locationExpanded = false
                                            })
                                        }
                                    }
                                }
                            }
                        }

                        AnimatedVisibility(
                            modifier = Modifier.weight(1f),
                            visible = emailVisible,
                            enter = fadeIn(tween(400)) + slideInVertically(initialOffsetY = { 20 })
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "State Management Name",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF334155),
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )

                                ExposedDropdownMenuBox(
                                    expanded = stateManagementExpanded, onExpandedChange = {
                                        stateManagementExpanded = !stateManagementExpanded
                                        if (stateManagementExpanded) {
                                            viewModel.onUpdateSchoolEvent(UpdateSchoolUiEvent.LoadStateManagement)
                                        }
                                    }, modifier = Modifier.fillMaxWidth()
                                ) {
                                    OutlinedTextField(
                                        value = updateSchoolState.stateManagementName,
                                        onValueChange = { },
                                        readOnly = true,
                                        placeholder = {
                                            Text(
                                                text = "Select State Management",
                                                color = Color(0xFF94A3B8)
                                            )
                                        },
                                        isError = updateSchoolState.stateManagementError != null ||
                                                updateSchoolState.stateManagementApiError != null,
                                        supportingText = {
                                            val errorText = updateSchoolState.stateManagementError
                                                ?: updateSchoolState.stateManagementApiError
                                            if (errorText != null) {
                                                Text(
                                                    text = errorText,
                                                    color = MaterialTheme.colorScheme.error
                                                )
                                            } else if (updateSchoolState.isStateManagementLoading) {
                                                Text(
                                                    text = "Loading state management...",
                                                    color = Color(0xFF64748B)
                                                )
                                            }
                                        },
                                        singleLine = true,
                                        trailingIcon = {
                                            if (updateSchoolState.isStateManagementLoading) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(20.dp),
                                                    strokeWidth = 2.dp,
                                                    color = Color(0xFF101942)
                                                )
                                            } else {
                                                ExposedDropdownMenuDefaults.TrailingIcon(
                                                    expanded = stateManagementExpanded
                                                )
                                            }
                                        },
                                        modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                            .fillMaxWidth(),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = Color(0xFF101942),
                                            unfocusedBorderColor = Color(0xFFCBD5E1)
                                        )
                                    )

                                    ExposedDropdownMenu(
                                        expanded = stateManagementExpanded,
                                        onDismissRequest = { stateManagementExpanded = false }) {
                                        updateSchoolState.stateManagementOptions.forEach { stateManagement ->
                                            DropdownMenuItem(text = {
                                                Text(text = stateManagement.name)
                                            }, onClick = {
                                                viewModel.onUpdateSchoolEvent(
                                                    UpdateSchoolUiEvent.StateManagementSelected(
                                                        id = stateManagement.id.orEmpty(),
                                                        name = stateManagement.name
                                                    )
                                                )
                                                stateManagementExpanded = false
                                            })
                                        }
                                    }
                                }
                            }
                        }

                        AnimatedVisibility(
                            modifier = Modifier.weight(1f),
                            visible = emailVisible,
                            enter = fadeIn(tween(400)) + slideInVertically(initialOffsetY = { 20 })
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "National Management Name",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF334155),
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )

                                ExposedDropdownMenuBox(
                                    expanded = nationalManagementExpanded, onExpandedChange = {
                                        nationalManagementExpanded = !nationalManagementExpanded
                                        if (nationalManagementExpanded) {
                                            viewModel.onUpdateSchoolEvent(UpdateSchoolUiEvent.LoadNationalManagement)
                                        }
                                    }, modifier = Modifier.fillMaxWidth()
                                ) {
                                    OutlinedTextField(
                                        value = updateSchoolState.nationalManagementName,
                                        onValueChange = { },
                                        readOnly = true,
                                        placeholder = {
                                            Text(
                                                text = "Select National Management",
                                                color = Color(0xFF94A3B8)
                                            )
                                        },
                                        isError = updateSchoolState.nationalManagementError != null ||
                                                updateSchoolState.nationalManagementApiError != null,
                                        supportingText = {
                                            val errorText =
                                                updateSchoolState.nationalManagementError
                                                    ?: updateSchoolState.nationalManagementApiError
                                            if (errorText != null) {
                                                Text(
                                                    text = errorText,
                                                    color = MaterialTheme.colorScheme.error
                                                )
                                            } else if (updateSchoolState.isNationalManagementLoading) {
                                                Text(
                                                    text = "Loading national management...",
                                                    color = Color(0xFF64748B)
                                                )
                                            }
                                        },
                                        singleLine = true,
                                        trailingIcon = {
                                            if (updateSchoolState.isNationalManagementLoading) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(20.dp),
                                                    strokeWidth = 2.dp,
                                                    color = Color(0xFF101942)
                                                )
                                            } else {
                                                ExposedDropdownMenuDefaults.TrailingIcon(
                                                    expanded = nationalManagementExpanded
                                                )
                                            }
                                        },
                                        modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                            .fillMaxWidth(),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = Color(0xFF101942),
                                            unfocusedBorderColor = Color(0xFFCBD5E1)
                                        )
                                    )

                                    ExposedDropdownMenu(
                                        expanded = nationalManagementExpanded,
                                        onDismissRequest = { nationalManagementExpanded = false }) {
                                        updateSchoolState.nationalManagementOptions.forEach { nationalManagement ->
                                            DropdownMenuItem(text = {
                                                Text(text = nationalManagement.name)
                                            }, onClick = {
                                                viewModel.onUpdateSchoolEvent(
                                                    UpdateSchoolUiEvent.NationalManagementSelected(
                                                        id = nationalManagement.id.orEmpty(),
                                                        name = nationalManagement.name
                                                    )
                                                )
                                                nationalManagementExpanded = false
                                            })
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        AnimatedVisibility(
                            modifier = Modifier.weight(1f),
                            visible = emailVisible,
                            enter = fadeIn(tween(400)) + slideInVertically(initialOffsetY = { 20 })
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "School Status",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF334155),
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )

                                ExposedDropdownMenuBox(
                                    expanded = schoolStatusExpanded, onExpandedChange = {
                                        schoolStatusExpanded = !schoolStatusExpanded
                                        if (schoolStatusExpanded) {
                                            viewModel.onUpdateSchoolEvent(UpdateSchoolUiEvent.LoadSchoolStatus)
                                        }
                                    }, modifier = Modifier.fillMaxWidth()
                                ) {
                                    OutlinedTextField(
                                        value = updateSchoolState.schoolStatusName,
                                        onValueChange = { },
                                        readOnly = true,
                                        placeholder = {
                                            Text(
                                                text = "Select School Status",
                                                color = Color(0xFF94A3B8)
                                            )
                                        },
                                        isError = updateSchoolState.schoolStatusNameError != null ||
                                                updateSchoolState.schoolStatusApiError != null,
                                        supportingText = {
                                            val errorText = updateSchoolState.schoolStatusNameError
                                                ?: updateSchoolState.schoolStatusApiError
                                            if (errorText != null) {
                                                Text(
                                                    text = errorText,
                                                    color = MaterialTheme.colorScheme.error
                                                )
                                            } else if (updateSchoolState.isSchoolStatusLoading) {
                                                Text(
                                                    text = "Loading school status...",
                                                    color = Color(0xFF64748B)
                                                )
                                            }
                                        },
                                        singleLine = true,
                                        trailingIcon = {
                                            if (updateSchoolState.isSchoolStatusLoading) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(20.dp),
                                                    strokeWidth = 2.dp,
                                                    color = Color(0xFF101942)
                                                )
                                            } else {
                                                ExposedDropdownMenuDefaults.TrailingIcon(
                                                    expanded = schoolStatusExpanded
                                                )
                                            }
                                        },
                                        modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                            .fillMaxWidth(),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = Color(0xFF101942),
                                            unfocusedBorderColor = Color(0xFFCBD5E1)
                                        )
                                    )

                                    ExposedDropdownMenu(
                                        expanded = schoolStatusExpanded,
                                        onDismissRequest = { schoolStatusExpanded = false }) {
                                        updateSchoolState.schoolStatusOptions.forEach { schoolStatus ->
                                            DropdownMenuItem(text = {
                                                Text(text = schoolStatus.name)
                                            }, onClick = {
                                                viewModel.onUpdateSchoolEvent(
                                                    UpdateSchoolUiEvent.SchoolStatusSelected(
                                                        id = schoolStatus.id.orEmpty(),
                                                        name = schoolStatus.name
                                                    )
                                                )
                                                schoolStatusExpanded = false
                                            })
                                        }
                                    }
                                }
                            }
                        }

                        AnimatedVisibility(
                            modifier = Modifier.weight(1f),
                            visible = emailVisible,
                            enter = fadeIn(tween(400)) + slideInVertically(initialOffsetY = { 20 })
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "School Region",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF334155),
                                    modifier = Modifier.padding(bottom = 6.dp)
                                )

                                ExposedDropdownMenuBox(
                                    expanded = regionExpanded, onExpandedChange = {
                                        regionExpanded = !regionExpanded
                                        if (regionExpanded) {
                                            viewModel.onUpdateSchoolEvent(UpdateSchoolUiEvent.LoadRegions)
                                        }
                                    }, modifier = Modifier.fillMaxWidth()
                                ) {
                                    OutlinedTextField(
                                        value = updateSchoolState.regionName,
                                        onValueChange = { },
                                        readOnly = true,
                                        placeholder = {
                                            Text(
                                                text = "Select School Region",
                                                color = Color(0xFF94A3B8)
                                            )
                                        },
                                        isError = updateSchoolState.regionNameError != null ||
                                                updateSchoolState.regionsError != null,
                                        supportingText = {
                                            val errorText = updateSchoolState.regionNameError
                                                ?: updateSchoolState.regionsError
                                            if (errorText != null) {
                                                Text(
                                                    text = errorText,
                                                    color = MaterialTheme.colorScheme.error
                                                )
                                            } else if (updateSchoolState.isRegionsLoading) {
                                                Text(
                                                    text = "Loading regions...",
                                                    color = Color(0xFF64748B)
                                                )
                                            }
                                        },
                                        singleLine = true,
                                        trailingIcon = {
                                            if (updateSchoolState.isRegionsLoading) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(20.dp),
                                                    strokeWidth = 2.dp,
                                                    color = Color(0xFF101942)
                                                )
                                            } else {
                                                ExposedDropdownMenuDefaults.TrailingIcon(
                                                    expanded = regionExpanded
                                                )
                                            }
                                        },
                                        modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                            .fillMaxWidth(),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = Color(0xFF101942),
                                            unfocusedBorderColor = Color(0xFFCBD5E1)
                                        )
                                    )

                                    ExposedDropdownMenu(
                                        expanded = regionExpanded,
                                        onDismissRequest = { regionExpanded = false }) {
                                        updateSchoolState.regionOptions.forEach { regionalZone ->
                                            DropdownMenuItem(text = {
                                                Text(text = regionalZone.name)
                                            }, onClick = {
                                                viewModel.onUpdateSchoolEvent(
                                                    UpdateSchoolUiEvent.RegionSelected(
                                                        id = regionalZone.id.orEmpty(),
                                                        name = regionalZone.name
                                                    )
                                                )
                                                regionExpanded = false
                                            })
                                        }
                                    }
                                }
                            }
                        }

                        Column(modifier = Modifier.weight(1f).align(Alignment.CenterVertically)) {
                            Text(
                                text = "Is PM SHRI School?",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF0F172A)
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(24.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = updateSchoolState.isPmShriName.toBoolean(), onClick = {
                                            viewModel.onUpdateSchoolEvent(
                                                UpdateSchoolUiEvent.IsPmShriChanged("true")
                                            )
                                        }, colors = RadioButtonDefaults.colors(
                                            selectedColor = Color(0xFF101942)
                                        )
                                    )

                                    Text(
                                        text = "Yes", fontSize = 14.sp, color = Color(0xFF334155)
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = !updateSchoolState.isPmShriName.toBoolean(), onClick = {
                                            viewModel.onUpdateSchoolEvent(
                                                UpdateSchoolUiEvent.IsPmShriChanged("false")
                                            )
                                        }, colors = RadioButtonDefaults.colors(
                                            selectedColor = Color(0xFF101942)
                                        )
                                    )

                                    Text(
                                        text = "No", fontSize = 14.sp, color = Color(0xFF334155)
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Spacer(modifier = Modifier.width(24.dp).weight(1f))

                        Spacer(modifier = Modifier.width(24.dp).weight(1f))

                        Spacer(modifier = Modifier.width(24.dp).weight(1f))

                        Spacer(modifier = Modifier.width(24.dp).weight(1f))

                        AnimatedVisibility(
                            modifier = Modifier.weight(1f).padding(top = 32.dp),
                            visible = buttonVisible,
                            enter = fadeIn(tween(400)) + slideInVertically(initialOffsetY = { 20 })
                        ) {
                            Button(
                                onClick = {
                                    viewModel.onUpdateSchoolEvent(UpdateSchoolUiEvent.UpdateSchoolDetails)
                                },
                                enabled = !updateSchoolState.isLoading,
                                modifier = Modifier.fillMaxWidth().height(50.dp),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF101942), contentColor = Color.White
                                )
                            ) {
                                if (updateSchoolState.isLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(24.dp),
                                        color = Color.White,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Text(
                                        text = "Update School",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
