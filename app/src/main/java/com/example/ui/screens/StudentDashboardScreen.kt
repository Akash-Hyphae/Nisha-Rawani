package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AttemptAnswerEntity
import com.example.data.AttemptEntity
import com.example.data.QuestionEntity
import com.example.data.StudentEntity
import com.example.data.TestEntity
import com.example.ui.components.CoachingBrandBar
import com.example.ui.components.DateLockBadge
import com.example.ui.components.EmptyStateView
import com.example.ui.components.StatTile
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OutfitFontFamily
import com.example.util.ExamHelpers
import com.example.util.ReportCardExporter

private enum class StudentTestFilter(val label: String) {
    ALL("All"),
    UNLOCKED("Unlocked"),
    LOCKED("Date-Locked"),
    COMPLETED("Completed"),
}

@Composable
fun StudentDashboardScreen(
    student: StudentEntity,
    tests: List<TestEntity>,
    questions: List<QuestionEntity>,
    attempts: List<AttemptEntity>,
    answers: List<AttemptAnswerEntity>,
    onStartExamWithPassword: (test: TestEntity, enteredPassword: String) -> String?,
    onOpenAttemptResult: (attemptId: Long) -> Unit,
    onShowMessage: (String) -> Unit,
    onLogout: () -> Unit,
) {
    val context = LocalContext.current
    var selectedFilter by remember { mutableStateOf(StudentTestFilter.ALL) }
    var gateTest by remember { mutableStateOf<TestEntity?>(null) }
    var lockedNoticeTest by remember { mutableStateOf<TestEntity?>(null) }
    var gatePasswordInput by remember { mutableStateOf("") }
    var gateError by remember { mutableStateOf<String?>(null) }

    val publishedTests = remember(tests) { tests.filter { it.isPublished } }
    val questionCountByTest = remember(questions) {
        questions.groupingBy { it.testId }.eachCount()
    }
    val attemptsByTest = remember(attempts) { attempts.groupBy { it.testId } }

    val avgPercent = remember(attempts) {
        if (attempts.isEmpty()) 0.0
        else attempts.map { if (it.maxScore > 0) (it.score / it.maxScore) * 100.0 else 0.0 }.average()
    }
    val bestPercent = remember(attempts) {
        attempts.maxOfOrNull { if (it.maxScore > 0) (it.score / it.maxScore) * 100.0 else 0.0 } ?: 0.0
    }
    val unlockedCount = remember(publishedTests) {
        publishedTests.count { ExamHelpers.isTestUnlocked(it.unlockDateMillis) }
    }

    val filteredTests = remember(publishedTests, selectedFilter, attemptsByTest) {
        publishedTests.filter { test ->
            val unlocked = ExamHelpers.isTestUnlocked(test.unlockDateMillis)
            val attempted = !attemptsByTest[test.id].isNullOrEmpty()
            when (selectedFilter) {
                StudentTestFilter.ALL -> true
                StudentTestFilter.UNLOCKED -> unlocked
                StudentTestFilter.LOCKED -> !unlocked
                StudentTestFilter.COMPLETED -> attempted
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CoachingBrandBar(
                subtitle = "${student.name} • Roll ${student.rollNumber} • ${student.batch}",
                roleBadge = "Student",
                onLogoutClick = onLogout
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Welcome + Quick Export Card
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shadowElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Welcome, ${student.name.substringBefore(" ")}",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Nisha Rawani Test Series • Shuffled anti-cheat mode active",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (attempts.isNotEmpty()) {
                            OutlinedButton(
                                onClick = {
                                    ReportCardExporter.exportStudentPdfReport(
                                        context = context,
                                        student = student,
                                        attempts = attempts,
                                        answers = answers
                                    ).onFailure {
                                        onShowMessage("Could not export report: ${it.localizedMessage}")
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("student_export_pdf_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Download,
                                    contentDescription = "Export report card",
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Report")
                            }
                        }
                    }
                }
            }

            // KPI Stats Grid
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatTile(
                        label = "Tests Taken",
                        value = "${attempts.size}",
                        icon = Icons.AutoMirrored.Filled.Assignment,
                        accentColor = MaterialTheme.colorScheme.primary,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        label = "Average",
                        value = ExamHelpers.formatPercent(avgPercent),
                        icon = Icons.Filled.TrendingUp,
                        accentColor = MaterialTheme.colorScheme.tertiary,
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatTile(
                        label = "Best Score",
                        value = ExamHelpers.formatPercent(bestPercent),
                        icon = Icons.Filled.EmojiEvents,
                        accentColor = MaterialTheme.colorScheme.secondary,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                    StatTile(
                        label = "Ready Now",
                        value = "$unlockedCount",
                        icon = Icons.Filled.PlayArrow,
                        accentColor = MaterialTheme.colorScheme.primary,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Filter Chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StudentTestFilter.entries.forEach { filter ->
                        FilterChip(
                            selected = selectedFilter == filter,
                            onClick = { selectedFilter = filter },
                            label = { Text(filter.label) },
                            modifier = Modifier.testTag("student_filter_${filter.name.lowercase()}")
                        )
                    }
                }
            }

            // Test Series List Header
            item {
                Text(
                    text = "Scheduled Test Series (${filteredTests.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            if (filteredTests.isEmpty()) {
                item {
                    EmptyStateView(
                        icon = Icons.AutoMirrored.Filled.Assignment,
                        title = "No tests match this filter",
                        message = "Switch filters or check back once Nisha Rawani unlocks more exams."
                    )
                }
            } else {
                items(filteredTests, key = { it.id }) { test ->
                    val qCount = questionCountByTest[test.id] ?: 0
                    val isUnlocked = ExamHelpers.isTestUnlocked(test.unlockDateMillis)
                    val latestAttempt = attemptsByTest[test.id]?.firstOrNull()
                    StudentTestCard(
                        test = test,
                        questionCount = qCount,
                        isUnlocked = isUnlocked,
                        latestAttempt = latestAttempt,
                        onStartClick = {
                            if (!isUnlocked) {
                                lockedNoticeTest = test
                            } else if (qCount == 0) {
                                onShowMessage("Questions are still being prepared by your teacher.")
                            } else {
                                gatePasswordInput = ""
                                gateError = null
                                gateTest = test
                            }
                        },
                        onViewResultClick = {
                            if (latestAttempt != null) {
                                onOpenAttemptResult(latestAttempt.id)
                            }
                        }
                    )
                }
            }

            // Recent Results Section
            if (attempts.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Your Recent Results",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                items(attempts.take(6), key = { "att_${it.id}" }) { attempt ->
                    val pct = if (attempt.maxScore > 0) (attempt.score / attempt.maxScore) * 100.0 else 0.0
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenAttemptResult(attempt.id) }
                            .testTag("student_attempt_card_${attempt.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = attempt.testTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${attempt.subject} • ${ExamHelpers.formatDate(attempt.submittedAtMillis)} • ${ExamHelpers.formatDurationTaken(attempt.timeTakenSeconds)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${ExamHelpers.formatScore(attempt.score)}/${ExamHelpers.formatScore(attempt.maxScore)}",
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "${ExamHelpers.formatPercent(pct)} • Grade ${ExamHelpers.calculateGrade(pct)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (pct >= 60) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Date-Locked Dialog
    lockedNoticeTest?.let { test ->
        AlertDialog(
            onDismissRequest = { lockedNoticeTest = null },
            icon = {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = "Locked",
                    tint = MaterialTheme.colorScheme.secondary
                )
            },
            title = { Text("Exam Date-Locked") },
            text = {
                val days = ExamHelpers.daysUntilUnlock(test.unlockDateMillis)
                Text(
                    "\"${test.title}\" is scheduled to unlock on ${ExamHelpers.formatDate(test.unlockDateMillis)} ($days day${if (days == 1) "" else "s"} from now).\n\nNisha Rawani Coaching restricts access until the scheduled exam date."
                )
            },
            confirmButton = {
                Button(onClick = { lockedNoticeTest = null }) {
                    Text("Got It")
                }
            }
        )
    }

    // Exam Password Verification Gate Dialog
    gateTest?.let { test ->
        AlertDialog(
            onDismissRequest = { gateTest = null },
            icon = {
                Icon(
                    imageVector = Icons.Filled.Key,
                    contentDescription = "Exam password gate",
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = { Text("Unlock \"${test.title}\"") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Nisha Rawani • ${test.durationMinutes} min timer starts immediately.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Shuffle,
                                contentDescription = "Shuffled options",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Anti-cheat active: Questions & options are uniquely shuffled for your attempt.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                    OutlinedTextField(
                        value = gatePasswordInput,
                        onValueChange = {
                            gatePasswordInput = it.uppercase()
                            gateError = null
                        },
                        label = { Text("Confirm Your Exam Password") },
                        placeholder = { Text("Issued by teacher") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("exam_gate_password_input")
                    )
                    if (!gateError.isNullOrBlank()) {
                        Text(
                            text = gateError!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { gateTest = null }) { Text("Cancel") }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val err = onStartExamWithPassword(test, gatePasswordInput)
                        if (err != null) {
                            gateError = err
                        } else {
                            gateTest = null
                        }
                    },
                    modifier = Modifier.testTag("exam_gate_confirm_button")
                ) {
                    Text("Begin Exam")
                }
            }
        )
    }
}

@Composable
private fun StudentTestCard(
    test: TestEntity,
    questionCount: Int,
    isUnlocked: Boolean,
    latestAttempt: AttemptEntity?,
    onStartClick: () -> Unit,
    onViewResultClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isUnlocked) MaterialTheme.colorScheme.outlineVariant else MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)
        ),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("student_test_card_${test.id}")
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
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = test.subject.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                DateLockBadge(
                    isUnlocked = isUnlocked,
                    isCompleted = latestAttempt != null,
                    unlockDateMillis = test.unlockDateMillis
                )
            }

            Column {
                Text(
                    text = test.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (test.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = test.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Schedule,
                        contentDescription = "Duration",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "${test.durationMinutes} min",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "$questionCount Qs • ${ExamHelpers.formatScore(questionCount * test.marksPerQuestion)} Marks",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (test.negativeMarks > 0) {
                    Text(
                        text = "-${ExamHelpers.formatScore(test.negativeMarks)} neg",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.CalendarToday,
                    contentDescription = "Unlock date",
                    tint = if (isUnlocked) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = if (isUnlocked) "Available since ${ExamHelpers.formatDate(test.unlockDateMillis)}"
                    else "Opens on ${ExamHelpers.formatDate(test.unlockDateMillis)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isUnlocked) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.secondary
                )
                if (test.shuffleOptions) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Filled.Shuffle,
                        contentDescription = "Shuffled options",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Shuffled",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (latestAttempt != null) {
                    OutlinedButton(
                        onClick = onViewResultClick,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Last: ${ExamHelpers.formatScore(latestAttempt.score)}/${ExamHelpers.formatScore(latestAttempt.maxScore)}")
                    }
                }
                Button(
                    onClick = onStartClick,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("start_test_button_${test.id}")
                ) {
                    Icon(
                        imageVector = if (isUnlocked) Icons.Filled.PlayArrow else Icons.Filled.Lock,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        when {
                            !isUnlocked -> "Locked"
                            latestAttempt != null -> "Retake Exam"
                            else -> "Start Exam"
                        }
                    )
                }
            }
        }
    }
}
