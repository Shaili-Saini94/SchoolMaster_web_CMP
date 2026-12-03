package com.schoolmaster.dashboard.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.schoolmaster.auth.presentation.LoginViewModel

data class WorkspaceUser(
    val id: String,
    val name: String,
    val email: String,
    val role: UserRole,
    val addedDate: String,
    val avatarColor: Color
)

enum class UserRole(val title: String) {
    Admin("Admin"),
    Editor("Editor"),
    Viewer("Viewer")
}

@Composable
fun DashboardScreen(
    viewModel: LoginViewModel,
    userEmail: String = "admin@example.com",
    // Callback invoked when the "Add School" button is clicked; App.kt routes to CreateSchoolScreen.
    onAddSchool: () -> Unit,
    onUpdateSchool: () -> Unit,
    onLogout: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All users") }
    var sortByNewest by remember { mutableStateOf(true) }
    var isGridView by remember { mutableStateOf(false) }
    var showAddUserDialog by remember { mutableStateOf(false) }

    val initialUsers = remember {
        mutableStateListOf(
            WorkspaceUser(
                "1",
                "Kenji Watanabe",
                "kenji.w@example.com",
                UserRole.Viewer,
                "22 Nov 2026",
                Color(0xFF64748B)
            ),
            WorkspaceUser(
                "2",
                "Sofia Martins",
                "sofia.martins@example.com",
                UserRole.Editor,
                "15 Nov 2026",
                Color(0xFF3B82F6)
            ),
            WorkspaceUser(
                "3",
                "Daniel Brooks",
                "daniel.brooks@example.com",
                UserRole.Viewer,
                "03 Nov 2026",
                Color(0xFF10B981)
            ),
            WorkspaceUser(
                "4",
                "Meera Iyer",
                "meera.iyer@example.com",
                UserRole.Editor,
                "28 Oct 2026",
                Color(0xFFEC4899)
            ),
            WorkspaceUser(
                "5",
                "Aarav Sharma",
                "aarav.sharma@example.com",
                UserRole.Admin,
                "12 Oct 2026",
                Color(0xFFD97706)
            )
        )
    }

    val filteredUsers = initialUsers.filter { user ->
        val matchesSearch = user.name.contains(searchQuery, ignoreCase = true) ||
                user.email.contains(searchQuery, ignoreCase = true)
        val matchesFilter = when (selectedFilter) {
            "Admins" -> user.role == UserRole.Admin
            "Editors" -> user.role == UserRole.Editor
            "Viewers" -> user.role == UserRole.Viewer
            else -> true
        }
        matchesSearch && matchesFilter
    }.sortedWith(
        if (sortByNewest) {
            compareByDescending { it.id }
        } else {
            compareBy { it.name }
        }
    )

    val allCount = initialUsers.size
    val adminCount = initialUsers.count { it.role == UserRole.Admin }
    val editorCount = initialUsers.count { it.role == UserRole.Editor }
    val viewerCount = initialUsers.count { it.role == UserRole.Viewer }

    Scaffold(
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF101942))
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
        },
        containerColor = Color(0xFFF8FAFC)
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 32.dp, vertical = 24.dp)
        ) {
            // Title & Add User button row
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

                /* Button(
                     onClick = { showAddUserDialog = true },
                     shape = RoundedCornerShape(8.dp),
                     colors = ButtonDefaults.buttonColors(
                         containerColor = Color(0xFF101942),
                         contentColor = Color.White
                     ),
                     contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                 ) {
                     PlusIcon(tint = Color.White)
                     Spacer(modifier = Modifier.width(8.dp))
                     Text(text = "Add user", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                 }*/

                Button(
                    // Trigger navigation; App.kt handles switching to CreateSchoolScreen.
                    onClick = onAddSchool,
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF101942),
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    PlusIcon(tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Add School", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Stat Cards Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                StatCard(
                    title = "All users",
                    count = allCount,
                    isSelected = selectedFilter == "All users",
                    iconContent = { GroupIcon(tint = Color(0xFF101942)) },
                    modifier = Modifier.weight(1f),
                    onClick = { selectedFilter = "All users" }
                )
                StatCard(
                    title = "Admins",
                    count = adminCount,
                    isSelected = selectedFilter == "Admins",
                    iconContent = { ShieldIcon(tint = Color(0xFF101942)) },
                    modifier = Modifier.weight(1f),
                    onClick = { selectedFilter = "Admins" }
                )
                StatCard(
                    title = "Editors",
                    count = editorCount,
                    isSelected = selectedFilter == "Editors",
                    iconContent = { PencilIcon(tint = Color(0xFF101942)) },
                    modifier = Modifier.weight(1f),
                    onClick = { selectedFilter = "Editors" }
                )
                StatCard(
                    title = "Viewers",
                    count = viewerCount,
                    isSelected = selectedFilter == "Viewers",
                    iconContent = { EyeIcon(tint = Color(0xFF101942)) },
                    modifier = Modifier.weight(1f),
                    onClick = { selectedFilter = "Viewers" }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Search and Controls Bar
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = Color.White,
                shadowElevation = 1.dp,
                border = BorderStroke(1.dp, Color(0xFFE2E8F0))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Search field
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = {
                                Text(
                                    "Search by name or email",
                                    color = Color(0xFF94A3B8),
                                    fontSize = 13.sp
                                )
                            },
                            leadingIcon = { SearchIcon(tint = Color(0xFF94A3B8)) },
                            singleLine = true,
                            modifier = Modifier.width(320.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF101942),
                                unfocusedBorderColor = Color(0xFFCBD5E1)
                            )
                        )

                        // Right Controls: count & sort & view mode
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "${filteredUsers.size} of ${initialUsers.size} shown",
                                fontSize = 13.sp,
                                color = Color(0xFF64748B)
                            )

                            FilterChip(
                                selected = sortByNewest,
                                onClick = { sortByNewest = true },
                                label = { Text("Newest", fontSize = 13.sp) }
                            )
                            FilterChip(
                                selected = !sortByNewest,
                                onClick = { sortByNewest = false },
                                label = { Text("Name A-Z", fontSize = 13.sp) }
                            )

                            IconButton(onClick = { isGridView = false }) {
                                MenuIcon(
                                    tint = if (!isGridView) Color(0xFF101942) else Color(
                                        0xFF94A3B8
                                    )
                                )
                            }
                            IconButton(onClick = { isGridView = true }) {
                                GridIcon(
                                    tint = if (isGridView) Color(0xFF101942) else Color(
                                        0xFF94A3B8
                                    )
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Table Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF8FAFC), RoundedCornerShape(6.dp))
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "USER",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF64748B),
                            modifier = Modifier.weight(2f)
                        )
                        Text(
                            "ROLE",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF64748B),
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            "ADDED",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF64748B),
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            "ACTIONS",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF64748B),
                            modifier = Modifier.width(90.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // User List
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().height(320.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(items = filteredUsers, key = { it.id }) { user ->
                            UserRowItem(
                                user = user,
                                onEdit = { onUpdateSchool() },
                                onDelete = { initialUsers.remove(user) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddUserDialog) {
        AddUserDialog(
            onDismiss = { showAddUserDialog = false },
            onAdd = { name, email, role ->
                val newId = (initialUsers.size + 1).toString()
                initialUsers.add(
                    WorkspaceUser(
                        id = newId,
                        name = name,
                        email = email,
                        role = role,
                        addedDate = "Today",
                        avatarColor = Color(0xFF3B82F6)
                    )
                )
                showAddUserDialog = false
            }
        )
    }
}

@Composable
fun StatCard(
    title: String,
    count: Int,
    isSelected: Boolean,
    iconContent: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .clickable(onClick = onClick)
            .height(90.dp),
        shape = RoundedCornerShape(12.dp),
        color = Color.White,
        border = BorderStroke(
            if (isSelected) 2.dp else 1.dp,
            if (isSelected) Color(0xFF101942) else Color(0xFFE2E8F0)
        ),
        shadowElevation = if (isSelected) 2.dp else 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    fontSize = 13.sp,
                    color = Color(0xFF64748B),
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = count.toString(),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A)
                )
            }
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0xFFF1F5F9),
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    iconContent()
                }
            }
        }
    }
}

