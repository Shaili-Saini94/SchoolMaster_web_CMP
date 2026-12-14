package com.schoolmaster.dashboard.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.Black
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.schoolmaster.auth.presentation.FilterSchoolUiEvent
import com.schoolmaster.auth.presentation.LoginViewModel

@Composable
fun CreateBulkSchoolScreen(
    viewModel: LoginViewModel,
    userEmail: String = "admin@example.com",
    onBackDashboard: () -> Unit,
    onLogout: () -> Unit,
    onCreateSchoolSuccessfully: () -> Unit
) {

    var buttonVisible by remember { mutableStateOf(false) }
    var selectedFileName by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        buttonVisible = true
//        viewModel.onFilterSchoolEvent(FilterSchoolUiEvent.LoadStates)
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = "Create Bulk School Details",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "You can create bulk school by uploading the excel sheet and filling the detail below.",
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
                        text = "Back to dashboard", fontSize = 14.sp, fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Column(
                modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f).clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFFDDF3FF)).padding(24.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DescriptionIcon(
                                modifier = Modifier.size(20.dp), tint = Color(0xFFD97706)
                            )

                            Text(
                                text = "Download the Excel template and fill in School details to create bulk schools.",
                                fontSize = 16.sp,
                                lineHeight = 24.sp,
                                color = Color(0xFF34404A)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedButton(
                            onClick = {/*onDownloadTemplate*/ },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                width = 1.5.dp, color = Color(0xFF35B5D8)
                            ),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = Color(0xFF37A9D8)
                            )
                        ) {
                            FileDownloadIcon(tint = Color(0xFFD97706))

                            Spacer(modifier = Modifier.width(12.dp))

                            Text(
                                text = "Download Template",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f).clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFFF4F6FF)).padding(24.dp)
                    ) {
                        Text(
                            text = "Template Instructions",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF303238)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Fill in all required fields: School Name, UDISE Code, School Category, School Type, State, District, Block, Village, Cluster, Location, State Management, National Management, School Status, Region, PM Shri(Yes/No).\nKeep the header row as it is.",
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            color = Color(0xFF777B84)
                        )
                    }
                }
            }

            // File Upload Area
            Column(
                modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .dashedBorder(
                                color = Color.Gray,
                                strokeWidth = 1.dp,
                                dashWidth = 8.dp,
                                dashGap = 8.dp,
                                cornerRadius = 12.dp
                            )
                            .padding(horizontal = 8.dp, vertical = 8.dp)
                            .wrapContentHeight()
                    ) {
                        Column(
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Spacer(modifier = Modifier.height(8.dp))

                            Box(
                                modifier = Modifier.size(65.dp).background(
                                    color = Color(0xFF168CC5), shape = CircleShape
                                ).padding(8.dp), contentAlignment = Alignment.Center
                            ) {
                                CloudUploadIcon(tint = Color.White, modifier = Modifier.size(48.dp))
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = selectedFileName ?: "Upload File",
                                color = Black,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = if (selectedFileName == null) {
                                    "Supported format: .xlsx, max size-5mb"
                                } else {
                                    "Selected Excel file"
                                },
                                color = Color(0xFFD0D0D5),
                                fontSize = 15.sp,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }


                    /* Column(
                         modifier = Modifier.weight(1f).clip(RoundedCornerShape(18.dp)).drawBehind {
                             val strokeWidth = 1.dp.toPx()
                             val dashWidth = 8f
                             val dashGap = 10f

                             drawRoundRect(
                                 color = Color.Gray,
                                 style = Stroke(
                                     width = strokeWidth,
                                     pathEffect = PathEffect.dashPathEffect(
                                         floatArrayOf(dashWidth, dashGap), phase = 1f
                                     )
                                 ),
                                 cornerRadius = CornerRadius(2.dp.toPx())
                             )
                         }.clickable(onClick = { *//*onSelectFile*//* }),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Spacer(modifier = Modifier.height(8.dp))

                        Box(
                            modifier = Modifier.size(65.dp).background(
                                color = Color(0xFF168CC5), shape = CircleShape
                            ).padding(8.dp), contentAlignment = Alignment.Center
                        ) {
                            CloudUploadIcon(tint = Color.White, modifier = Modifier.size(48.dp))
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = selectedFileName ?: "Upload File",
                            color = Black,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = if (selectedFileName == null) {
                                "Supported format: .xlsx, max size-5mb"
                            } else {
                                "Selected Excel file"
                            },
                            color = Color(0xFFD0D0D5),
                            fontSize = 15.sp,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                    }*/

                    Column(modifier = Modifier.weight(1f).padding(top = 32.dp)) {

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Spacer(modifier = Modifier.width(24.dp).weight(1f))

                            Spacer(modifier = Modifier.width(24.dp).weight(1f))

                            AnimatedVisibility(
                                modifier = Modifier.weight(1f).padding(top = 48.dp),
                                visible = buttonVisible,
                                enter = fadeIn(tween(400)) + slideInVertically(initialOffsetY = { 20 })
                            ) {
                                Button(
                                    onClick = {
//                                viewModel.onFilterSchoolEvent(FilterSchoolUiEvent.FilterSchoolDetails)
                                    },
                                    enabled = true/*!filterSchoolState.isLoading*/,
                                    modifier = Modifier.fillMaxWidth().height(50.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF101942),
                                        contentColor = Color.White
                                    )
                                ) {
                                    /*if (filterSchoolState.isLoading) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(24.dp),
                                            color = Color.White,
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        Text(
                                            text = "Submit",
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }*/
                                    Text(
                                        text = "Submit",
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
fun DescriptionIcon(
    modifier: Modifier = Modifier, tint: Color = Color.White
) {
    Canvas(modifier = modifier.size(18.dp)) {

        val strokeWidth = 2.dp.toPx()

        // Document outline
        drawRoundRect(
            color = tint,
            topLeft = Offset(size.width * 0.2f, size.height * 0.1f),
            size = Size(size.width * 0.6f, size.height * 0.8f),
            cornerRadius = CornerRadius(2.dp.toPx()),
            style = Stroke(width = strokeWidth)
        )

        // Description lines
        for (i in 0..2) {
            val y = size.height * (0.35f + i * 0.18f)

            drawLine(
                color = tint,
                start = Offset(size.width * 0.32f, y),
                end = Offset(size.width * 0.68f, y),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
fun FileDownloadIcon(
    modifier: Modifier = Modifier, tint: Color = Color.White
) {
    Canvas(modifier = modifier.size(18.dp)) {

        val strokeWidth = 2.dp.toPx()

        // Download arrow
        val arrowPath = Path().apply {
            moveTo(size.width * 0.5f, size.height * 0.1f)
            lineTo(size.width * 0.5f, size.height * 0.55f)
            moveTo(size.width * 0.3f, size.height * 0.38f)
            lineTo(size.width * 0.5f, size.height * 0.58f)
            lineTo(size.width * 0.7f, size.height * 0.38f)
        }

        drawPath(
            path = arrowPath, color = tint, style = Stroke(
                width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round
            )
        )

        // Download tray
        val trayPath = Path().apply {
            moveTo(size.width * 0.2f, size.height * 0.58f)
            lineTo(size.width * 0.2f, size.height * 0.82f)
            lineTo(size.width * 0.8f, size.height * 0.82f)
            lineTo(size.width * 0.8f, size.height * 0.58f)
        }

        drawPath(
            path = trayPath, color = tint, style = Stroke(
                width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round
            )
        )
    }
}

@Composable
fun CloudUploadIcon(
    modifier: Modifier = Modifier, tint: Color = Color.White
) {
    Canvas(modifier = modifier.size(18.dp)) {

        val strokeWidth = 2.dp.toPx()

        // Cloud outline
        val cloudPath = Path().apply {
            moveTo(size.width * 0.25f, size.height * 0.72f)

            cubicTo(
                size.width * 0.08f,
                size.height * 0.72f,
                size.width * 0.08f,
                size.height * 0.48f,
                size.width * 0.25f,
                size.height * 0.43f
            )

            cubicTo(
                size.width * 0.25f,
                size.height * 0.18f,
                size.width * 0.52f,
                size.height * 0.08f,
                size.width * 0.67f,
                size.height * 0.32f
            )

            cubicTo(
                size.width * 0.92f,
                size.height * 0.28f,
                size.width * 0.95f,
                size.height * 0.62f,
                size.width * 0.75f,
                size.height * 0.72f
            )
        }

        drawPath(
            path = cloudPath, color = tint, style = Stroke(
                width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round
            )
        )

        // Upload arrow
        val arrowPath = Path().apply {
            moveTo(size.width * 0.5f, size.height * 0.85f)
            lineTo(size.width * 0.5f, size.height * 0.48f)

            moveTo(size.width * 0.32f, size.height * 0.65f)
            lineTo(size.width * 0.5f, size.height * 0.46f)
            lineTo(size.width * 0.68f, size.height * 0.65f)
        }

        drawPath(
            path = arrowPath, color = tint, style = Stroke(
                width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round
            )
        )
    }
}

fun Modifier.dashedBorder(
    color: Color = Color.Gray,
    strokeWidth: Dp = 1.dp,
    dashWidth: Dp = 8.dp,
    dashGap: Dp = 10.dp,
    cornerRadius: Dp = 4.dp
) = drawBehind {

    val stroke = strokeWidth.toPx()

    drawRoundRect(
        color = color,
        topLeft = Offset(stroke / 2, stroke / 2),
        size = Size(
            width = size.width - stroke,
            height = size.height - stroke
        ),
        cornerRadius = CornerRadius(cornerRadius.toPx()),
        style = Stroke(
            width = stroke,
            pathEffect = PathEffect.dashPathEffect(
                floatArrayOf(dashWidth.toPx(), dashGap.toPx()),
                phase = 1f
            )
        )
    )
}