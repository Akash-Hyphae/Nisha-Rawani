package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.StudentEntity
import com.example.ui.UserRole
import com.example.ui.theme.GoldBright
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NavyPrimaryDark
import com.example.ui.theme.OutfitFontFamily

@Composable
fun AuthScreen(
    sampleStudents: List<StudentEntity>,
    authError: String?,
    isLoading: Boolean,
    onClearError: () -> Unit,
    onStudentLogin: (rollNumber: String, password: String) -> Unit,
    onTeacherLogin: (pin: String) -> Unit,
    onParentLogin: (rollNumber: String, parentCode: String) -> Unit,
) {
    var selectedRole by remember { mutableStateOf(UserRole.STUDENT) }
    var rollNumber by remember { mutableStateOf("NR101") }
    var examPassword by remember { mutableStateOf("") }
    var parentCode by remember { mutableStateOf("") }
    var teacherPin by remember { mutableStateOf("") }
    var showSecret by remember { mutableStateOf(false) }
    var showDemoGuide by remember { mutableStateOf(true) }

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_coaching_hero)
    } else {
        null
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            // Hero Banner with generated artwork and Nisha Rawani branding
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .background(NavyPrimaryDark)
            ) {
                AsyncImage(
                    model = R.drawable.img_coaching_hero,
                    contentDescription = "Nisha Rawani Coaching banner",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    NavyPrimaryDark.copy(alpha = 0.92f),
                                    NavyPrimaryDark.copy(alpha = 0.62f),
                                    Color.Transparent
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Surface(
                        color = GoldBright.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, GoldBright.copy(alpha = 0.65f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.School,
                                contentDescription = "Coaching badge",
                                tint = GoldBright,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "TEST SERIES PORTAL",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFDE68A),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Nisha Rawani",
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 32.sp,
                        lineHeight = 36.sp,
                        color = Color.White,
                    )
                    Text(
                        text = "Timed Exams • Instant Results • Parent & Teacher Insights",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Role Selection Cards
                Text(
                    text = "Select Your Portal",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    RoleSelectorCard(
                        title = "Student",
                        subtitle = "Take exams",
                        icon = Icons.Filled.Person,
                        selected = selectedRole == UserRole.STUDENT,
                        onClick = {
                            selectedRole = UserRole.STUDENT
                            onClearError()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("role_student_card")
                    )
                    RoleSelectorCard(
                        title = "Teacher",
                        subtitle = "Manage tests",
                        icon = Icons.Filled.AdminPanelSettings,
                        selected = selectedRole == UserRole.TEACHER,
                        onClick = {
                            selectedRole = UserRole.TEACHER
                            onClearError()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("role_teacher_card")
                    )
                    RoleSelectorCard(
                        title = "Parent",
                        subtitle = "Track ward",
                        icon = Icons.Filled.FamilyRestroom,
                        selected = selectedRole == UserRole.PARENT,
                        onClick = {
                            selectedRole = UserRole.PARENT
                            onClearError()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("role_parent_card")
                    )
                }

                // Sign-In Form Card
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    shadowElevation = 3.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val headerTitle = when (selectedRole) {
                            UserRole.STUDENT -> "Student Exam Sign In"
                            UserRole.TEACHER -> "Teacher Portal Sign In"
                            UserRole.PARENT -> "Parent / Family Access"
                        }
                        val headerSubtitle = when (selectedRole) {
                            UserRole.STUDENT -> "Use your roll number and teacher-generated exam password."
                            UserRole.TEACHER -> "Manage tests, date-locks, questions, and student passwords."
                            UserRole.PARENT -> "View progress, subject scores, weak points & report cards."
                        }
                        Text(
                            text = headerTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = headerSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        when (selectedRole) {
                            UserRole.STUDENT -> {
                                OutlinedTextField(
                                    value = rollNumber,
                                    onValueChange = {
                                        rollNumber = it.uppercase()
                                        onClearError()
                                    },
                                    label = { Text("Roll Number") },
                                    placeholder = { Text("e.g. NR101") },
                                    leadingIcon = {
                                        Icon(Icons.Filled.Badge, contentDescription = "Roll number")
                                    },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("student_roll_input")
                                )
                                OutlinedTextField(
                                    value = examPassword,
                                    onValueChange = {
                                        examPassword = it.uppercase()
                                        onClearError()
                                    },
                                    label = { Text("Exam Password") },
                                    placeholder = { Text("e.g. NR-A7K4P2") },
                                    leadingIcon = {
                                        Icon(Icons.Filled.Key, contentDescription = "Exam password")
                                    },
                                    trailingIcon = {
                                        IconButton(onClick = { showSecret = !showSecret }) {
                                            Icon(
                                                imageVector = if (showSecret) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                                contentDescription = if (showSecret) "Hide password" else "Show password"
                                            )
                                        }
                                    },
                                    visualTransformation = if (showSecret) VisualTransformation.None else PasswordVisualTransformation(),
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("student_password_input")
                                )
                            }
                            UserRole.TEACHER -> {
                                OutlinedTextField(
                                    value = teacherPin,
                                    onValueChange = {
                                        teacherPin = it
                                        onClearError()
                                    },
                                    label = { Text("Teacher Access PIN") },
                                    placeholder = { Text("Enter 4-digit PIN (default: 1234)") },
                                    leadingIcon = {
                                        Icon(Icons.Filled.Lock, contentDescription = "Teacher PIN")
                                    },
                                    trailingIcon = {
                                        IconButton(onClick = { showSecret = !showSecret }) {
                                            Icon(
                                                imageVector = if (showSecret) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                                contentDescription = if (showSecret) "Hide PIN" else "Show PIN"
                                            )
                                        }
                                    },
                                    visualTransformation = if (showSecret) VisualTransformation.None else PasswordVisualTransformation(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("teacher_pin_input")
                                )
                            }
                            UserRole.PARENT -> {
                                OutlinedTextField(
                                    value = rollNumber,
                                    onValueChange = {
                                        rollNumber = it.uppercase()
                                        onClearError()
                                    },
                                    label = { Text("Student Roll Number") },
                                    placeholder = { Text("e.g. NR101") },
                                    leadingIcon = {
                                        Icon(Icons.Filled.Badge, contentDescription = "Student roll number")
                                    },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("parent_roll_input")
                                )
                                OutlinedTextField(
                                    value = parentCode,
                                    onValueChange = {
                                        parentCode = it.uppercase()
                                        onClearError()
                                    },
                                    label = { Text("Parent Access Code") },
                                    placeholder = { Text("e.g. PAR101") },
                                    leadingIcon = {
                                        Icon(Icons.Filled.Key, contentDescription = "Parent access code")
                                    },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("parent_code_input")
                                )
                            }
                        }

                        if (!authError.isNullOrBlank()) {
                            Surface(
                                color = MaterialTheme.colorScheme.errorContainer,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = authError,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }

                        Button(
                            onClick = {
                                when (selectedRole) {
                                    UserRole.STUDENT -> onStudentLogin(rollNumber, examPassword)
                                    UserRole.TEACHER -> onTeacherLogin(teacherPin)
                                    UserRole.PARENT -> onParentLogin(rollNumber, parentCode)
                                }
                            },
                            enabled = !isLoading,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("sign_in_button")
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Login,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = when (selectedRole) {
                                        UserRole.STUDENT -> "Enter Student Portal"
                                        UserRole.TEACHER -> "Enter Teacher Dashboard"
                                        UserRole.PARENT -> "View Ward Progress"
                                    },
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }

                // Helpful Quick-Fill Credentials Guide (for instant local testing)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showDemoGuide = !showDemoGuide }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Quick Access Credentials (Tap to Fill)",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Icon(
                                imageVector = if (showDemoGuide) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = "Toggle quick access credentials",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        AnimatedVisibility(
                            visible = showDemoGuide,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            Column(
                                modifier = Modifier.padding(bottom = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val firstStudent = sampleStudents.firstOrNull()
                                TextButton(
                                    onClick = {
                                        selectedRole = UserRole.TEACHER
                                        teacherPin = "1234"
                                        onClearError()
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("fill_teacher_demo")
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Teacher Portal", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                        Text("PIN: 1234", fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp)
                                    }
                                }
                                if (firstStudent != null) {
                                    TextButton(
                                        onClick = {
                                            selectedRole = UserRole.STUDENT
                                            rollNumber = firstStudent.rollNumber
                                            examPassword = firstStudent.examPassword
                                            onClearError()
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("fill_student_demo")
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("Student: ${firstStudent.name}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                            Text("${firstStudent.rollNumber} / ${firstStudent.examPassword}", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp)
                                        }
                                    }
                                    TextButton(
                                        onClick = {
                                            selectedRole = UserRole.PARENT
                                            rollNumber = firstStudent.rollNumber
                                            parentCode = firstStudent.parentCode
                                            onClearError()
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("fill_parent_demo")
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("Parent of ${firstStudent.name}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                                            Text("${firstStudent.rollNumber} / ${firstStudent.parentCode}", fontFamily = JetBrainsMonoFontFamily, fontSize = 11.sp)
                                        }
                                    }
                                }
                                Text(
                                    text = "Note: Data is stored locally on this device.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RoleSelectorCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bgColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
    val fgColor = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
    val subColor = if (selected) Color.White.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant
    val iconBg = if (selected) GoldBright.copy(alpha = 0.24f) else MaterialTheme.colorScheme.primaryContainer
    val iconTint = if (selected) Color(0xFFFDE68A) else MaterialTheme.colorScheme.primary

    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = bgColor,
        tonalElevation = if (selected) 3.dp else 0.dp,
        shadowElevation = if (selected) 4.dp else 1.dp,
        border = if (selected) BorderStroke(1.5.dp, GoldBright) else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconTint,
                    modifier = Modifier.size(21.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = fgColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = subColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