@Composable
fun UserRowItem(
    user: WorkspaceUser,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(2f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = user.avatarColor,
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = user.name.take(1).uppercase(),
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Column {
                Text(
                    text = user.name,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A)
                )
                Text(
                    text = user.email,
                    fontSize = 12.sp,
                    color = Color(0xFF64748B)
                )
            }
        }

        Box(modifier = Modifier.weight(1f)) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = when (user.role) {
                    UserRole.Admin -> Color(0xFF0F172A)
                    UserRole.Editor -> Color(0xFFDBEAFE)
                    UserRole.Viewer -> Color(0xFFF1F5F9)
                }
            ) {
                Text(
                    text = user.role.title,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = when (user.role) {
                        UserRole.Admin -> Color.White
                        UserRole.Editor -> Color(0xFF1D4ED8)
                        UserRole.Viewer -> Color(0xFF475569)
                    }
                )
            }
        }

        Text(
            text = user.addedDate,
            fontSize = 13.sp,
            color = Color(0xFF64748B),
            modifier = Modifier.weight(1f)
        )

        Box(modifier = Modifier.width(90.dp), contentAlignment = Alignment.CenterStart) {
            OutlinedButton(
                onClick = onEdit,
                shape = RoundedCornerShape(6.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color(0xFF1B72F6)
                ),
                border = BorderStroke(1.dp, Color(0xFF4581F6))
            ) {
                EditIcon(tint = Color(0xFF1B72F6))
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = "Edit", fontSize = 12.sp)
            }
        }

        Box(modifier = Modifier.width(90.dp), contentAlignment = Alignment.CenterStart) {
            OutlinedButton(
                onClick = onDelete,
                shape = RoundedCornerShape(6.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color(0xFFEF4444)
                ),
                border = BorderStroke(1.dp, Color(0xFFFCA5A5))
            ) {
                TrashIcon(tint = Color(0xFFEF4444))
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = "Delete", fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun AddUserDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String, UserRole) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf(UserRole.Viewer) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add new user") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Address") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "Role",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF334155)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    UserRole.entries.forEach { role ->
                        FilterChip(
                            selected = selectedRole == role,
                            onClick = { selectedRole = role },
                            label = { Text(role.title) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank() && email.isNotBlank()) {
                        onAdd(name, email, selectedRole)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF101942))
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

// Custom Canvas Icons
@Composable
fun SchoolIcon(modifier: Modifier = Modifier, tint: Color = Color.White) {
    Box(modifier = modifier.size(20.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(16.dp)) {
            val path = Path().apply {
                moveTo(size.width * 0.5f, size.height * 0.1f)
                lineTo(size.width * 0.95f, size.height * 0.35f)
                lineTo(size.width * 0.5f, size.height * 0.6f)
                lineTo(size.width * 0.05f, size.height * 0.35f)
                close()
            }
            drawPath(path = path, color = tint)
            val strokeWidth = 2f.dp.toPx()
            drawLine(
                tint,
                Offset(size.width * 0.3f, size.height * 0.48f),
                Offset(size.width * 0.3f, size.height * 0.8f),
                strokeWidth,
                StrokeCap.Round
            )
            drawLine(
                tint,
                Offset(size.width * 0.7f, size.height * 0.48f),
                Offset(size.width * 0.7f, size.height * 0.8f),
                strokeWidth,
                StrokeCap.Round
            )
        }
    }
}

@Composable
fun LogoutIcon(modifier: Modifier = Modifier, tint: Color = Color.White) {
    Box(modifier = modifier.size(16.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(14.dp)) {
            val strokeWidth = 2f.dp.toPx()
            drawArc(
                tint,
                startAngle = 90f,
                sweepAngle = 180f,
                useCenter = false,
                style = Stroke(width = strokeWidth)
            )
            drawLine(
                tint,
                Offset(size.width * 0.5f, size.height * 0.5f),
                Offset(size.width, size.height * 0.5f),
                strokeWidth,
                StrokeCap.Round
            )
            drawLine(
                tint,
                Offset(size.width * 0.75f, size.height * 0.25f),
                Offset(size.width, size.height * 0.5f),
                strokeWidth,
                StrokeCap.Round
            )
            drawLine(
                tint,
                Offset(size.width * 0.75f, size.height * 0.75f),
                Offset(size.width, size.height * 0.5f),
                strokeWidth,
                StrokeCap.Round
            )
        }
    }
}

@Composable
fun PlusIcon(modifier: Modifier = Modifier, tint: Color = Color.White) {
    Box(modifier = modifier.size(18.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(14.dp)) {
            val strokeWidth = 2.5f.dp.toPx()
            drawLine(
                tint,
                Offset(size.width * 0.15f, size.height * 0.5f),
                Offset(size.width * 0.85f, size.height * 0.5f),
                strokeWidth,
                StrokeCap.Round
            )
            drawLine(
                tint,
                Offset(size.width * 0.5f, size.height * 0.15f),
                Offset(size.width * 0.5f, size.height * 0.85f),
                strokeWidth,
                StrokeCap.Round
            )
        }
    }
}

@Composable
fun GroupIcon(modifier: Modifier = Modifier, tint: Color = Color.Black) {
    Box(modifier = modifier.size(20.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(16.dp)) {
            drawCircle(tint, radius = 4f, center = Offset(size.width * 0.5f, size.height * 0.3f))
            val path = Path().apply {
                moveTo(size.width * 0.15f, size.height * 0.85f)
                quadraticTo(
                    size.width * 0.15f,
                    size.height * 0.55f,
                    size.width * 0.5f,
                    size.height * 0.55f
                )
                quadraticTo(
                    size.width * 0.85f,
                    size.height * 0.55f,
                    size.width * 0.85f,
                    size.height * 0.85f
                )
            }
            drawPath(
                path = path,
                color = tint,
                style = Stroke(width = 2f.dp.toPx(), cap = StrokeCap.Round)
            )
        }
    }
}

@Composable
fun ShieldIcon(modifier: Modifier = Modifier, tint: Color = Color.Black) {
    Box(modifier = modifier.size(20.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(16.dp)) {
            val path = Path().apply {
                moveTo(size.width * 0.5f, size.height * 0.1f)
                lineTo(size.width * 0.9f, size.height * 0.25f)
                lineTo(size.width * 0.9f, size.height * 0.6f)
                quadraticTo(
                    size.width * 0.9f,
                    size.height * 0.9f,
                    size.width * 0.5f,
                    size.height * 0.95f
                )
                quadraticTo(
                    size.width * 0.1f,
                    size.height * 0.9f,
                    size.width * 0.1f,
                    size.height * 0.6f
                )
                lineTo(size.width * 0.1f, size.height * 0.25f)
                close()
            }
            drawPath(path = path, color = tint, style = Stroke(width = 2f.dp.toPx()))
        }
    }
}

@Composable
fun PencilIcon(modifier: Modifier = Modifier, tint: Color = Color.Black) {
    Box(modifier = modifier.size(20.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(14.dp)) {
            val strokeWidth = 2f.dp.toPx()
            drawLine(
                tint,
                Offset(size.width * 0.2f, size.height * 0.8f),
                Offset(size.width * 0.8f, size.height * 0.2f),
                strokeWidth,
                StrokeCap.Round
            )
            drawLine(
                tint,
                Offset(size.width * 0.1f, size.height * 0.9f),
                Offset(size.width * 0.3f, size.height * 0.7f),
                strokeWidth,
                StrokeCap.Round
            )
        }
    }
}

@Composable
fun EyeIcon(modifier: Modifier = Modifier, tint: Color = Color.Black) {
    Box(modifier = modifier.size(20.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(16.dp)) {
            val strokeWidth = 2f.dp.toPx()
            drawArc(
                tint,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokeWidth)
            )
            drawCircle(tint, radius = 3f, center = center)
        }
    }
}

