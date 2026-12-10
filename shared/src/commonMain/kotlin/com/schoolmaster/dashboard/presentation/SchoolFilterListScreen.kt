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
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.schoolmaster.auth.presentation.FilterSchoolUiEvent
import com.schoolmaster.auth.presentation.LoginViewModel
import com.schoolmaster.auth.presentation.UpdateSchoolUiEvent

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SchoolFilterListScreen(
    viewModel: LoginViewModel,
    userEmail: String = "admin@example.com",
    onBackDashboard: () -> Unit,
    onUpdateSchool: (String) -> Unit,
    onLogout: () -> Unit,
    onFilterSuccessfully: () -> Unit
) {

    val shakeOffset = remember { Animatable(0f) }
    var emailVisible by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }
    var buttonVisible by remember { mutableStateOf(false) }
    var stateExpanded by remember { mutableStateOf(false) }
    var districtExpanded by remember { mutableStateOf(false) }
    var blockExpanded by remember { mutableStateOf(false) }

    val filterSchoolState by viewModel.uiFilterSchoolState.collectAsState()

    val displayedSchools =
        remember(filterSchoolState.filteredSchools, filterSchoolState.schoolName) {
            if (filterSchoolState.schoolName.isBlank()) {
                filterSchoolState.filteredSchools
            } else {
                filterSchoolState.filteredSchools.filter {
                    it.name.contains(filterSchoolState.schoolName, ignoreCase = true) ||
                            it.udiseCode.contains(filterSchoolState.schoolName, ignoreCase = true)
                }
            }
        }

    LaunchedEffect(filterSchoolState.onFilterSuccessful) {
        if (filterSchoolState.onFilterSuccessful) {
            viewModel.resetFilterSuccessState()
        }
    }

    LaunchedEffect(Unit) {
        emailVisible = true
        passwordVisible = true
        buttonVisible = true
        viewModel.onFilterSchoolEvent(FilterSchoolUiEvent.LoadStates)
    }

    LaunchedEffect(filterSchoolState.generalError) {
        if (filterSchoolState.generalError != null) {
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
            // 1. Title & Back to Dashboard button row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = "Search/Filter School Details",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "You can search all school by filling the detail below.",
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

            // 2. Spacing between header and filter UI
            Spacer(modifier = Modifier.height(24.dp))

            // 3. Filter UI
            // state, district, block and search button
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
                                    viewModel.onFilterSchoolEvent(FilterSchoolUiEvent.LoadStates)
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = filterSchoolState.stateName,
                                onValueChange = {},
                                readOnly = true,
                                placeholder = {
                                    Text(
                                        text = "Select State", color = Color(0xFF94A3B8)
                                    )
                                },
                                isError = filterSchoolState.stateNameError != null ||
                                        filterSchoolState.statesError != null,
                                supportingText = {
                                    val errorText = filterSchoolState.stateNameError
                                        ?: filterSchoolState.statesError
                                    if (errorText != null) {
                                        Text(
                                            text = errorText,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    } else if (filterSchoolState.isStatesLoading) {
                                        Text(
                                            text = "Loading states...",
                                            color = Color(0xFF64748B)
                                        )
                                    }
                                },
                                singleLine = true,
                                trailingIcon = {
                                    if (filterSchoolState.isStatesLoading) {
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
                                filterSchoolState.stateOptions.forEach { state ->
                                    DropdownMenuItem(text = {
                                        Text(text = state.name)
                                    }, onClick = {
                                        viewModel.onFilterSchoolEvent(
                                            FilterSchoolUiEvent.StateSelected(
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
                                    viewModel.onFilterSchoolEvent(FilterSchoolUiEvent.LoadDistricts)
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = filterSchoolState.districtName,
                                onValueChange = { },
                                readOnly = true,
                                placeholder = {
                                    Text(
                                        text = "Select District", color = Color(0xFF94A3B8)
                                    )
                                },
                                isError = filterSchoolState.districtNameError != null ||
                                        filterSchoolState.districtsError != null,
                                supportingText = {
                                    val errorText = filterSchoolState.districtNameError
                                        ?: filterSchoolState.districtsError
                                    if (errorText != null) {
                                        Text(
                                            text = errorText,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    } else if (filterSchoolState.isDistrictsLoading) {
                                        Text(
                                            text = "Loading districts...",
                                            color = Color(0xFF64748B)
                                        )
                                    }
                                },
                                singleLine = true,
                                trailingIcon = {
                                    if (filterSchoolState.isDistrictsLoading) {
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
                                filterSchoolState.districtOptions.forEach { district ->
                                    DropdownMenuItem(text = {
                                        Text(text = district.name)
                                    }, onClick = {
                                        viewModel.onFilterSchoolEvent(
                                            FilterSchoolUiEvent.DistrictSelected(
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
                                    viewModel.onFilterSchoolEvent(FilterSchoolUiEvent.LoadBlocks)
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = filterSchoolState.blockName,
                                onValueChange = { },
                                readOnly = true,
                                placeholder = {
                                    Text(
                                        text = "Select Block", color = Color(0xFF94A3B8)
                                    )
                                },
                                isError = filterSchoolState.blockNameError != null ||
                                        filterSchoolState.blocksError != null,
                                supportingText = {
                                    val errorText = filterSchoolState.blockNameError
                                        ?: filterSchoolState.blocksError
                                    if (errorText != null) {
                                        Text(
                                            text = errorText,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    } else if (filterSchoolState.isBlocksLoading) {
                                        Text(
                                            text = "Loading blocks...",
                                            color = Color(0xFF64748B)
                                        )
                                    }
                                },
                                singleLine = true,
                                trailingIcon = {
                                    if (filterSchoolState.isBlocksLoading) {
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
                                filterSchoolState.blockOptions.forEach { block ->
                                    DropdownMenuItem(text = {
                                        Text(text = block.name)
                                    }, onClick = {
                                        viewModel.onFilterSchoolEvent(
                                            FilterSchoolUiEvent.BlockSelected(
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
                    modifier = Modifier.weight(1f).padding(top = 32.dp),
                    visible = buttonVisible,
                    enter = fadeIn(tween(400)) + slideInVertically(initialOffsetY = { 20 })
                ) {
                    Button(
                        onClick = {
                            viewModel.onFilterSchoolEvent(FilterSchoolUiEvent.FilterSchoolDetails)
                        },
                        enabled = !filterSchoolState.isLoading,
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF101942), contentColor = Color.White
                        )
                    ) {
                        if (filterSchoolState.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = "Search School",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.Top
            ) {
                if (filterSchoolState.filteredSchools.isNotEmpty()) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .height(24.dp)
                                .background(
                                    Color(0xFFFBBF24),
                                    RoundedCornerShape(2.dp)
                                )
                        )
                        Text(
                            text = "${filterSchoolState.filteredSchools.size} schools found",
                            color = Color(0xFF0F172A),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.width(24.dp).weight(1f))

                    Spacer(modifier = Modifier.width(24.dp).weight(1f))

                    /* AnimatedVisibility(
                         modifier = Modifier.weight(1f),
                         visible = true,
                         enter = fadeIn(tween(400)) + slideInVertically(initialOffsetY = { 20 })
                     ) {
                         OutlinedTextField(
                             value = filterSchoolState.schoolName,
                             onValueChange = { nameOfSchool ->
                                 viewModel.onUpdateSchoolEvent(
                                     UpdateSchoolUiEvent.SchoolNameChanged(
                                         nameOfSchool
                                     )
                                 )
                             },
                             placeholder = {
                                 Text(
                                     "Enter School Name/UDISE Code", color = Color(0xFF94A3B8)
                                 )
                             },
                             isError = filterSchoolState.schoolNameError != null,
                             supportingText = {
                                 if (filterSchoolState.schoolNameError != null) Text(
                                     filterSchoolState.schoolNameError!!,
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
                     }*/
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 4. Results List
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (filterSchoolState.filteredSchools.isNotEmpty()) {
                    items(filterSchoolState.filteredSchools) { school ->
                        var isCardHovered by remember { mutableStateOf(false) }

                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isCardHovered) Color(0xFFFFFBEB) else Color.White
                            ),
                            border = BorderStroke(
                                1.5.dp,
                                if (isCardHovered) Color(0xFFFBBF24) else Color(0xFFE2E8F0)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .pointerInput(Unit) {
                                    awaitPointerEventScope {
                                        while (true) {
                                            val event = awaitPointerEvent()
                                            when (event.type) {
                                                PointerEventType.Enter -> isCardHovered =
                                                    true

                                                PointerEventType.Exit -> isCardHovered =
                                                    false
                                            }
                                        }
                                    }
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Min),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(if (isCardHovered) 6.dp else 0.dp)
                                        .fillMaxHeight()
                                        .background(Color(0xFFFBBF24))
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 24.dp, vertical = 20.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    // Left side group: Serial Number, Icon, School Name/Badges, State, District, Block
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = school.serialNumber,
                                            color = Color(0xFF64748B),
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold
                                        )

                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = Color(0xFFFEF3C7),
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                SchoolIcon(
                                                    tint = Color(0xFFD97706),
                                                    modifier = Modifier.size(24.dp)
                                                )
                                            }
                                        }

                                        Column(
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = school.name,
                                                color = Color(0xFF0F172A),
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = Color(0xFFFEF3C7)
                                                ) {
                                                    Text(
                                                        text = "UDISE ${school.udiseCode}",
                                                        color = Color(0xFF92400E),
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(
                                                            horizontal = 8.dp,
                                                            vertical = 4.dp
                                                        )
                                                    )
                                                }
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = Color(0xFFF1F5F9)
                                                ) {
                                                    Text(
                                                        text = "ID ${school.schoolId}",
                                                        color = Color(0xFF475569),
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Medium,
                                                        modifier = Modifier.padding(
                                                            horizontal = 8.dp,
                                                            vertical = 4.dp
                                                        )
                                                    )
                                                }
                                            }
                                        }

                                        // State, District, Block beside school info with little padding
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                                            modifier = Modifier.padding(start = 16.dp)
                                        ) {
                                            // State
                                            Row(
                                                modifier = Modifier.weight(1f),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = Color(0xFFEFF6FF),
                                                    modifier = Modifier.size(32.dp)
                                                        .padding(start = 10.dp)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        MapIcon(
                                                            tint = Color(0xFF3B82F6),
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                    }
                                                }

                                                Column {
                                                    Text(
                                                        text = "State",
                                                        color = Color(0xFF64748B),
                                                        fontSize = 11.sp
                                                    )
                                                    Text(
                                                        text = school.state,
                                                        color = Color(0xFF0F172A),
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.Medium
                                                    )
                                                }
                                            }

                                            // District
                                            Row(
                                                modifier = Modifier.weight(1f),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = Color(0xFFECFDF5),
                                                    modifier = Modifier.size(32.dp)
                                                        .padding(start = 10.dp)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        LocationPinIcon(
                                                            tint = Color(0xFF10B981),
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                    }
                                                }

                                                Column {
                                                    Text(
                                                        text = "District",
                                                        color = Color(0xFF64748B),
                                                        fontSize = 11.sp
                                                    )
                                                    Text(
                                                        text = school.district,
                                                        color = Color(0xFF0F172A),
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.Medium
                                                    )
                                                }
                                            }

                                            // Block
                                            Row(
                                                modifier = Modifier.weight(1f),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = Color(0xFFFEF3C7),
                                                    modifier = Modifier.size(32.dp)
                                                        .padding(start = 10.dp)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        BuildingIcon(
                                                            tint = Color(0xFFD97706),
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                    }
                                                }

                                                Column {
                                                    Text(
                                                        text = "Block",
                                                        color = Color(0xFF64748B),
                                                        fontSize = 11.sp
                                                    )
                                                    Text(
                                                        text = school.block,
                                                        color = Color(0xFF0F172A),
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.Medium
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    // Right side: Edit button in right corner
                                    Button(
                                        onClick = {
                                            viewModel.setSelectedSchoolId(school.id)
                                            onUpdateSchool(school.id)
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFFE5F4FF)
                                        ),
                                        border = BorderStroke(1.dp, Color(0xFFBAE6FD)),
                                        contentPadding = PaddingValues(
                                            horizontal = 14.dp,
                                            vertical = 6.dp
                                        )
                                    ) {
                                        Text(
                                            text = "Edit",
                                            color = Color(0xFF475569),
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else if (!filterSchoolState.isLoading && filterSchoolState.onFilterSuccessful) {
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(top = 48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No schools found for the selected criteria",
                                color = Color(0xFF64748B)
                            )
                        }
                    }
                }
            }
        }
    }
}
