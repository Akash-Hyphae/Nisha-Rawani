package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.StudentEntity
import com.example.ui.AttemptDetailUi
import com.example.ui.components.CoachingBrandBar
import com.example.ui.components.ScoreArcGauge
import com.example.ui.theme.OutfitFontFamily
import com.example.util.ExamHelpers
import com.example.util.ReportCardExporter

@Composable
fun ResultScreen(
    detail: AttemptDetailUi,
    student: StudentEntity?,
    onBack: () -> Unit,
    onShowMessage: (String) -> Unit,
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val attempt = detail.attempt
    val pct = if (attempt.maxScore > 0) (attempt.score / attempt.maxScore) * 100.0 else 0.0
    val grade = ExamHelpers.calculateGrade(pct)
    val accentColor = when {
        pct >= 80.0 -> MaterialTheme.colorScheme.tertiary
        pct >= 50.0 -> MaterialTheme.colorScheme.secondary
        else -> MaterialTheme.colorScheme.error
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CoachingBrandBar(
                subtitle = "Instant Result • ${attempt.testTitle}",
                roleBadge = "Report",
                onBackClick = onBack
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
            // Hero Score Gauge Card
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shadowElevation = 3.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "${attempt.studentName} (${attempt.rollNumber})",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${attempt.subject} • ${ExamHelpers.formatDateTime(attempt.submittedAtMillis)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        ScoreArcGauge(
                            percent = pct,
                            label = "Grade $grade",
                            accentColor = accentColor,
                            modifier = Modifier.size(148.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Score: ${ExamHelpers.formatScore(attempt.score)} / ${ExamHelpers.formatScore(attempt.maxScore)}",
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Time Taken: ${ExamHelpers.formatDurationTaken(attempt.timeTakenSeconds)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ResultMiniPill(
                                label = "Correct",
                                count = "${attempt.correctCount}",
                                color = MaterialTheme.colorScheme.tertiary,
                                bg = MaterialTheme.colorScheme.tertiaryContainer,
                                modifier = Modifier.weight(1f)
                            )
                            ResultMiniPill(
                                label = "Wrong",
                                count = "${attempt.wrongCount}",
                                color = MaterialTheme.colorScheme.error,
                                bg = MaterialTheme.colorScheme.errorContainer,
                                modifier = Modifier.weight(1f)
                            )
                            ResultMiniPill(
                                label = "Skipped",
                                count = "${attempt.unattemptedCount}",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                bg = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Export Report Card Buttons
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            val exportStudent = student ?: StudentEntity(
                                id = attempt.studentId,
                                name = attempt.studentName,
                                rollNumber = attempt.rollNumber,
                                batch = "",
                                examPassword = "",
                                parentName = "Parent",
                                parentCode = ""
                            )
                            ReportCardExporter.exportStudentPdfReport(
                                context = context,
                                student = exportStudent,
                                attempts = listOf(attempt),
                                answers = detail.answers,
                                focusAttempt = attempt,
                            ).onFailure {
                                onShowMessage("Failed to export PDF: ${it.localizedMessage}")
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("result_export_pdf_button")
                    ) {
                        Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Export PDF")
                    }
                    OutlinedButton(
                        onClick = {
                            ReportCardExporter.exportCsvReport(
                                context = context,
                                title = "Result CSV - ${attempt.studentName}",
                                attempts = listOf(attempt),
                                filePrefix = "NishaRawani_${attempt.rollNumber}_${attempt.testId}"
                            ).onFailure {
                                onShowMessage("Failed to export CSV: ${it.localizedMessage}")
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("result_export_csv_button")
                    ) {
                        Icon(Icons.Filled.TableChart, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Export CSV")
                    }
                }
            }

            // Answer Review Section
            item {
                Text(
                    text = "Question-by-Question Review (${detail.answers.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            itemsIndexed(detail.answers, key = { _, a -> a.id }) { idx, ans ->
                val q = detail.questionsById[ans.questionId]
                val options = q?.optionsList().orEmpty()
                val chosenText = if (ans.selectedOriginalIndex in options.indices) options[ans.selectedOriginalIndex] else "Not answered"
                val correctText = if (ans.correctOriginalIndex in options.indices) options[ans.correctOriginalIndex] else "—"
                val statusIcon = when {
                    ans.isCorrect -> Icons.Filled.CheckCircle
                    ans.selectedOriginalIndex == -1 -> Icons.Filled.RemoveCircleOutline
                    else -> Icons.Filled.Cancel
                }
                val statusColor = when {
                    ans.isCorrect -> MaterialTheme.colorScheme.tertiary
                    ans.selectedOriginalIndex == -1 -> MaterialTheme.colorScheme.onSurfaceVariant
                    else -> MaterialTheme.colorScheme.error
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = statusIcon,
                                contentDescription = null,
                                tint = statusColor,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(20.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Q${idx + 1} • ${ans.topic}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = statusColor,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = q?.prompt ?: "Question text unavailable",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Your Answer: $chosenText",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (ans.isCorrect) MaterialTheme.colorScheme.tertiary else statusColor,
                                    fontWeight = FontWeight.SemiBold
                                )
                                if (!ans.isCorrect) {
                                    Text(
                                        text = "Correct Answer: $correctText",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.tertiary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                        if (!q?.explanation.isNullOrBlank()) {
                            Text(
                                text = "Explanation: ${q!!.explanation}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedButton(
                    onClick = onBack,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("result_done_button")
                ) {
                    Text("Back to Dashboard")
                }
            }
        }
    }
}

@Composable
private fun ResultMiniPill(
    label: String,
    count: String,
    color: Color,
    bg: Color,
    modifier: Modifier = Modifier,
) {
    Surface(color = bg, shape = RoundedCornerShape(12.dp), modifier = modifier) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = count,
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = color
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = color
            )
        }
    }
}