@Composable
fun SearchIcon(modifier: Modifier = Modifier, tint: Color = Color.Black) {
    Box(modifier = modifier.size(20.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(14.dp)) {
            val strokeWidth = 2f.dp.toPx()
            drawCircle(
                tint,
                radius = size.width * 0.35f,
                center = Offset(size.width * 0.4f, size.height * 0.4f),
                style = Stroke(width = strokeWidth)
            )
            drawLine(
                tint,
                Offset(size.width * 0.65f, size.height * 0.65f),
                Offset(size.width * 0.95f, size.height * 0.95f),
                strokeWidth,
                StrokeCap.Round
            )
        }
    }
}

@Composable
fun MenuIcon(modifier: Modifier = Modifier, tint: Color = Color.Black) {
    Box(modifier = modifier.size(24.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(16.dp)) {
            val strokeWidth = 2f.dp.toPx()
            drawLine(
                tint,
                Offset(0f, size.height * 0.2f),
                Offset(size.width, size.height * 0.2f),
                strokeWidth,
                StrokeCap.Round
            )
            drawLine(
                tint,
                Offset(0f, size.height * 0.5f),
                Offset(size.width, size.height * 0.5f),
                strokeWidth,
                StrokeCap.Round
            )
            drawLine(
                tint,
                Offset(0f, size.height * 0.8f),
                Offset(size.width, size.height * 0.8f),
                strokeWidth,
                StrokeCap.Round
            )
        }
    }
}

