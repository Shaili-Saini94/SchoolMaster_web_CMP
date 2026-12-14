package com.schoolmaster.dashboard.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.ui.layout.ContentScale
import com.web.schoolmaster.shared.Res
import com.web.schoolmaster.shared.school_orbit_animated
import org.jetbrains.compose.resources.painterResource
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.schoolmaster.auth.presentation.LoginViewModel
import com.web.schoolmaster.shared.ic_school
import com.web.schoolmaster.theme.PrimaryColor
import com.web.schoolmaster.theme.PrimaryContainerColor

data class SchoolItem(
    val id: String,
    val serialNumber: String,
    val name: String,
    val udiseCode: String,
    val schoolId: String,
    val state: String,
    val district: String,
    val block: String
)

@Composable
fun DashboardScreen(
    viewModel: LoginViewModel,
    username: String = "Admin",
    onAllSchool: () -> Unit,
    onAddSchool: () -> Unit,
    onCreateBulkSchool: () -> Unit,
    onUpdateSchool: (String) -> Unit,
    onLogout: () -> Unit
) {
    var udiseQuery by remember { mutableStateOf("") }
    var schoolIdQuery by remember { mutableStateOf("") }
    var executedQuery by remember { mutableStateOf("") }
    var searchType by remember { mutableStateOf("udise") }

    val schoolList = remember { mutableStateListOf<SchoolItem>() }

    var showCreateSchoolDialog by remember { mutableStateOf(false) }

    val filteredSchools = if (executedQuery.isBlank()) {
        emptyList()
    } else {
        schoolList
    }

    val isSearchActive = executedQuery.isNotBlank()

    if (showCreateSchoolDialog) {
        CreateSchoolDialog(
            onDismiss = {
                showCreateSchoolDialog = false
            },
            onCreateSingle = {
                showCreateSchoolDialog = false
                onAddSchool()
            },
            onCreateBulk = {
                showCreateSchoolDialog = false
                onCreateBulkSchool()
            }
        )
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFF0B112B)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF0B112B))
        ) {
            // Top Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0F172A))
                    .padding(horizontal = 32.dp, vertical = 20.dp)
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
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFFBBF24),
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                SchoolIcon(tint = Color(0xFF0B112B))
                            }
                        }
                        Column {
                            Text(
                                text = "Welcome",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = username,
                                color = Color(0xFF94A3B8),
                                fontSize = 12.sp
                            )
                        }
                    }

                    // Right Actions
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Button(
                            onClick = {
                                onAddSchool()
//                                showCreateSchoolDialog = true
                            },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFBBF24)),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                PlusIcon(tint = Color(0xFF0B112B))
                                Text(
                                    text = "Create School",
                                    color = Color(0xFF0B112B),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Button(
                            onClick = onAllSchool,
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFBBF24)),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ListIcon(tint = Color(0xFF0B112B))
                                Text(
                                    text = "All School",
                                    color = Color(0xFF0B112B),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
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
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                LogoutIcon(tint = Color.White)
                                Text(
                                    text = "Logout",
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }

            // Main Scrollable Content
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 32.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // Search Schools Card
                item {
                    var isSearchCardHovered by remember { mutableStateOf(false) }
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF131C38)),
                        border = BorderStroke(
                            1.dp,
                            if (isSearchCardHovered) Color(0xFFFBBF24) else Color(0xFF1E293B)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .pointerInput(Unit) {
                                awaitPointerEventScope {
                                    while (true) {
                                        val event = awaitPointerEvent()
                                        when (event.type) {
                                            PointerEventType.Enter -> isSearchCardHovered = true
                                            PointerEventType.Exit -> isSearchCardHovered = false
                                        }
                                    }
                                }
                            }
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            verticalArrangement = Arrangement.spacedBy(20.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "Search schools",
                                    color = Color.White,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Use either option below",
                                    color = Color(0xFF94A3B8),
                                    fontSize = 13.sp
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // UDISE CODE Box with Focus & Hover highlighting
                                val udiseFocusRequester = remember { FocusRequester() }
                                var isUdiseFocused by remember { mutableStateOf(false) }
                                var isUdiseHovered by remember { mutableStateOf(false) }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "UDISE CODE",
                                        color = Color(0xFFFBBF24),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.sp
                                    )

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(
                                                if (isUdiseFocused) Color(0xFF17203F) else Color(
                                                    0xFF0F172A
                                                ),
                                                RoundedCornerShape(8.dp)
                                            )
                                            .border(
                                                1.5.dp,
                                                when {
                                                    isUdiseFocused -> Color(0xFFFBBF24)
                                                    isUdiseHovered -> Color(0xFFFBBF24).copy(alpha = 0.7f)
                                                    else -> Color(0xFF334155)
                                                },
                                                RoundedCornerShape(8.dp)
                                            )
                                            .pointerInput(Unit) {
                                                awaitPointerEventScope {
                                                    while (true) {
                                                        val event = awaitPointerEvent()
                                                        when (event.type) {
                                                            PointerEventType.Enter -> isUdiseHovered =
                                                                true

                                                            PointerEventType.Exit -> isUdiseHovered =
                                                                false
                                                        }
                                                    }
                                                }
                                            }
                                            .clickable { udiseFocusRequester.requestFocus() }
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        HashIcon(
                                            tint = if (isUdiseFocused) Color(0xFFFBBF24) else Color(
                                                0xFF94A3B8
                                            )
                                        )
                                        OutlinedTextField(
                                            value = udiseQuery,
                                            onValueChange = {
                                                if (it.length <= 13 && it.all { char -> char.isLetterOrDigit() }) {
                                                    udiseQuery = it
                                                    searchType = "udise"
                                                    if (it.isBlank()) {
                                                        executedQuery = ""
                                                        schoolList.clear()
                                                    } else {
                                                        schoolIdQuery = ""
                                                    }
                                                }
                                            },
                                            placeholder = {
                                                Text(
                                                    "Enter UDISE code here",
                                                    color = Color(0xFF475569)
                                                )
                                            },
                                            singleLine = true,
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = Color.Transparent,
                                                unfocusedBorderColor = Color.Transparent,
                                                disabledBorderColor = Color.Transparent,
                                                focusedTextColor = Color.White,
                                                unfocusedTextColor = Color.White,
                                                cursorColor = Color.White
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .focusRequester(udiseFocusRequester)
                                                .onFocusChanged { isUdiseFocused = it.isFocused }
                                        )

                                        Button(
                                            onClick = {
                                                val query = udiseQuery
                                                executedQuery = query
                                                searchType = "udise"
                                                schoolList.clear()
                                                viewModel.searchSchoolByUdise(
                                                    udiseCode = query,
                                                    onSuccess = { schools ->
                                                        schoolList.clear()
                                                        schoolList.addAll(schools)
                                                    },
                                                    onError = { err ->
                                                        schoolList.clear()
                                                    }
                                                )
                                            },
                                            enabled = udiseQuery.isNotBlank(),
                                            shape = RoundedCornerShape(6.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Color(0xFFFBBF24),
                                                disabledContainerColor = Color(0xFF1E293B),
                                                disabledContentColor = Color(0xFF475569)
                                            ),
                                            contentPadding = PaddingValues(
                                                horizontal = 16.dp,
                                                vertical = 8.dp
                                            )
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                SearchIcon(
                                                    tint = if (udiseQuery.isNotBlank()) Color(
                                                        0xFF0B112B
                                                    ) else Color(0xFF475569),
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(
                                                    text = "Search",
                                                    color = if (udiseQuery.isNotBlank()) Color(
                                                        0xFF0B112B
                                                    ) else Color(0xFF475569),
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }

                                    Text(
                                        text = "${udiseQuery.length}/13 characters",
                                        color = Color(0xFF64748B),
                                        fontSize = 11.sp
                                    )
                                }

                                // OR Circle Divider
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(Color(0xFF0F172A), CircleShape)
                                        .border(1.dp, Color(0xFF334155), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "OR",
                                        color = Color(0xFFFBBF24),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                // SCHOOL ID Box with Focus & Hover highlighting
                                val schoolIdFocusRequester = remember { FocusRequester() }
                                var isSchoolIdFocused by remember { mutableStateOf(false) }
                                var isSchoolIdHovered by remember { mutableStateOf(false) }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "SCHOOL ID",
                                        color = Color(0xFFFBBF24),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.sp
                                    )

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(
                                                if (isSchoolIdFocused) Color(0xFF17203F) else Color(
                                                    0xFF0F172A
                                                ),
                                                RoundedCornerShape(8.dp)
                                            )
                                            .border(
                                                1.5.dp,
                                                when {
                                                    isSchoolIdFocused -> Color(0xFFFBBF24)
                                                    isSchoolIdHovered -> Color(0xFFFBBF24).copy(
                                                        alpha = 0.7f
                                                    )

                                                    else -> Color(0xFF334155)
                                                },
                                                RoundedCornerShape(8.dp)
                                            )
                                            .pointerInput(Unit) {
                                                awaitPointerEventScope {
                                                    while (true) {
                                                        val event = awaitPointerEvent()
                                                        when (event.type) {
                                                            PointerEventType.Enter -> isSchoolIdHovered =
                                                                true

                                                            PointerEventType.Exit -> isSchoolIdHovered =
                                                                false
                                                        }
                                                    }
                                                }
                                            }
                                            .clickable { schoolIdFocusRequester.requestFocus() }
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        IdCardIcon(
                                            tint = if (isSchoolIdFocused) Color(0xFFFBBF24) else Color(
                                                0xFF94A3B8
                                            )
                                        )
                                        OutlinedTextField(
                                            value = schoolIdQuery,
                                            onValueChange = {
                                                if (it.length <= 13) {
                                                    schoolIdQuery = it
                                                    searchType = "schoolId"
                                                    if (it.isBlank()) {
                                                        executedQuery = ""
                                                        schoolList.clear()
                                                    } else {
                                                        udiseQuery = ""
                                                    }
                                                }
                                            },
                                            placeholder = {
                                                Text(
                                                    "Enter School id here",
                                                    color = Color(0xFF475569)
                                                )
                                            },
                                            singleLine = true,
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = Color.Transparent,
                                                unfocusedBorderColor = Color.Transparent,
                                                disabledBorderColor = Color.Transparent,
                                                focusedTextColor = Color.White,
                                                unfocusedTextColor = Color.White,
                                                cursorColor = Color.White
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .focusRequester(schoolIdFocusRequester)
                                                .onFocusChanged { isSchoolIdFocused = it.isFocused }
                                        )

                                        Button(
                                            onClick = {
                                                val query = schoolIdQuery
                                                executedQuery = query
                                                searchType = "schoolId"
                                                schoolList.clear()
                                                viewModel.searchSchoolById(
                                                    schoolId = query,
                                                    onSuccess = { schools ->
                                                        schoolList.clear()
                                                        schoolList.addAll(schools)
                                                    },
                                                    onError = { err ->
                                                        schoolList.clear()
                                                    }
                                                )
                                            },
                                            enabled = schoolIdQuery.isNotBlank() && schoolIdQuery.length <= 13,
                                            shape = RoundedCornerShape(6.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Color(0xFFFBBF24),
                                                disabledContainerColor = Color(0xFF1E293B),
                                                disabledContentColor = Color(0xFF475569)
                                            ),
                                            contentPadding = PaddingValues(
                                                horizontal = 16.dp,
                                                vertical = 8.dp
                                            )
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                SearchIcon(
                                                    tint = if (schoolIdQuery.isNotBlank()) Color(
                                                        0xFF0B112B
                                                    ) else Color(0xFF475569),
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(
                                                    text = "Search",
                                                    color = if (schoolIdQuery.isNotBlank()) Color(
                                                        0xFF0B112B
                                                    ) else Color(0xFF475569),
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }

                                    Text(
                                        text = "${schoolIdQuery.length}/13 characters",
                                        color = Color(0xFF64748B),
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }

                // Conditional Section: Results state vs Initial state
                if (isSearchActive) {
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(4.dp)
                                        .height(24.dp)
                                        .background(Color(0xFFFBBF24), RoundedCornerShape(2.dp))
                                )
                                Column {
                                    Text(
                                        text = "${filteredSchools.size} schools found",
                                        color = Color.White,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (searchType == "schoolId") "School ID: $executedQuery" else "UDISE code: $executedQuery",
                                        color = Color(0xFF94A3B8),
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }

                    items(filteredSchools) { school ->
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
                                                PointerEventType.Enter -> isCardHovered = true
                                                PointerEventType.Exit -> isCardHovered = false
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
                                            Column(
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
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
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            // State
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                                            )
                                            {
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
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                                            )
                                            {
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
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        // Edit Button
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
                    }
                } else {
                    // Initial State: Discover Schools Across India Card
                    item {
                        var isDiscoverCardHovered by remember { mutableStateOf(false) }
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF131C38)),
                            border = BorderStroke(
                                1.dp,
                                if (isDiscoverCardHovered) Color(0xFFFBBF24) else Color(0xFF1E293B)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .pointerInput(Unit) {
                                    awaitPointerEventScope {
                                        while (true) {
                                            val event = awaitPointerEvent()
                                            when (event.type) {
                                                PointerEventType.Enter -> isDiscoverCardHovered =
                                                    true

                                                PointerEventType.Exit -> isDiscoverCardHovered =
                                                    false
                                            }
                                        }
                                    }
                                }
                        ) {
                            Column(
                                modifier = Modifier.padding(32.dp),
                                verticalArrangement = Arrangement.spacedBy(32.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(32.dp)
                                ) {
                                    // Left Animated Illustration Graphic
                                    Box(
                                        modifier = Modifier.size(180.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Image(
                                            painter = painterResource(Res.drawable.school_orbit_animated),
                                            contentDescription = "Discover School Illustration",
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Fit
                                        )
                                    }

                                    // Right Description
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(12.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = "Discover schools across India",
                                            color = Color.White,
                                            fontSize = 24.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Every school has a unique UDISE code and School ID. Search with either one to see its state, district, and block.",
                                            color = Color(0xFF94A3B8),
                                            fontSize = 15.sp,
                                            lineHeight = 22.sp
                                        )
                                    }
                                }

                                // 3 Step Cards with Hover Effects
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    StepCard(
                                        stepNumber = "STEP 1",
                                        title = "Enter a code",
                                        subtitle = "UDISE or School ID",
                                        icon = { HashIcon(tint = Color(0xFF0B112B)) },
                                        modifier = Modifier.weight(1f)
                                    )
                                    StepCard(
                                        stepNumber = "STEP 2",
                                        title = "Search",
                                        subtitle = "Press Enter or tap Search",
                                        icon = { SearchIcon(tint = Color(0xFF0B112B)) },
                                        modifier = Modifier.weight(1f)
                                    )
                                    StepCard(
                                        stepNumber = "STEP 3",
                                        title = "Manage results",
                                        subtitle = "View details or delete",
                                        icon = { SchoolIcon(tint = Color(0xFF0B112B)) },
                                        modifier = Modifier.weight(1f)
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
fun StepCard(
    stepNumber: String,
    title: String,
    subtitle: String,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    var isHovered by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isHovered) Color(0xFF1E293B) else Color(0xFF0F172A)
        ),
        border = BorderStroke(1.dp, if (isHovered) Color(0xFFFBBF24) else Color(0xFF1E293B)),
        modifier = modifier
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        when (event.type) {
                            PointerEventType.Enter -> isHovered = true
                            PointerEventType.Exit -> isHovered = false
                        }
                    }
                }
            }
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0xFFFBBF24),
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    icon()
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stepNumber,
                    color = Color(0xFFFBBF24),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(text = subtitle, color = Color(0xFF64748B), fontSize = 12.sp)
            }
        }
    }
}

