package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EditCalendar
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AttemptAnswerEntity
import com.example.data.AttemptEntity
import com.example.data.QuestionEntity
import com.example.data.StudentEntity
import com.example.data.TestEntity
import com.example.ui.components.CoachingBrandBar
import com.example.ui.components.EmptyStateView
import com.example.ui.components.StatTile
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OutfitFontFamily
import com.example.util.ExamHelpers
import com.example.util.ReportCardExporter

private enum class TeacherTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    OVERVIEW("Overview", Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
    TESTS("Tests", Icons.Filled.Quiz, Icons.Outlined.Quiz),
    STUDENTS("Students", Icons.Filled.Groups, Icons.Outlined.Groups),
    RESULTS("Results", Icons.Filled.Assessment, Icons.Outlined.Assessment),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherDashboardScreen(
    students: List<StudentEntity>,
    tests: List<TestEntity>,
    questions: List<QuestionEntity>,
    attempts: List<AttemptEntity>,
    allAnswers: List<AttemptAnswerEntity>,
    onCreateTest: (
        title: String,
        subject: String,
        description: String,
        durationMinutes: Int,
        unlockDateMillis: Long,
        marksPerQuestion: Double,
        negativeMarks: Double,
        shuffleQuestions: Boolean,
        shuffleOptions: Boolean,
    ) -> Unit,
    onUpdateUnlockDate: (TestEntity, Long) -> Unit,
    onDeleteTest: (TestEntity) -> Unit,
    onOpenTestQuestions: (Long) -> Unit,
    onAddStudent: (name: String, rollNumber: String, batch: String, parentName: String) -> Unit,
    onRegenerateExamPassword: (StudentEntity) -> Unit,
    onRegenerateParentCode: (StudentEntity) -> Unit,
    onDeleteStudent: (StudentEntity) -> Unit,
    onOpenAttemptResult: (Long) -> Unit,
    onUpdatePin: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    onLogout: () -> Unit,
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var showCreateTestDialog by remember { mutableStateOf(false) }
    var showAddStudentDialog by remember { mutableStateOf(false) }
    var showPinDialog by remember { mutableStateOf(false) }
    var dateEditTest by remember { mutableStateOf<TestEntity?>(null) }

    val questionCountByTest = remember(questions) {
        questions.groupingBy { it.testId }.eachCount()
    }
    val avgClassPct = remember(attempts) {
        if (attempts.isEmpty()) 0.0
        else attempts.map { if (it.maxScore > 0) (it.score / it.maxScore) * 100.0 else 0.0 }.average()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CoachingBrandBar(
                subtitle = "Faculty & Exam Administration Portal",
                roleBadge = "Teacher",
                onLogoutClick = onLogout,
                trailingContent = {
                    IconButton(
                        onClick = { showPinDialog = true },
                        modifier = Modifier.testTag("teacher_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Settings,
                            contentDescription = "Change Teacher PIN",
                            tint = Color.White
                        )
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                TeacherTab.entries.forEachIndexed { idx, tab ->
                    NavigationBarItem(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        icon = {
                            Icon(
                                imageVector = if (selectedTab == idx) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tab.label
                            )
                        },
                        label = { Text(tab.label) },
                        modifier = Modifier.testTag("teacher_tab_${tab.name.lowercase()}")
                    )
                }
            }
        },
        floatingActionButton = {
            when (TeacherTab.entries[selectedTab]) {
                TeacherTab.TESTS -> FloatingActionButton(
                    onClick = { showCreateTestDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White,
                    modifier = Modifier.testTag("create_test_fab")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Create new test")
                }
                TeacherTab.STUDENTS -> FloatingActionButton(
                    onClick = { showAddStudentDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White,
                    modifier = Modifier.testTag("add_student_fab")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Add new student")
                }
                else -> {}
            }
        }
    ) { innerPadding ->
        when (TeacherTab.entries[selectedTab]) {
            TeacherTab.OVERVIEW -> TeacherOverviewTab(
                students = students,
                tests = tests,
                attempts = attempts,
                avgClassPct = avgClassPct,
                onExportClassCsv = {
                    if (attempts.isEmpty()) {
                        onShowMessage("No attempts to export yet.")
                    } else {
                        ReportCardExporter.exportCsvReport(
                            context = context,
                            title = "Nisha Rawani Class Performance Report",
                            attempts = attempts,
                            filePrefix = "NishaRawani_ClassReport"
                        ).onFailure {
                            onShowMessage("Export failed: ${it.localizedMessage}")
                        }
                    }
                },
                onOpenAttempt = onOpenAttemptResult,
                modifier = Modifier.padding(innerPadding)
            )
            TeacherTab.TESTS -> TeacherTestsTab(
                tests = tests,
                questionCountByTest = questionCountByTest,
                onEditDate = { dateEditTest = it },
                onManageQuestions = { onOpenTestQuestions(it.id) },
                onDeleteTest = onDeleteTest,
                modifier = Modifier.padding(innerPadding)
            )
            TeacherTab.STUDENTS -> TeacherStudentsTab(
                students = students,
                attempts = attempts,
                allAnswers = allAnswers,
                onCopyPassword = { student ->
                    clipboard.setText(AnnotatedString(student.examPassword))
                    onShowMessage("Copied password for ${student.rollNumber}: ${student.examPassword}")
                },
                onShareCredentials = { student ->
                    val shareText = buildString {
                        appendLine("Nisha Rawani Coaching — Exam Portal Credentials")
                        appendLine("Student: ${student.name}")
                        appendLine("Roll No: ${student.rollNumber} (${student.batch})")
                        appendLine("Exam Password: ${student.examPassword}")
                        appendLine("Parent Access Code: ${student.parentCode}")
                    }
                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, "Nisha Rawani Login - ${student.rollNumber}")
                        putExtra(Intent.EXTRA_TEXT, shareText)
                    }
                    context.startActivity(Intent.createChooser(sendIntent, "Share Student Credentials"))
                },
                onRegeneratePassword = onRegenerateExamPassword,
                onRegenerateParentCode = onRegenerateParentCode,
                onExportStudentPdf = { student ->
                    val sAttempts = attempts.filter { it.studentId == student.id }
                    val attemptIds = sAttempts.map { it.id }.toSet()
                    val sAnswers = allAnswers.filter { it.attemptId in attemptIds }
                    ReportCardExporter.exportStudentPdfReport(
                        context = context,
                        student = student,
                        attempts = sAttempts,
                        answers = sAnswers,
                    ).onFailure {
                        onShowMessage("PDF export failed: ${it.localizedMessage}")
                    }
                },
                onDeleteStudent = onDeleteStudent,
                modifier = Modifier.padding(innerPadding)
            )
            TeacherTab.RESULTS -> TeacherResultsTab(
                attempts = attempts,
                onOpenAttempt = onOpenAttemptResult,
                onExportCsv = {
                    if (attempts.isEmpty()) {
                        onShowMessage("No results to export yet.")
                    } else {
                        ReportCardExporter.exportCsvReport(
                            context = context,
                            title = "Nisha Rawani Results Export",
                            attempts = attempts,
                            filePrefix = "NishaRawani_AllResults"
                        ).onFailure {
                            onShowMessage("Export failed: ${it.localizedMessage}")
                        }
                    }
                },
                modifier = Modifier.padding(innerPadding)
            )
        }
    }

    if (showCreateTestDialog) {
        CreateTestDialog(
            onDismiss = { showCreateTestDialog = false },
            onSave = { title, subject, desc, dur, unlockMillis, marks, neg, shufQ, shufO ->
                onCreateTest(title, subject, desc, dur, unlockMillis, marks, neg, shufQ, shufO)
                showCreateTestDialog = false
            }
        )
    }

    if (showAddStudentDialog) {
        AddStudentDialog(
            onDismiss = { showAddStudentDialog = false },
            onAdd = { name, roll, batch, parent ->
                onAddStudent(name, roll, batch, parent)
                showAddStudentDialog = false
            }
        )
    }

    if (showPinDialog) {
        var newPin by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            title = { Text("Update Teacher PIN") },
            text = {
                OutlinedTextField(
                    value = newPin,
                    onValueChange = { if (it.length <= 8) newPin = it },
                    label = { Text("New PIN (min 4 digits)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            dismissButton = { TextButton(onClick = { showPinDialog = false }) { Text("Cancel") } },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdatePin(newPin)
                        showPinDialog = false
                    },
                    enabled = newPin.trim().length >= 4
                ) {
                    Text("Save PIN")
                }
            }
        )
    }

    dateEditTest?.let { test ->
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = test.unlockDateMillis)
        DatePickerDialog(
            onDismissRequest = { dateEditTest = null },
            confirmButton = {
                Button(onClick = {
                    val picked = pickerState.selectedDateMillis ?: test.unlockDateMillis
                    onUpdateUnlockDate(test, picked)
                    dateEditTest = null
                }) {
                    Text("Set Lock Date")
                }
            },
            dismissButton = {
                TextButton(onClick = { dateEditTest = null }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@Composable
private fun TeacherOverviewTab(
    students: List<StudentEntity>,
    tests: List<TestEntity>,
    attempts: List<AttemptEntity>,
    avgClassPct: Double,
    onExportClassCsv: () -> Unit,
    onOpenAttempt: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val leaderboard = remember(students, attempts) {
        students.mapNotNull { st ->
            val stAttempts = attempts.filter { it.studentId == st.id }
            if (stAttempts.isEmpty()) null
            else {
                val avg = stAttempts.map { if (it.maxScore > 0) (it.score / it.maxScore) * 100.0 else 0.0 }.average()
                Triple(st, avg, stAttempts.size)
            }
        }.sortedByDescending { it.second }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Class Performance Snapshot", style = MaterialTheme.typography.titleMedium)
                OutlinedButton(
                    onClick = onExportClassCsv,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("teacher_export_csv_button")
                ) {
                    Icon(Icons.Filled.TableChart, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Export CSV")
                }
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile(
                    label = "Students",
                    value = "${students.size}",
                    icon = Icons.Filled.Groups,
                    accentColor = MaterialTheme.colorScheme.primary,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    label = "Active Tests",
                    value = "${tests.size}",
                    icon = Icons.AutoMirrored.Filled.Assignment,
                    accentColor = MaterialTheme.colorScheme.secondary,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile(
                    label = "Class Avg",
                    value = ExamHelpers.formatPercent(avgClassPct),
                    icon = Icons.Filled.TrendingUp,
                    accentColor = MaterialTheme.colorScheme.tertiary,
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    label = "Submissions",
                    value = "${attempts.size}",
                    icon = Icons.Filled.EmojiEvents,
                    accentColor = MaterialTheme.colorScheme.primary,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (leaderboard.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text("Top Performers — Nisha Rawani", style = MaterialTheme.typography.titleMedium)
            }
            items(leaderboard.take(5), key = { "lb_${it.first.id}" }) { (student, avg, count) ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(student.name, style = MaterialTheme.typography.titleSmall)
                            Text(
                                "${student.rollNumber} • ${student.batch} • $count exam${if (count == 1) "" else "s"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = ExamHelpers.formatPercent(avg),
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = if (avg >= 75) MaterialTheme.colorScheme.tertiary else if (avg >= 50) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }

        if (attempts.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text("Recent Submissions", style = MaterialTheme.typography.titleMedium)
            }
            items(attempts.take(4), key = { "rec_${it.id}" }) { att ->
                AttemptSummaryRow(att = att, onClick = { onOpenAttempt(att.id) })
            }
        }
    }
}

@Composable
private fun TeacherTestsTab(
    tests: List<TestEntity>,
    questionCountByTest: Map<Long, Int>,
    onEditDate: (TestEntity) -> Unit,
    onManageQuestions: (TestEntity) -> Unit,
    onDeleteTest: (TestEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (tests.isEmpty()) {
            item {
                EmptyStateView(
                    icon = Icons.Filled.Quiz,
                    title = "No tests created yet",
                    message = "Tap + to create a date-locked test with shuffled options."
                )
            }
        } else {
            items(tests, key = { it.id }) { test ->
                val isUnlocked = ExamHelpers.isTestUnlocked(test.unlockDateMillis)
                val qCount = questionCountByTest[test.id] ?: 0
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(8.dp)) {
                                Text(
                                    text = test.subject.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (isUnlocked) Icons.Filled.LockOpen else Icons.Filled.Lock,
                                    contentDescription = null,
                                    tint = if (isUnlocked) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = if (isUnlocked) "Open (${ExamHelpers.formatDate(test.unlockDateMillis)})"
                                    else "Locked until ${ExamHelpers.formatDate(test.unlockDateMillis)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isUnlocked) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.secondary
                                )
                            }
                        }

                        Text(test.title, style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "$qCount Questions • ${test.durationMinutes} min • +${ExamHelpers.formatScore(test.marksPerQuestion)} / -${ExamHelpers.formatScore(test.negativeMarks)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Filled.Shuffle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                            Text(
                                text = "Options Shuffle: ${if (test.shuffleOptions) "ON" else "OFF"} • Questions Shuffle: ${if (test.shuffleQuestions) "ON" else "OFF"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = { onManageQuestions(test) },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("manage_questions_button_${test.id}")
                            ) {
                                Text("Questions ($qCount)")
                            }
                            OutlinedButton(
                                onClick = { onEditDate(test) },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.testTag("edit_lock_date_button_${test.id}")
                            ) {
                                Icon(Icons.Filled.EditCalendar, contentDescription = "Change unlock date", modifier = Modifier.size(18.dp))
                            }
                            IconButton(
                                onClick = { onDeleteTest(test) },
                                modifier = Modifier.testTag("delete_test_button_${test.id}")
                            ) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete test", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TeacherStudentsTab(
    students: List<StudentEntity>,
    attempts: List<AttemptEntity>,
    allAnswers: List<AttemptAnswerEntity>,
    onCopyPassword: (StudentEntity) -> Unit,
    onShareCredentials: (StudentEntity) -> Unit,
    onRegeneratePassword: (StudentEntity) -> Unit,
    onRegenerateParentCode: (StudentEntity) -> Unit,
    onExportStudentPdf: (StudentEntity) -> Unit,
    onDeleteStudent: (StudentEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (students.isEmpty()) {
            item {
                EmptyStateView(
                    icon = Icons.Filled.Groups,
                    title = "No students enrolled",
                    message = "Tap + to add a student and auto-generate their exam password."
                )
            }
        } else {
            items(students, key = { it.id }) { student ->
                val stAttempts = attempts.filter { it.studentId == student.id }
                val avgPct = if (stAttempts.isNotEmpty()) {
                    stAttempts.map { if (it.maxScore > 0) (it.score / it.maxScore) * 100.0 else 0.0 }.average()
                } else null

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = student.name.take(1).uppercase(),
                                        fontFamily = OutfitFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Column {
                                    Text(student.name, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "${student.rollNumber} • ${student.batch}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            if (avgPct != null) {
                                Surface(
                                    color = MaterialTheme.colorScheme.tertiaryContainer,
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(
                                        text = "Avg ${ExamHelpers.formatPercent(avgPct)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.tertiary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        // Auto-Generated Exam Password Box
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        "EXAM PASSWORD",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = student.examPassword,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.testTag("student_password_value_${student.id}")
                                    )
                                }
                                Row {
                                    IconButton(
                                        onClick = { onCopyPassword(student) },
                                        modifier = Modifier.testTag("copy_password_${student.id}")
                                    ) {
                                        Icon(Icons.Filled.ContentCopy, contentDescription = "Copy exam password", modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(
                                        onClick = { onRegeneratePassword(student) },
                                        modifier = Modifier.testTag("regen_password_${student.id}")
                                    ) {
                                        Icon(Icons.Filled.Refresh, contentDescription = "Generate new exam password", tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        }

                        // Parent Access Code Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Parent (${student.parentName}): ${student.parentCode}",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            TextButton(onClick = { onRegenerateParentCode(student) }) {
                                Text("New Code", style = MaterialTheme.typography.labelSmall)
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = { onShareCredentials(student) },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Share Login")
                            }
                            OutlinedButton(
                                onClick = { onExportStudentPdf(student) },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("PDF Card")
                            }
                            IconButton(onClick = { onDeleteStudent(student) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete student", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TeacherResultsTab(
    attempts: List<AttemptEntity>,
    onOpenAttempt: (Long) -> Unit,
    onExportCsv: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("All Exam Attempts (${attempts.size})", style = MaterialTheme.typography.titleMedium)
                OutlinedButton(onClick = onExportCsv, shape = RoundedCornerShape(10.dp)) {
                    Icon(Icons.Filled.TableChart, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("CSV")
                }
            }
        }
        if (attempts.isEmpty()) {
            item {
                EmptyStateView(
                    icon = Icons.Filled.Assessment,
                    title = "No attempts recorded",
                    message = "Student scores appear here instantly after exam submission."
                )
            }
        } else {
            items(attempts, key = { it.id }) { att ->
                AttemptSummaryRow(att = att, onClick = { onOpenAttempt(att.id) })
            }
        }
    }
}

@Composable
private fun AttemptSummaryRow(
    att: AttemptEntity,
    onClick: () -> Unit,
) {
    val pct = if (att.maxScore > 0) (att.score / att.maxScore) * 100.0 else 0.0
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("${att.studentName} (${att.rollNumber})", style = MaterialTheme.typography.titleSmall)
                Text(
                    "${att.testTitle} • ${att.subject}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "${ExamHelpers.formatDateTime(att.submittedAtMillis)} • ${ExamHelpers.formatDurationTaken(att.timeTakenSeconds)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${ExamHelpers.formatScore(att.score)}/${ExamHelpers.formatScore(att.maxScore)}",
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "${ExamHelpers.formatPercent(pct)} • ${ExamHelpers.calculateGrade(pct)}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (pct >= 60) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateTestDialog(
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        subject: String,
        description: String,
        durationMinutes: Int,
        unlockDateMillis: Long,
        marksPerQuestion: Double,
        negativeMarks: Double,
        shuffleQuestions: Boolean,
        shuffleOptions: Boolean,
    ) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("Mathematics") }
    var description by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf("15") }
    var marks by remember { mutableStateOf("4") }
    var negative by remember { mutableStateOf("1") }
    var shuffleQ by remember { mutableStateOf(true) }
    var shuffleO by remember { mutableStateOf(true) }
    var unlockDateMillis by remember { mutableLongStateOf(ExamHelpers.addDaysFromToday(0)) }
    var showDatePicker by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Date-Locked Test") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Test Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text("Subject") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Short Description") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Unlock Date: ${ExamHelpers.formatDate(unlockDateMillis)}")
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = duration,
                        onValueChange = { duration = it.filter { c -> c.isDigit() } },
                        label = { Text("Min") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = marks,
                        onValueChange = { marks = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("+Marks") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = negative,
                        onValueChange = { negative = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("-Neg") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Shuffle Options (Anti-Cheat)", style = MaterialTheme.typography.bodySmall)
                    Switch(checked = shuffleO, onCheckedChange = { shuffleO = it })
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Shuffle Question Order", style = MaterialTheme.typography.bodySmall)
                    Switch(checked = shuffleQ, onCheckedChange = { shuffleQ = it })
                }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        title,
                        subject,
                        description,
                        duration.toIntOrNull() ?: 15,
                        unlockDateMillis,
                        marks.toDoubleOrNull() ?: 4.0,
                        negative.toDoubleOrNull() ?: 1.0,
                        shuffleQ,
                        shuffleO,
                    )
                },
                enabled = title.isNotBlank() && subject.isNotBlank()
            ) {
                Text("Create & Add Qs")
            }
        }
    )

    if (showDatePicker) {
        val state = rememberDatePickerState(initialSelectedDateMillis = unlockDateMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                Button(onClick = {
                    unlockDateMillis = state.selectedDateMillis ?: unlockDateMillis
                    showDatePicker = false
                }) { Text("Select") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancel") } }
        ) {
            DatePicker(state = state)
        }
    }
}

@Composable
private fun AddStudentDialog(
    onDismiss: () -> Unit,
    onAdd: (name: String, rollNumber: String, batch: String, parentName: String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var roll by remember { mutableStateOf("") }
    var batch by remember { mutableStateOf("Class 12 Science") }
    var parentName by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Filled.Key, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
        title = { Text("Enroll Student & Auto-Generate Password") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "A unique exam password and parent access code will be automatically generated for this student.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = roll,
                    onValueChange = { roll = it.uppercase() },
                    label = { Text("Roll Number (e.g. NR105)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = batch,
                    onValueChange = { batch = it },
                    label = { Text("Batch / Class") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = parentName,
                    onValueChange = { parentName = it },
                    label = { Text("Parent / Guardian Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        confirmButton = {
            Button(
                onClick = { onAdd(name, roll, batch, parentName) },
                enabled = name.isNotBlank() && roll.isNotBlank()
            ) {
                Text("Add & Generate")
            }
        }
    )
}