@Composable
fun GridIcon(modifier: Modifier = Modifier, tint: Color = Color.Black) {
    Box(modifier = modifier.size(24.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(16.dp)) {
            val sizeBox = size.width * 0.4f
            drawRect(
                tint,
                topLeft = Offset(0f, 0f),
                size = androidx.compose.ui.geometry.Size(sizeBox, sizeBox)
            )
            drawRect(
                tint,
                topLeft = Offset(sizeBox * 1.5f, 0f),
                size = androidx.compose.ui.geometry.Size(sizeBox, sizeBox)
            )
            drawRect(
                tint,
                topLeft = Offset(0f, sizeBox * 1.5f),
                size = androidx.compose.ui.geometry.Size(sizeBox, sizeBox)
            )
            drawRect(
                tint,
                topLeft = Offset(sizeBox * 1.5f, sizeBox * 1.5f),
                size = androidx.compose.ui.geometry.Size(sizeBox, sizeBox)
            )
        }
    }
}

@Composable
fun TrashIcon(modifier: Modifier = Modifier, tint: Color = Color.Red) {
    Box(modifier = modifier.size(16.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(12.dp)) {
            val strokeWidth = 1.8f.dp.toPx()
            drawLine(
                tint,
                Offset(size.width * 0.2f, size.height * 0.3f),
                Offset(size.width * 0.8f, size.height * 0.3f),
                strokeWidth,
                StrokeCap.Round
            )
            drawLine(
                tint,
                Offset(size.width * 0.4f, size.height * 0.1f),
                Offset(size.width * 0.6f, size.height * 0.1f),
                strokeWidth,
                StrokeCap.Round
            )
            drawRect(
                tint,
                topLeft = Offset(size.width * 0.3f, size.height * 0.4f),
                size = androidx.compose.ui.geometry.Size(size.width * 0.4f, size.height * 0.5f),
                style = Stroke(width = strokeWidth)
            )
        }
    }
}

@Composable
fun EditIcon(
    modifier: Modifier = Modifier,
    tint: Color = Color(0xFF101942)
) {
    Box(
        modifier = modifier.size(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(14.dp)) {
            val strokeWidth = 1.6f.dp.toPx()

            // Document / square outline
            drawRoundRect(
                color = tint,
                topLeft = Offset(
                    size.width * 0.12f,
                    size.height * 0.12f
                ),
                size = androidx.compose.ui.geometry.Size(
                    size.width * 0.62f,
                    size.height * 0.76f
                ),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.dp.toPx()),
                style = Stroke(width = strokeWidth)
            )

            // Edit symbol overlapping the square
            drawLine(
                color = tint,
                start = Offset(size.width * 0.42f, size.height * 0.66f),
                end = Offset(size.width * 0.85f, size.height * 0.23f),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )

            // Edit tip
            drawLine(
                color = tint,
                start = Offset(size.width * 0.42f, size.height * 0.66f),
                end = Offset(size.width * 0.38f, size.height * 0.79f),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
        }
    }
}