// Icon Helpers & Canvas Drawing Functions
@Composable
fun SchoolIcon(modifier: Modifier = Modifier, tint: Color = Color.White) {
    Canvas(modifier = modifier.size(24.dp)) {
        val path = Path().apply {
            moveTo(size.width * 0.5f, size.height * 0.15f)
            lineTo(size.width * 0.95f, size.height * 0.35f)
            lineTo(size.width * 0.5f, size.height * 0.55f)
            lineTo(size.width * 0.05f, size.height * 0.35f)
            close()
        }
        drawPath(path = path, color = tint)

        val base = Path().apply {
            moveTo(size.width * 0.2f, size.height * 0.45f)
            lineTo(size.width * 0.2f, size.height * 0.7f)
            quadraticTo(
                size.width * 0.5f,
                size.height * 0.85f,
                size.width * 0.8f,
                size.height * 0.7f
            )
            lineTo(size.width * 0.8f, size.height * 0.45f)
        }
        drawPath(
            path = base,
            color = tint,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

@Composable
fun LogoutIcon(modifier: Modifier = Modifier, tint: Color = Color.White) {
    Canvas(modifier = modifier.size(18.dp)) {
        drawRect(
            color = tint,
            topLeft = Offset(size.width * 0.1f, size.height * 0.2f),
            size = androidx.compose.ui.geometry.Size(size.width * 0.4f, size.height * 0.6f),
            style = Stroke(width = 2.dp.toPx())
        )
        drawLine(
            color = tint,
            start = Offset(size.width * 0.4f, size.height * 0.5f),
            end = Offset(size.width * 0.9f, size.height * 0.5f),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(size.width * 0.7f, size.height * 0.25f),
            end = Offset(size.width * 0.9f, size.height * 0.5f),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(size.width * 0.7f, size.height * 0.75f),
            end = Offset(size.width * 0.9f, size.height * 0.5f),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun PlusIcon(modifier: Modifier = Modifier, tint: Color = Color.White) {
    Canvas(modifier = modifier.size(16.dp)) {
        drawLine(
            color = tint,
            start = Offset(size.width * 0.5f, size.height * 0.1f),
            end = Offset(size.width * 0.5f, size.height * 0.9f),
            strokeWidth = 2.5.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(size.width * 0.1f, size.height * 0.5f),
            end = Offset(size.width * 0.9f, size.height * 0.5f),
            strokeWidth = 2.5.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun UserIcon(modifier: Modifier = Modifier, tint: Color = Color.White) {
    Canvas(modifier = modifier.size(16.dp)) {
        drawCircle(
            color = tint,
            radius = size.width * 0.25f,
            center = Offset(size.width * 0.5f, size.height * 0.35f)
        )
        val path = Path().apply {
            moveTo(size.width * 0.1f, size.height * 0.85f)
            quadraticTo(
                size.width * 0.5f,
                size.height * 0.55f,
                size.width * 0.9f,
                size.height * 0.85f
            )
        }
        drawPath(
            path = path,
            color = tint,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

@Composable
fun HashIcon(modifier: Modifier = Modifier, tint: Color = Color.White) {
    Canvas(modifier = modifier.size(18.dp)) {
        drawLine(
            color = tint,
            start = Offset(size.width * 0.3f, size.height * 0.1f),
            end = Offset(size.width * 0.3f, size.height * 0.9f),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(size.width * 0.7f, size.height * 0.1f),
            end = Offset(size.width * 0.7f, size.height * 0.9f),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(size.width * 0.1f, size.height * 0.35f),
            end = Offset(size.width * 0.9f, size.height * 0.35f),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(size.width * 0.1f, size.height * 0.65f),
            end = Offset(size.width * 0.9f, size.height * 0.65f),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun IdCardIcon(modifier: Modifier = Modifier, tint: Color = Color.White) {
    Canvas(modifier = modifier.size(18.dp)) {
        drawRect(
            color = tint,
            topLeft = Offset(size.width * 0.1f, size.height * 0.2f),
            size = androidx.compose.ui.geometry.Size(size.width * 0.8f, size.height * 0.6f),
            style = Stroke(width = 2.dp.toPx())
        )
        drawCircle(
            color = tint,
            radius = size.width * 0.15f,
            center = Offset(size.width * 0.35f, size.height * 0.5f)
        )
        drawLine(
            color = tint,
            start = Offset(size.width * 0.55f, size.height * 0.4f),
            end = Offset(size.width * 0.75f, size.height * 0.4f),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(size.width * 0.55f, size.height * 0.6f),
            end = Offset(size.width * 0.7f, size.height * 0.6f),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun SearchIcon(modifier: Modifier = Modifier, tint: Color = Color.White) {
    Canvas(modifier = modifier.size(18.dp)) {
        drawCircle(
            color = tint,
            radius = size.width * 0.32f,
            center = Offset(size.width * 0.4f, size.height * 0.4f),
            style = Stroke(width = 2.dp.toPx())
        )
        drawLine(
            color = tint,
            start = Offset(size.width * 0.62f, size.height * 0.62f),
            end = Offset(size.width * 0.85f, size.height * 0.85f),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun MapIcon(modifier: Modifier = Modifier, tint: Color = Color.White) {
    Canvas(modifier = modifier.size(18.dp)) {
        val path = Path().apply {
            moveTo(size.width * 0.1f, size.height * 0.3f)
            lineTo(size.width * 0.35f, size.height * 0.2f)
            lineTo(size.width * 0.65f, size.height * 0.3f)
            lineTo(size.width * 0.9f, size.height * 0.2f)
            lineTo(size.width * 0.9f, size.height * 0.7f)
            lineTo(size.width * 0.65f, size.height * 0.8f)
            lineTo(size.width * 0.35f, size.height * 0.7f)
            lineTo(size.width * 0.1f, size.height * 0.8f)
            close()
        }
        drawPath(path = path, color = tint, style = Stroke(width = 2.dp.toPx()))
    }
}

@Composable
fun LocationPinIcon(modifier: Modifier = Modifier, tint: Color = Color.White) {
    Canvas(modifier = modifier.size(18.dp)) {
        drawCircle(
            color = tint,
            radius = size.width * 0.25f,
            center = Offset(size.width * 0.5f, size.height * 0.4f),
            style = Stroke(width = 2.dp.toPx())
        )
        val path = Path().apply {
            moveTo(size.width * 0.5f, size.height * 0.65f)
            lineTo(size.width * 0.5f, size.height * 0.85f)
        }
        drawPath(
            path = path,
            color = tint,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

@Composable
fun BuildingIcon(modifier: Modifier = Modifier, tint: Color = Color.White) {
    Canvas(modifier = modifier.size(18.dp)) {
        drawRect(
            color = tint,
            topLeft = Offset(size.width * 0.25f, size.height * 0.3f),
            size = androidx.compose.ui.geometry.Size(size.width * 0.5f, size.height * 0.6f),
            style = Stroke(width = 2.dp.toPx())
        )
        val roof = Path().apply {
            moveTo(size.width * 0.15f, size.height * 0.3f)
            lineTo(size.width * 0.5f, size.height * 0.1f)
            lineTo(size.width * 0.85f, size.height * 0.3f)
            close()
        }
        drawPath(path = roof, color = tint, style = Stroke(width = 2.dp.toPx()))
    }
}

@Composable
fun ListIcon(
    modifier: Modifier = Modifier,
    tint: Color = Color.White
) {
    Canvas(modifier = modifier.size(18.dp)) {

        val strokeWidth = 2.dp.toPx()

        // Three horizontal lines
        for (i in 0..2) {
            val y = size.height * (0.25f + i * 0.25f)

            drawCircle(
                color = tint,
                radius = 1.5.dp.toPx(),
                center = Offset(size.width * 0.15f, y)
            )

            drawLine(
                color = tint,
                start = Offset(size.width * 0.35f, y),
                end = Offset(size.width * 0.9f, y),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
fun ChevronRightIcon(
    modifier: Modifier = Modifier,
    tint: Color = Color.White
) {
    Canvas(modifier = modifier.size(18.dp)) {
        val chevron = Path().apply {
            moveTo(size.width * 0.35f, size.height * 0.15f)
            lineTo(size.width * 0.65f, size.height * 0.5f)
            lineTo(size.width * 0.35f, size.height * 0.85f)
        }

        drawPath(
            path = chevron,
            color = tint,
            style = Stroke(
                width = 2.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }
}

@Composable
fun CreateSchoolDialog(
    onDismiss: () -> Unit,
    onCreateSingle: () -> Unit,
    onCreateBulk: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(20.dp),
        containerColor = Color.White,
        title = {
            Text(
                text = "Create School",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A)
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Choose how you want to create schools.",
                    fontSize = 14.sp,
                    color = Color(0xFF64748B)
                )

                // Single School
                CreateSchoolOption(
                    title = "Create Single School",
                    description = "Add one school by entering its details.",
                    icon = {
                        AddBusinessIcon(
                            modifier = Modifier.size(22.dp),
                            tint = Color(0xFFD97706)
                        )
                    },
                    onClick = onCreateSingle
                )

                // Bulk Schools
                CreateSchoolOption(
                    title = "Create Bulk Schools",
                    description = "Upload a file to add multiple schools.",
                    icon = {
                        UploadIcon(
                            modifier = Modifier.size(22.dp),
                            tint = Color(0xFFD97706)
                        )
                    },
                    onClick = onCreateBulk
                )
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun CreateSchoolOption(
    title: String,
    description: String,
    icon: @Composable () -> Unit,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFFF8FAFC),
        border = BorderStroke(
            1.dp,
            Color(0xFFE2E8F0)
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                modifier = Modifier.size(44.dp),
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFFFEF3C7)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(44.dp)) {
                    icon()
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF0F172A)
                )

                Text(
                    text = description,
                    fontSize = 12.sp,
                    color = Color(0xFF64748B)
                )
            }

            ChevronRightIcon(
                modifier = Modifier.size(18.dp),
                tint = Color(0xFF94A3B8)
            )
        }
    }
}

@Composable
fun UploadIcon(
    modifier: Modifier = Modifier,
    tint: Color = Color.White
) {
    Canvas(modifier = modifier.size(18.dp)) {

        val strokeWidth = 2.dp.toPx()

        // Upload arrow
        val arrow = Path().apply {
            moveTo(size.width * 0.5f, size.height * 0.65f)
            lineTo(size.width * 0.5f, size.height * 0.15f)

            moveTo(size.width * 0.25f, size.height * 0.4f)
            lineTo(size.width * 0.5f, size.height * 0.15f)
            lineTo(size.width * 0.75f, size.height * 0.4f)
        }

        drawPath(
            path = arrow,
            color = tint,
            style = Stroke(
                width = strokeWidth,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )

        // Upload tray
        val tray = Path().apply {
            moveTo(size.width * 0.15f, size.height * 0.6f)
            lineTo(size.width * 0.15f, size.height * 0.85f)
            lineTo(size.width * 0.85f, size.height * 0.85f)
            lineTo(size.width * 0.85f, size.height * 0.6f)
        }

        drawPath(
            path = tray,
            color = tint,
            style = Stroke(
                width = strokeWidth,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }
}

@Composable
fun AddBusinessIcon(
    modifier: Modifier = Modifier,
    tint: Color = Color.White
) {
    Canvas(modifier = modifier.size(18.dp)) {

        val strokeWidth = 2.dp.toPx()

        // Building structure
        drawRect(
            color = tint,
            topLeft = Offset(
                size.width * 0.15f,
                size.height * 0.25f
            ),
            size = androidx.compose.ui.geometry.Size(
                size.width * 0.7f,
                size.height * 0.65f
            ),
            style = Stroke(width = strokeWidth)
        )

        // Building roof
        val roof = Path().apply {
            moveTo(size.width * 0.1f, size.height * 0.25f)
            lineTo(size.width * 0.5f, size.height * 0.05f)
            lineTo(size.width * 0.9f, size.height * 0.25f)
        }

        drawPath(
            path = roof,
            color = tint,
            style = Stroke(
                width = strokeWidth,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )

        // Plus sign
        drawLine(
            color = tint,
            start = Offset(size.width * 0.5f, size.height * 0.4f),
            end = Offset(size.width * 0.5f, size.height * 0.7f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )

        drawLine(
            color = tint,
            start = Offset(size.width * 0.35f, size.height * 0.55f),
            end = Offset(size.width * 0.65f, size.height * 0.55f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
    }
}