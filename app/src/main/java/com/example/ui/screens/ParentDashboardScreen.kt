package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AttemptAnswerEntity
import com.example.data.AttemptEntity
import com.example.data.StudentEntity
import com.example.ui.components.CoachingBrandBar
import com.example.ui.components.EmptyStateView
import com.example.ui.components.ScoreArcGauge
import com.example.ui.components.ScoreBarChart
import com.example.ui.components.SubjectProgressRow
import com.example.ui.theme.OutfitFontFamily
import com.example.util.ExamHelpers
import com.example.util.ReportCardExporter

@Composable
fun ParentDashboardScreen(
    student: StudentEntity,
    attempts: List<AttemptEntity>,
    answers: List<AttemptAnswerEntity>,
    onOpenAttemptResult: (Long) -> Unit,
    onShowMessage: (String) -> Unit,
    onLogout: () -> Unit,
) {
    val context = LocalContext.current

    val avgPercent = remember(attempts) {
        if (attempts.isEmpty()) 0.0
        else attempts.map { if (it.maxScore > 0) (it.score / it.maxScore) * 100.0 else 0.0 }.average()
    }
    val bestPercent = remember(attempts) {
        attempts.maxOfOrNull { if (it.maxScore > 0) (it.score / it.maxScore) * 100.0 else 0.0 } ?: 0.0
    }
    val subjectStats = remember(attempts, answers) {
        ExamHelpers.computeSubjectPerformance(attempts, answers)
    }
    val weakPoints = remember(answers) {
        ExamHelpers.computeWeakPoints(answers)
    }
    val chronologicalAttempts = remember(attempts) {
        attempts.sortedBy { it.submittedAtMillis }.takeLast(6)
    }

    val grade = ExamHelpers.calculateGrade(avgPercent)
    val gaugeColor = when {
        avgPercent >= 80.0 -> MaterialTheme.colorScheme.tertiary
        avgPercent >= 55.0 -> MaterialTheme.colorScheme.secondary
        else -> MaterialTheme.colorScheme.error
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CoachingBrandBar(
                subtitle = "Ward: ${student.name} (${student.rollNumber}) • Parent: ${student.parentName}",
                roleBadge = "Parent",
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
            // Hero Overall Progress Card
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shadowElevation = 3.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            ScoreArcGauge(
                                percent = avgPercent,
                                label = "Grade $grade",
                                accentColor = gaugeColor,
                                modifier = Modifier.size(124.dp)
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = student.name,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${student.batch} • Roll ${student.rollNumber}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Exams Completed: ${attempts.size}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "Best Score: ${ExamHelpers.formatPercent(bestPercent)}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                                subjectStats.firstOrNull()?.let { strongest ->
                                    Text(
                                        text = "Strongest: ${strongest.subject}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    ReportCardExporter.exportStudentPdfReport(
                                        context = context,
                                        student = student,
                                        attempts = attempts,
                                        answers = answers,
                                    ).onFailure {
                                        onShowMessage("PDF export failed: ${it.localizedMessage}")
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("parent_export_pdf_button")
                            ) {
                                Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Export PDF")
                            }
                            OutlinedButton(
                                onClick = {
                                    if (attempts.isEmpty()) {
                                        onShowMessage("No exam attempts available to export.")
                                    } else {
                                        ReportCardExporter.exportCsvReport(
                                            context = context,
                                            title = "Nisha Rawani Progress CSV - ${student.name}",
                                            attempts = attempts,
                                            filePrefix = "NishaRawani_${student.rollNumber}_Progress"
                                        ).onFailure {
                                            onShowMessage("CSV export failed: ${it.localizedMessage}")
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("parent_export_csv_button")
                            ) {
                                Icon(Icons.Filled.TableChart, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Export CSV")
                            }
                        }
                    }
                }
            }

            // Weak Points & Focus Areas
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Warning,
                        contentDescription = "Weak points",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Weak Points & Focus Areas",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            if (weakPoints.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary
                            )
                            Text(
                                text = if (attempts.isEmpty()) "Weak points will appear automatically after your ward completes their first test."
                                else "Excellent consistency! No weak topics below 75% accuracy right now.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }
                }
            } else {
                items(weakPoints, key = { "${it.subject}_${it.topic}" }) { wp ->
                    val isCritical = wp.accuracyPercent < 40.0
                    val fg = if (isCritical) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary
                    val bg = if (isCritical) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.secondaryContainer
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, fg.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("weak_point_card_${wp.topic}")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${wp.subject} • ${wp.topic}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${wp.correctCount} correct out of ${wp.totalCount} questions (${ExamHelpers.formatPercent(wp.accuracyPercent)})",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Surface(color = bg, shape = RoundedCornerShape(14.dp)) {
                                    Text(
                                        text = wp.severityLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = fg,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Text(
                                text = "Tip: ${wp.tip}",
                                style = MaterialTheme.typography.bodySmall,
                                color = fg,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            // Subject Performance Breakdown
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Subject Performance Breakdown",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            if (subjectStats.isEmpty()) {
                item {
                    EmptyStateView(
                        icon = Icons.Filled.TrendingUp,
                        title = "No subject data yet",
                        message = "Once tests are taken, subject-wise progress bars will appear here."
                    )
                }
            } else {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            subjectStats.forEach { sub ->
                                SubjectProgressRow(
                                    subject = sub.subject,
                                    percent = sub.averagePercent,
                                    detail = "${sub.attemptsCount} exam${if (sub.attemptsCount == 1) "" else "s"} • Best: ${ExamHelpers.formatPercent(sub.bestPercent)}",
                                    statusLabel = sub.statusLabel
                                )
                            }
                        }
                    }
                }
            }

            // Score Trend Chart
            if (chronologicalAttempts.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Recent Score Trend",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        ScoreBarChart(
                            labels = chronologicalAttempts.map { it.subject.take(4) },
                            values = chronologicalAttempts.map {
                                if (it.maxScore > 0) ((it.score / it.maxScore) * 100.0).toFloat() else 0f
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp)
                        )
                    }
                }
            }

            // Exam Attempt History
            if (attempts.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Complete Exam History (${attempts.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                items(attempts, key = { it.id }) { att ->
                    val pct = if (att.maxScore > 0) (att.score / att.maxScore) * 100.0 else 0.0
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenAttemptResult(att.id) }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    att.testTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    "${att.subject} • ${ExamHelpers.formatDate(att.submittedAtMillis)} • ${ExamHelpers.formatDurationTaken(att.timeTakenSeconds)}",
                                    style = MaterialTheme.typography.bodySmall,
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
                                    text = "${ExamHelpers.formatPercent(pct)} • Grade ${ExamHelpers.calculateGrade(pct)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (pct >= 60) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
