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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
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

    val stateList =
        listOf("Delhi", "Uttar Pradesh", "Haryana", "Rajasthan", "Maharashtra", "Gujarat", "Punjab")
    val districtList = listOf(
        "New Delhi",
        "North Delhi",
        "South Delhi",
        "East Delhi",
        "West Delhi",
        "Gurugram",
        "Noida",
        "Ghaziabad",
        "Faridabad"
    )
    val blockList = listOf(
        "New Delhi",
        "Karol Bagh",
        "Chanakyapuri",
        "Civil Lines",
        "Dwarka",
        "Najafgarh",
        "Mehrauli",
        "Vasant Vihar"
    )

    val schoolCategoryList = listOf(
        "Primary School",
        "Upper Primary School",
        "Secondary School",
        "Senior Secondary School",
        "Pre-Primary School",
        "Composite School"
    )

    val schoolTypeList = listOf(
        "Government",
        "Government Aided",
        "Private Unaided",
        "Central Government",
        "State Government",
        "Local Body"
    )

    val locationList = listOf(
        "Rural", "Urban", "Semi-Urban", "Tribal", "Remote Area"
    )

    val stateManagementList = listOf(
        "New Delhi", "Uttar Pradesh", "Haryana", "Punjab"
    )

    val nationalManagementList = listOf(
        "India", "Nepal", "Japan", "Kerala"
    )

    val schoolStatusList = listOf(
        "Operational", "In-Operational"
    )

    val regionalZoneList = listOf(
        "North Zone",
        "South Zone",
        "East Zone",
        "West Zone",
        "Central Zone",
        "North-East Zone",
        "North-West Zone",
        "South-East Zone",
        "South-West Zone"
    )

    val createSchoolState by viewModel.uiCreateSchoolState.collectAsState()
    LaunchedEffect(createSchoolState.isCreateSuccessful) {
        if (createSchoolState.isCreateSuccessful) {
            onCreateSuccessfully()
        }
    }

    // Reveal the content in section 3 after first composition.
    // Without this, titleVisible/subtitleVisible stay false and AnimatedVisibility hides the UI.
    LaunchedEffect(Unit) {
        emailVisible = true
        passwordVisible = true
        buttonVisible = true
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
                // 1. Title & Back to Dashboard button row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Text(
                            text = "Users",
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "Everyone who can access your workspace. Tap a card to filter.",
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
                        BackIcon(tint = Color.White)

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
                                    }, modifier = Modifier.fillMaxWidth()
                                ) {
                                    OutlinedTextField(
                                        value = createSchoolState.schoolCategoryName,
                                        onValueChange = { cateSchool ->
                                            viewModel.onCreateSchoolEvent(
                                                CreateSchoolUiEvent.SchoolCategoryChanged(
                                                    cateSchool
                                                )
                                            )
                                        },
                                        readOnly = true,
                                        placeholder = {
                                            Text(
                                                text = "Select School Category",
                                                color = Color(0xFF94A3B8)
                                            )
                                        },
                                        isError = createSchoolState.schoolCategoryNameError != null,
                                        supportingText = {
                                            createSchoolState.schoolCategoryNameError?.let {
                                                Text(
                                                    text = it,
                                                    color = MaterialTheme.colorScheme.error
                                                )
                                            }
                                        },
                                        singleLine = true,
                                        trailingIcon = {
                                            ExposedDropdownMenuDefaults.TrailingIcon(
                                                expanded = schoolCategoryExpanded
                                            )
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
                                        schoolCategoryList.forEach { schoolCategory ->
                                            DropdownMenuItem(text = {
                                                Text(text = schoolCategory)
                                            }, onClick = {
                                                viewModel.onCreateSchoolEvent(
                                                    CreateSchoolUiEvent.SchoolCategoryChanged(
                                                        schoolCategory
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
                                    onExpandedChange = { schoolTypeExpanded = !schoolTypeExpanded },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    OutlinedTextField(
                                        value = createSchoolState.schoolTypeName,
                                        onValueChange = { typeSchool ->
                                            viewModel.onCreateSchoolEvent(
                                                CreateSchoolUiEvent.SchoolTypeChanged(
                                                    typeSchool
                                                )
                                            )
                                        },
                                        readOnly = true,
                                        placeholder = {
                                            Text(
                                                text = "Select School Type",
                                                color = Color(0xFF94A3B8)
                                            )
                                        },
                                        isError = createSchoolState.schoolTypeNameError != null,
                                        supportingText = {
                                            createSchoolState.schoolTypeNameError?.let {
                                                Text(
                                                    text = it,
                                                    color = MaterialTheme.colorScheme.error
                                                )
                                            }
                                        },
                                        singleLine = true,
                                        trailingIcon = {
                                            ExposedDropdownMenuDefaults.TrailingIcon(
                                                expanded = schoolTypeExpanded
                                            )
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
                                        schoolTypeList.forEach { schoolType ->
                                            DropdownMenuItem(text = {
                                                Text(text = schoolType)
                                            }, onClick = {
                                                viewModel.onCreateSchoolEvent(
                                                    CreateSchoolUiEvent.SchoolTypeChanged(
                                                        schoolType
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
                                    onExpandedChange = { stateExpanded = !stateExpanded },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    OutlinedTextField(
                                        value = createSchoolState.stateName,
                                        onValueChange = { state ->
                                            viewModel.onCreateSchoolEvent(
                                                CreateSchoolUiEvent.StateChanged(
                                                    state
                                                )
                                            )
                                        },
                                        readOnly = true,
                                        placeholder = {
                                            Text(
                                                text = "Select State", color = Color(0xFF94A3B8)
                                            )
                                        },
                                        isError = createSchoolState.stateNameError != null,
                                        supportingText = {
                                            createSchoolState.stateNameError?.let {
                                                Text(
                                                    text = it,
                                                    color = MaterialTheme.colorScheme.error
                                                )
                                            }
                                        },
                                        singleLine = true,
                                        trailingIcon = {
                                            ExposedDropdownMenuDefaults.TrailingIcon(
                                                expanded = stateExpanded
                                            )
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
                                        stateList.forEach { state ->
                                            DropdownMenuItem(text = {
                                                Text(text = state)
                                            }, onClick = {
                                                viewModel.onCreateSchoolEvent(
                                                    CreateSchoolUiEvent.StateChanged(
                                                        state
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
                                    onExpandedChange = { districtExpanded = !districtExpanded },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    OutlinedTextField(
                                        value = createSchoolState.districtName,
                                        onValueChange = { district ->
                                            viewModel.onCreateSchoolEvent(
                                                CreateSchoolUiEvent.DistrictChanged(
                                                    district
                                                )
                                            )
                                        },
                                        readOnly = true,
                                        placeholder = {
                                            Text(
                                                text = "Select District", color = Color(0xFF94A3B8)
                                            )
                                        },
                                        isError = createSchoolState.districtNameError != null,
                                        supportingText = {
                                            createSchoolState.districtNameError?.let {
                                                Text(
                                                    text = it,
                                                    color = MaterialTheme.colorScheme.error
                                                )
                                            }
                                        },
                                        singleLine = true,
                                        trailingIcon = {
                                            ExposedDropdownMenuDefaults.TrailingIcon(
                                                expanded = districtExpanded
                                            )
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
                                        districtList.forEach { district ->
                                            DropdownMenuItem(text = {
                                                Text(text = district)
                                            }, onClick = {
                                                viewModel.onCreateSchoolEvent(
                                                    CreateSchoolUiEvent.DistrictChanged(
                                                        district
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
                                    onExpandedChange = { blockExpanded = !blockExpanded },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    OutlinedTextField(
                                        value = createSchoolState.blockName,
                                        onValueChange = { block ->
                                            viewModel.onCreateSchoolEvent(
                                                CreateSchoolUiEvent.BlockChanged(
                                                    block
                                                )
                                            )
                                        },
                                        readOnly = true,
                                        placeholder = {
                                            Text(
                                                text = "Select Block", color = Color(0xFF94A3B8)
                                            )
                                        },
                                        isError = createSchoolState.blockNameError != null,
                                        supportingText = {
                                            createSchoolState.blockNameError?.let {
                                                Text(
                                                    text = it,
                                                    color = MaterialTheme.colorScheme.error
                                                )
                                            }
                                        },
                                        singleLine = true,
                                        trailingIcon = {
                                            ExposedDropdownMenuDefaults.TrailingIcon(
                                                expanded = blockExpanded
                                            )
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
                                        blockList.forEach { block ->
                                            DropdownMenuItem(text = {
                                                Text(text = block)
                                            }, onClick = {
                                                viewModel.onCreateSchoolEvent(
                                                    CreateSchoolUiEvent.BlockChanged(
                                                        block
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
                                    onExpandedChange = { locationExpanded = !locationExpanded },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    OutlinedTextField(
                                        value = createSchoolState.locationName,
                                        onValueChange = { location ->
                                            viewModel.onCreateSchoolEvent(
                                                CreateSchoolUiEvent.LocationChanged(
                                                    location
                                                )
                                            )
                                        },
                                        readOnly = true,
                                        placeholder = {
                                            Text(
                                                text = "Select Location", color = Color(0xFF94A3B8)
                                            )
                                        },
                                        isError = createSchoolState.locationNameError != null,
                                        supportingText = {
                                            createSchoolState.locationNameError?.let {
                                                Text(
                                                    text = it,
                                                    color = MaterialTheme.colorScheme.error
                                                )
                                            }
                                        },
                                        singleLine = true,
                                        trailingIcon = {
                                            ExposedDropdownMenuDefaults.TrailingIcon(
                                                expanded = locationExpanded
                                            )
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
                                        locationList.forEach { location ->
                                            DropdownMenuItem(text = {
                                                Text(text = location)
                                            }, onClick = {
                                                viewModel.onCreateSchoolEvent(
                                                    CreateSchoolUiEvent.LocationChanged(
                                                        location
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
                                    }, modifier = Modifier.fillMaxWidth()
                                ) {
                                    OutlinedTextField(
                                        value = createSchoolState.stateManagementName,
                                        onValueChange = { stateManagement ->
                                            viewModel.onCreateSchoolEvent(
                                                CreateSchoolUiEvent.StateManagementChanged(
                                                    stateManagement
                                                )
                                            )
                                        },
                                        readOnly = true,
                                        placeholder = {
                                            Text(
                                                text = "Select State Management",
                                                color = Color(0xFF94A3B8)
                                            )
                                        },
                                        isError = createSchoolState.stateManagementError != null,
                                        supportingText = {
                                            createSchoolState.stateManagementError?.let {
                                                Text(
                                                    text = it,
                                                    color = MaterialTheme.colorScheme.error
                                                )
                                            }
                                        },
                                        singleLine = true,
                                        trailingIcon = {
                                            ExposedDropdownMenuDefaults.TrailingIcon(
                                                expanded = stateManagementExpanded
                                            )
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
                                        stateManagementList.forEach { stateManagement ->
                                            DropdownMenuItem(text = {
                                                Text(text = stateManagement)
                                            }, onClick = {
                                                viewModel.onCreateSchoolEvent(
                                                    CreateSchoolUiEvent.StateManagementChanged(
                                                        stateManagement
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
                                    }, modifier = Modifier.fillMaxWidth()
                                ) {
                                    OutlinedTextField(
                                        value = createSchoolState.nationalManagementName,
                                        onValueChange = { nationalManagement ->
                                            viewModel.onCreateSchoolEvent(
                                                CreateSchoolUiEvent.NationalManagementChanged(
                                                    nationalManagement
                                                )
                                            )
                                        },
                                        readOnly = true,
                                        placeholder = {
                                            Text(
                                                text = "Select National Management",
                                                color = Color(0xFF94A3B8)
                                            )
                                        },
                                        isError = createSchoolState.nationalManagementError != null,
                                        supportingText = {
                                            createSchoolState.nationalManagementError?.let {
                                                Text(
                                                    text = it,
                                                    color = MaterialTheme.colorScheme.error
                                                )
                                            }
                                        },
                                        singleLine = true,
                                        trailingIcon = {
                                            ExposedDropdownMenuDefaults.TrailingIcon(
                                                expanded = nationalManagementExpanded
                                            )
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
                                        nationalManagementList.forEach { nationalManagement ->
                                            DropdownMenuItem(text = {
                                                Text(text = nationalManagement)
                                            }, onClick = {
                                                viewModel.onCreateSchoolEvent(
                                                    CreateSchoolUiEvent.NationalManagementChanged(
                                                        nationalManagement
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
                                    }, modifier = Modifier.fillMaxWidth()
                                ) {
                                    OutlinedTextField(
                                        value = createSchoolState.schoolStatusName,
                                        onValueChange = { schoolStatus ->
                                            viewModel.onCreateSchoolEvent(
                                                CreateSchoolUiEvent.SchoolStatusChanged(
                                                    schoolStatus
                                                )
                                            )
                                        },
                                        readOnly = true,
                                        placeholder = {
                                            Text(
                                                text = "Select School Status",
                                                color = Color(0xFF94A3B8)
                                            )
                                        },
                                        isError = createSchoolState.schoolStatusNameError != null,
                                        supportingText = {
                                            createSchoolState.schoolStatusNameError?.let {
                                                Text(
                                                    text = it,
                                                    color = MaterialTheme.colorScheme.error
                                                )
                                            }
                                        },
                                        singleLine = true,
                                        trailingIcon = {
                                            ExposedDropdownMenuDefaults.TrailingIcon(
                                                expanded = schoolStatusExpanded
                                            )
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
                                        schoolStatusList.forEach { schoolStatus ->
                                            DropdownMenuItem(text = {
                                                Text(text = schoolStatus)
                                            }, onClick = {
                                                viewModel.onCreateSchoolEvent(
                                                    CreateSchoolUiEvent.SchoolStatusChanged(
                                                        schoolStatus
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
                                    }, modifier = Modifier.fillMaxWidth()
                                ) {
                                    OutlinedTextField(
                                        value = createSchoolState.regionName,
                                        onValueChange = { region ->
                                            viewModel.onCreateSchoolEvent(
                                                CreateSchoolUiEvent.RegionChanged(
                                                    region
                                                )
                                            )
                                        },
                                        readOnly = true,
                                        placeholder = {
                                            Text(
                                                text = "Select School Region",
                                                color = Color(0xFF94A3B8)
                                            )
                                        },
                                        isError = createSchoolState.regionNameError != null,
                                        supportingText = {
                                            createSchoolState.regionNameError?.let {
                                                Text(
                                                    text = it,
                                                    color = MaterialTheme.colorScheme.error
                                                )
                                            }
                                        },
                                        singleLine = true,
                                        trailingIcon = {
                                            ExposedDropdownMenuDefaults.TrailingIcon(
                                                expanded = regionExpanded
                                            )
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
                                        regionalZoneList.forEach { regionalZone ->
                                            DropdownMenuItem(text = {
                                                Text(text = regionalZone)
                                            }, onClick = {
                                                viewModel.onCreateSchoolEvent(
                                                    CreateSchoolUiEvent.RegionChanged(
                                                        regionalZone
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
fun BackIcon(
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