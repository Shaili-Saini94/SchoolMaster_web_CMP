package com.schoolmaster.dashboard.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.schoolmaster.auth.presentation.CreateSchoolUiEvent
import com.schoolmaster.auth.presentation.LoginViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateSchoolScreen(
    viewModel: LoginViewModel,
    token: String = "admin@example.com",
    userEmail: String = "admin@example.com",
    onBackDashboard: () -> Unit,
    onLogout: () -> Unit,
    onCreateSuccessfully: () -> Unit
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
    var isPmShriSchool by remember { mutableStateOf(false) }

    val createSchoolState by viewModel.uiCreateSchoolState.collectAsState()
    LaunchedEffect(createSchoolState.isCreateSuccessful) {
        if (createSchoolState.isCreateSuccessful) {
            onCreateSuccessfully()
        }
    }

    // Reveal the content in section 3 after first composition.
    LaunchedEffect(Unit) {
        emailVisible = true
        passwordVisible = true
        buttonVisible = true
        viewModel.onCreateSchoolEvent(CreateSchoolUiEvent.LoadSchoolCategories)
    }

    LaunchedEffect(createSchoolState.generalError) {
        if (createSchoolState.generalError != null) {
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
                                CreateSchoolIcon(tint = Color(0xFF101942))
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
                            CreateLogoutIcon(tint = Color.White)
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
                // 1. Title & Back to Dashboard button row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Text(
                            text = "Create School Details",
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "You can add/create school by filling the detail below.",
                            fontSize = 14.sp,
                            color = Color(0xFF64748B)
                        )
                    }

                    Button(
                        onClick = onBackDashboard,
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
                            text = "Back to dashboard",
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
                                    value = createSchoolState.schoolName,
                                    onValueChange = { nameOfSchool ->
                                        viewModel.onCreateSchoolEvent(
                                            CreateSchoolUiEvent.SchoolNameChanged(
                                                nameOfSchool
                                            )
                                        )
                                    },
                                    placeholder = {
                                        Text(
                                            "Enter School Name", color = Color(0xFF94A3B8)
                                        )
                                    },
                                    isError = createSchoolState.schoolNameError != null,
                                    supportingText = {
                                        if (createSchoolState.schoolNameError != null) Text(
                                            createSchoolState.schoolNameError!!,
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
                                    value = createSchoolState.usdiseCode,
                                    onValueChange = { udiseDoce ->
                                        viewModel.onCreateSchoolEvent(
                                            CreateSchoolUiEvent.UdiseCodeChanged(
                                                udiseDoce
                                            )
                                        )
                                    },
                                    placeholder = {
                                        Text(
                                            "Enter UDISE Code", color = Color(0xFF94A3B8)
                                        )
                                    },
                                    isError = createSchoolState.usdiseCodeError != null,
                                    supportingText = {
                                        if (createSchoolState.usdiseCodeError != null) Text(
                                            createSchoolState.usdiseCodeError!!,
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
                                            viewModel.onCreateSchoolEvent(CreateSchoolUiEvent.LoadSchoolCategories)
                                        }
                                    }, modifier = Modifier.fillMaxWidth()
                                ) {
                                    OutlinedTextField(
                                        value = createSchoolState.schoolCategoryName,
                                        onValueChange = { },
                                        readOnly = true,
                                        placeholder = {
                                            Text(
                                                text = "Select School Category",
                                                color = Color(0xFF94A3B8)
                                            )
                                        },
                                        isError = createSchoolState.schoolCategoryNameError != null ||
                                                createSchoolState.schoolCategoriesError != null,
                                        supportingText = {
                                            val errorText = createSchoolState.schoolCategoryNameError
                                                ?: createSchoolState.schoolCategoriesError
                                            if (errorText != null) {
                                                Text(
                                                    text = errorText,
                                                    color = MaterialTheme.colorScheme.error
                                                )
                                            } else if (createSchoolState.isSchoolCategoriesLoading) {
                                                Text(
                                                    text = "Loading school categories...",
                                                    color = Color(0xFF64748B)
                                                )
                                            }
                                        },
                                        singleLine = true,
                                        trailingIcon = {
                                            if (createSchoolState.isSchoolCategoriesLoading) {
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
                                        createSchoolState.schoolCategoryOptions.forEach { schoolCategory ->
                                            DropdownMenuItem(text = {
                                                Text(text = schoolCategory.name)
                                            }, onClick = {
                                                viewModel.onCreateSchoolEvent(
                                                    CreateSchoolUiEvent.SchoolCategorySelected(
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
                                            viewModel.onCreateSchoolEvent(CreateSchoolUiEvent.LoadSchoolTypes)
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    OutlinedTextField(
                                        value = createSchoolState.schoolTypeName,
                                        onValueChange = { },
                                        readOnly = true,
                                        placeholder = {
                                            Text(
                                                text = "Select School Type",
                                                color = Color(0xFF94A3B8)
                                            )
                                        },
                                        isError = createSchoolState.schoolTypeNameError != null ||
                                                createSchoolState.schoolTypesError != null,
                                        supportingText = {
                                            val errorText = createSchoolState.schoolTypeNameError
                                                ?: createSchoolState.schoolTypesError
                                            if (errorText != null) {
                                                Text(
                                                    text = errorText,
                                                    color = MaterialTheme.colorScheme.error
                                                )
                                            } else if (createSchoolState.isSchoolTypesLoading) {
                                                Text(
                                                    text = "Loading school types...",
                                                    color = Color(0xFF64748B)
                                                )
                                            }
                                        },
                                        singleLine = true,
                                        trailingIcon = {
                                            if (createSchoolState.isSchoolTypesLoading) {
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
                                        createSchoolState.schoolTypeOptions.forEach { schoolType ->
                                            DropdownMenuItem(text = {
                                                Text(text = schoolType.name)
                                            }, onClick = {
                                                viewModel.onCreateSchoolEvent(
                                                    CreateSchoolUiEvent.SchoolTypeSelected(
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
                                            viewModel.onCreateSchoolEvent(CreateSchoolUiEvent.LoadStates)
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    OutlinedTextField(
                                        value = createSchoolState.stateName,
                                        onValueChange = { },
                                        readOnly = true,
                                        placeholder = {
                                            Text(
                                                text = "Select State", color = Color(0xFF94A3B8)
                                            )
                                        },
                                        isError = createSchoolState.stateNameError != null ||
                                                createSchoolState.statesError != null,
                                        supportingText = {
                                            val errorText = createSchoolState.stateNameError
                                                ?: createSchoolState.statesError
                                            if (errorText != null) {
                                                Text(
                                                    text = errorText,
                                                    color = MaterialTheme.colorScheme.error
                                                )
                                            } else if (createSchoolState.isStatesLoading) {
                                                Text(
                                                    text = "Loading states...",
                                                    color = Color(0xFF64748B)
                                                )
                                            }
                                        },
                                        singleLine = true,
                                        trailingIcon = {
                                            if (createSchoolState.isStatesLoading) {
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
                                        createSchoolState.stateOptions.forEach { stateItem ->
                                            DropdownMenuItem(text = {
                                                Text(text = stateItem.name)
                                            }, onClick = {
                                                viewModel.onCreateSchoolEvent(
                                                    CreateSchoolUiEvent.StateSelected(
                                                        id = stateItem.id.orEmpty(),
                                                        name = stateItem.name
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
                                            viewModel.onCreateSchoolEvent(CreateSchoolUiEvent.LoadDistricts)
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    OutlinedTextField(
                                        value = createSchoolState.districtName,
                                        onValueChange = { },
                                        readOnly = true,
                                        placeholder = {
                                            Text(
                                                text = "Select District", color = Color(0xFF94A3B8)
                                            )
                                        },
                                        isError = createSchoolState.districtNameError != null ||
                                                createSchoolState.districtsError != null,
                                        supportingText = {
                                            val errorText = createSchoolState.districtNameError
                                                ?: createSchoolState.districtsError
                                            if (errorText != null) {
                                                Text(
                                                    text = errorText,
                                                    color = MaterialTheme.colorScheme.error
                                                )
                                            } else if (createSchoolState.isDistrictsLoading) {
                                                Text(
                                                    text = "Loading districts...",
                                                    color = Color(0xFF64748B)
                                                )
                                            }
                                        },
                                        singleLine = true,
                                        trailingIcon = {
                                            if (createSchoolState.isDistrictsLoading) {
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
                                        createSchoolState.districtOptions.forEach { districtItem ->
                                            DropdownMenuItem(text = {
                                                Text(text = districtItem.name)
                                            }, onClick = {
                                                viewModel.onCreateSchoolEvent(
                                                    CreateSchoolUiEvent.DistrictSelected(
                                                        id = districtItem.id.orEmpty(),
                                                        name = districtItem.name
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
                                            viewModel.onCreateSchoolEvent(CreateSchoolUiEvent.LoadBlocks)
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    OutlinedTextField(
                                        value = createSchoolState.blockName,
                                        onValueChange = { },
                                        readOnly = true,
                                        placeholder = {
                                            Text(
                                                text = "Select Block", color = Color(0xFF94A3B8)
                                            )
                                        },
                                        isError = createSchoolState.blockNameError != null ||
                                                createSchoolState.blocksError != null,
                                        supportingText = {
                                            val errorText = createSchoolState.blockNameError
                                                ?: createSchoolState.blocksError
                                            if (errorText != null) {
                                                Text(
                                                    text = errorText,
                                                    color = MaterialTheme.colorScheme.error
                                                )
                                            } else if (createSchoolState.isBlocksLoading) {
                                                Text(
                                                    text = "Loading blocks...",
                                                    color = Color(0xFF64748B)
                                                )
                                            }
                                        },
                                        singleLine = true,
                                        trailingIcon = {
                                            if (createSchoolState.isBlocksLoading) {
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
                                        createSchoolState.blockOptions.forEach { blockItem ->
                                            DropdownMenuItem(text = {
                                                Text(text = blockItem.name)
                                            }, onClick = {
                                                viewModel.onCreateSchoolEvent(
                                                    CreateSchoolUiEvent.BlockSelected(
                                                        id = blockItem.id.orEmpty(),
                                                        name = blockItem.name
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
                                    value = createSchoolState.villageName,
                                    onValueChange = { village ->
                                        viewModel.onCreateSchoolEvent(
                                            CreateSchoolUiEvent.VillageChanged(
                                                village
                                            )
                                        )
                                    },
                                    placeholder = {
                                        Text(
                                            "Enter Village Name", color = Color(0xFF94A3B8)
                                        )
                                    },
                                    isError = createSchoolState.villageNameError != null,
                                    supportingText = {
                                        if (createSchoolState.villageNameError != null) Text(
                                            createSchoolState.villageNameError!!,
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
                                    value = createSchoolState.clusterName,
                                    onValueChange = { cluster ->
                                        viewModel.onCreateSchoolEvent(
                                            CreateSchoolUiEvent.ClusterChanged(
                                                cluster
                                            )
                                        )
                                    },
                                    placeholder = {
                                        Text(
                                            "Enter Cluster Name", color = Color(0xFF94A3B8)
                                        )
                                    },
                                    isError = createSchoolState.clusterNameError != null,
                                    supportingText = {
                                        if (createSchoolState.clusterNameError != null) Text(
                                            createSchoolState.clusterNameError!!,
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
                                            viewModel.onCreateSchoolEvent(CreateSchoolUiEvent.LoadLocations)
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    OutlinedTextField(
                                        value = createSchoolState.locationName,
                                        onValueChange = { },
                                        readOnly = true,
                                        placeholder = {
                                            Text(
                                                text = "Select Location", color = Color(0xFF94A3B8)
                                            )
                                        },
                                        isError = createSchoolState.locationNameError != null ||
                                                createSchoolState.locationsError != null,
                                        supportingText = {
                                            val errorText = createSchoolState.locationNameError
                                                ?: createSchoolState.locationsError
                                            if (errorText != null) {
                                                Text(
                                                    text = errorText,
                                                    color = MaterialTheme.colorScheme.error
                                                )
                                            } else if (createSchoolState.isLocationsLoading) {
                                                Text(
                                                    text = "Loading locations...",
                                                    color = Color(0xFF64748B)
                                                )
                                            }
                                        },
                                        singleLine = true,
                                        trailingIcon = {
                                            if (createSchoolState.isLocationsLoading) {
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
                                        createSchoolState.locationOptions.forEach { location ->
                                            DropdownMenuItem(text = {
                                                Text(text = location.name)
                                            }, onClick = {
                                                viewModel.onCreateSchoolEvent(
                                                    CreateSchoolUiEvent.LocationSelected(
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
                                            viewModel.onCreateSchoolEvent(CreateSchoolUiEvent.LoadStateManagement)
                                        }
                                    }, modifier = Modifier.fillMaxWidth()
                                ) {
                                    OutlinedTextField(
                                        value = createSchoolState.stateManagementName,
                                        onValueChange = { },
                                        readOnly = true,
                                        placeholder = {
                                            Text(
                                                text = "Select State Management",
                                                color = Color(0xFF94A3B8)
                                            )
                                        },
                                        isError = createSchoolState.stateManagementError != null ||
                                                createSchoolState.stateManagementApiError != null,
                                        supportingText = {
                                            val errorText = createSchoolState.stateManagementError
                                                ?: createSchoolState.stateManagementApiError
                                            if (errorText != null) {
                                                Text(
                                                    text = errorText,
                                                    color = MaterialTheme.colorScheme.error
                                                )
                                            } else if (createSchoolState.isStateManagementLoading) {
                                                Text(
                                                    text = "Loading state management...",
                                                    color = Color(0xFF64748B)
                                                )
                                            }
                                        },
                                        singleLine = true,
                                        trailingIcon = {
                                            if (createSchoolState.isStateManagementLoading) {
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
                                        createSchoolState.stateManagementOptions.forEach { stateManagement ->
                                            DropdownMenuItem(text = {
                                                Text(text = stateManagement.name)
                                            }, onClick = {
                                                viewModel.onCreateSchoolEvent(
                                                    CreateSchoolUiEvent.StateManagementSelected(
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
                                            viewModel.onCreateSchoolEvent(CreateSchoolUiEvent.LoadNationalManagement)
                                        }
                                    }, modifier = Modifier.fillMaxWidth()
                                ) {
                                    OutlinedTextField(
                                        value = createSchoolState.nationalManagementName,
                                        onValueChange = { },
                                        readOnly = true,
                                        placeholder = {
                                            Text(
                                                text = "Select National Management",
                                                color = Color(0xFF94A3B8)
                                            )
                                        },
                                        isError = createSchoolState.nationalManagementError != null ||
                                                createSchoolState.nationalManagementApiError != null,
                                        supportingText = {
                                            val errorText = createSchoolState.nationalManagementError
                                                ?: createSchoolState.nationalManagementApiError
                                            if (errorText != null) {
                                                Text(
                                                    text = errorText,
                                                    color = MaterialTheme.colorScheme.error
                                                )
                                            } else if (createSchoolState.isNationalManagementLoading) {
                                                Text(
                                                    text = "Loading national management...",
                                                    color = Color(0xFF64748B)
                                                )
                                            }
                                        },
                                        singleLine = true,
                                        trailingIcon = {
                                            if (createSchoolState.isNationalManagementLoading) {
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
                                        createSchoolState.nationalManagementOptions.forEach { nationalManagement ->
                                            DropdownMenuItem(text = {
                                                Text(text = nationalManagement.name)
                                            }, onClick = {
                                                viewModel.onCreateSchoolEvent(
                                                    CreateSchoolUiEvent.NationalManagementSelected(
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
                                            viewModel.onCreateSchoolEvent(CreateSchoolUiEvent.LoadSchoolStatus)
                                        }
                                    }, modifier = Modifier.fillMaxWidth()
                                ) {
                                    OutlinedTextField(
                                        value = createSchoolState.schoolStatusName,
                                        onValueChange = { },
                                        readOnly = true,
                                        placeholder = {
                                            Text(
                                                text = "Select School Status",
                                                color = Color(0xFF94A3B8)
                                            )
                                        },
                                        isError = createSchoolState.schoolStatusNameError != null ||
                                                createSchoolState.schoolStatusApiError != null,
                                        supportingText = {
                                            val errorText = createSchoolState.schoolStatusNameError
                                                ?: createSchoolState.schoolStatusApiError
                                            if (errorText != null) {
                                                Text(
                                                    text = errorText,
                                                    color = MaterialTheme.colorScheme.error
                                                )
                                            } else if (createSchoolState.isSchoolStatusLoading) {
                                                Text(
                                                    text = "Loading school status...",
                                                    color = Color(0xFF64748B)
                                                )
                                            }
                                        },
                                        singleLine = true,
                                        trailingIcon = {
                                            if (createSchoolState.isSchoolStatusLoading) {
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
                                        createSchoolState.schoolStatusOptions.forEach { schoolStatus ->
                                            DropdownMenuItem(text = {
                                                Text(text = schoolStatus.name)
                                            }, onClick = {
                                                viewModel.onCreateSchoolEvent(
                                                    CreateSchoolUiEvent.SchoolStatusSelected(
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
                                            viewModel.onCreateSchoolEvent(CreateSchoolUiEvent.LoadRegions)
                                        }
                                    }, modifier = Modifier.fillMaxWidth()
                                ) {
                                    OutlinedTextField(
                                        value = createSchoolState.regionName,
                                        onValueChange = { },
                                        readOnly = true,
                                        placeholder = {
                                            Text(
                                                text = "Select School Region",
                                                color = Color(0xFF94A3B8)
                                            )
                                        },
                                        isError = createSchoolState.regionNameError != null ||
                                                createSchoolState.regionsError != null,
                                        supportingText = {
                                            val errorText = createSchoolState.regionNameError
                                                ?: createSchoolState.regionsError
                                            if (errorText != null) {
                                                Text(
                                                    text = errorText,
                                                    color = MaterialTheme.colorScheme.error
                                                )
                                            } else if (createSchoolState.isRegionsLoading) {
                                                Text(
                                                    text = "Loading regions...",
                                                    color = Color(0xFF64748B)
                                                )
                                            }
                                        },
                                        singleLine = true,
                                        trailingIcon = {
                                            if (createSchoolState.isRegionsLoading) {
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
                                        createSchoolState.regionOptions.forEach { regionItem ->
                                            DropdownMenuItem(text = {
                                                Text(text = regionItem.name)
                                            }, onClick = {
                                                viewModel.onCreateSchoolEvent(
                                                    CreateSchoolUiEvent.RegionSelected(
                                                        id = regionItem.id.orEmpty(),
                                                        name = regionItem.name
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
                                        selected = isPmShriSchool, onClick = {
                                            isPmShriSchool = true
                                            viewModel.onCreateSchoolEvent(
                                                CreateSchoolUiEvent.IsPmShriChanged(isPmShriSchool.toString())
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
                                        selected = !isPmShriSchool, onClick = {
                                            isPmShriSchool = false
                                            viewModel.onCreateSchoolEvent(
                                                CreateSchoolUiEvent.IsPmShriChanged(isPmShriSchool.toString())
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
                                    viewModel.onCreateSchoolEvent(CreateSchoolUiEvent.SubmitSchoolDetails)
                                },
                                enabled = !createSchoolState.isLoading,
                                modifier = Modifier.fillMaxWidth().height(50.dp),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF101942), contentColor = Color.White
                                )
                            ) {
                                if (createSchoolState.isLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(24.dp),
                                        color = Color.White,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Text(
                                        text = "Create School",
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

@Composable
fun CreateBackIcon(
    modifier: Modifier = Modifier, tint: Color = Color.White
) {
    Box(
        modifier = modifier.size(18.dp), contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(14.dp)) {
            val strokeWidth = 2.5f.dp.toPx()

            // Horizontal arrow line
            drawLine(
                color = tint,
                start = Offset(size.width * 0.85f, size.height * 0.5f),
                end = Offset(size.width * 0.15f, size.height * 0.5f),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )

            // Upper arrow line
            drawLine(
                color = tint,
                start = Offset(size.width * 0.15f, size.height * 0.5f),
                end = Offset(size.width * 0.50f, size.height * 0.15f),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )

            // Lower arrow line
            drawLine(
                color = tint,
                start = Offset(size.width * 0.15f, size.height * 0.5f),
                end = Offset(size.width * 0.50f, size.height * 0.85f),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
fun CreateSchoolIcon(modifier: Modifier = Modifier, tint: Color = Color.White) {
    Box(modifier = modifier.size(24.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(20.dp)) {
            val strokeWidth = 2f.dp.toPx()
            // Roof
            val roofPath = androidx.compose.ui.graphics.Path().apply {
                moveTo(size.width * 0.1f, size.height * 0.5f)
                lineTo(size.width * 0.5f, size.height * 0.1f)
                lineTo(size.width * 0.9f, size.height * 0.5f)
            }
            drawPath(roofPath, color = tint, style = Stroke(width = strokeWidth))
            
            // Base
            drawRect(
                color = tint,
                topLeft = Offset(size.width * 0.2f, size.height * 0.5f),
                size = androidx.compose.ui.geometry.Size(size.width * 0.6f, size.height * 0.4f),
                style = Stroke(width = strokeWidth)
            )
            
            // Door
            drawLine(
                color = tint,
                start = Offset(size.width * 0.45f, size.height * 0.9f),
                end = Offset(size.width * 0.45f, size.height * 0.7f),
                strokeWidth = strokeWidth
            )
            drawLine(
                color = tint,
                start = Offset(size.width * 0.55f, size.height * 0.9f),
                end = Offset(size.width * 0.55f, size.height * 0.7f),
                strokeWidth = strokeWidth
            )
            drawLine(
                color = tint,
                start = Offset(size.width * 0.45f, size.height * 0.7f),
                end = Offset(size.width * 0.55f, size.height * 0.7f),
                strokeWidth = strokeWidth
            )
        }
    }
}

@Composable
fun CreateLogoutIcon(modifier: Modifier = Modifier, tint: Color = Color.White) {
    Box(modifier = modifier.size(16.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(14.dp)) {
            val strokeWidth = 1.5f.dp.toPx()
            // Door/Box
            val path = androidx.compose.ui.graphics.Path().apply {
                moveTo(size.width * 0.7f, size.height * 0.1f)
                lineTo(size.width * 0.2f, size.height * 0.1f)
                lineTo(size.width * 0.2f, size.height * 0.9f)
                lineTo(size.width * 0.7f, size.height * 0.9f)
            }
            drawPath(path, color = tint, style = Stroke(width = strokeWidth))
            
            // Arrow
            drawLine(
                color = tint,
                start = Offset(size.width * 0.4f, size.height * 0.5f),
                end = Offset(size.width * 0.9f, size.height * 0.5f),
                strokeWidth = strokeWidth
            )
            drawLine(
                color = tint,
                start = Offset(size.width * 0.9f, size.height * 0.5f),
                end = Offset(size.width * 0.7f, size.height * 0.3f),
                strokeWidth = strokeWidth
            )
            drawLine(
                color = tint,
                start = Offset(size.width * 0.9f, size.height * 0.5f),
                end = Offset(size.width * 0.7f, size.height * 0.7f),
                strokeWidth = strokeWidth
            )
        }
    }
}
