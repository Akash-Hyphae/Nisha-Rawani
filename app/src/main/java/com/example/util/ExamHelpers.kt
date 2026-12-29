package com.example.util

import com.example.data.AttemptAnswerEntity
import com.example.data.AttemptEntity
import com.example.data.QuestionEntity
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.random.Random

object ExamHelpers {
    private val passwordChars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
    private val secureRandom = SecureRandom()

    /**
     * Generates a clean, unambiguous per-student exam password like "NR-K7M2P9".
     */
    fun generateExamPassword(): String {
        val code = buildString {
            repeat(6) {
                append(passwordChars[secureRandom.nextInt(passwordChars.length)])
            }
        }
        return "NR-$code"
    }

    /**
     * Generates a 6-character parent access code like "P4M8K2".
     */
    fun generateParentCode(): String {
        return buildString {
            repeat(6) {
                append(passwordChars[secureRandom.nextInt(passwordChars.length)])
            }
        }
    }

    /**
     * Normalizes a timestamp to local midnight (00:00:00.000) for date-lock comparisons.
     */
    fun startOfDayMillis(timeMillis: Long): Long {
        val cal = Calendar.getInstance()
        cal.timeInMillis = timeMillis
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    fun isTestUnlocked(unlockDateMillis: Long, nowMillis: Long = System.currentTimeMillis()): Boolean {
        return startOfDayMillis(nowMillis) >= startOfDayMillis(unlockDateMillis)
    }

    fun daysUntilUnlock(unlockDateMillis: Long, nowMillis: Long = System.currentTimeMillis()): Int {
        val diff = startOfDayMillis(unlockDateMillis) - startOfDayMillis(nowMillis)
        if (diff <= 0L) return 0
        return max(1, TimeUnit.MILLISECONDS.toDays(diff).toInt())
    }

    fun addDaysFromToday(days: Int): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        cal.add(Calendar.DAY_OF_YEAR, days)
        return cal.timeInMillis
    }

    fun formatDate(millis: Long): String {
        return SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(millis))
    }

    fun formatDateTime(millis: Long): String {
        return SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(millis))
    }

    fun formatTimer(remainingSeconds: Int): String {
        val safe = remainingSeconds.coerceAtLeast(0)
        val hours = safe / 3600
        val mins = (safe % 3600) / 60
        val secs = safe % 60
        return if (hours > 0) {
            String.format(Locale.US, "%02d:%02d:%02d", hours, mins, secs)
        } else {
            String.format(Locale.US, "%02d:%02d", mins, secs)
        }
    }

    fun formatDurationTaken(seconds: Int): String {
        val mins = seconds / 60
        val secs = seconds % 60
        return if (mins > 0) "${mins}m ${secs}s" else "${secs}s"
    }

    fun calculateGrade(percent: Double): String = when {
        percent >= 90.0 -> "A+"
        percent >= 80.0 -> "A"
        percent >= 70.0 -> "B+"
        percent >= 60.0 -> "B"
        percent >= 50.0 -> "C"
        percent >= 35.0 -> "D"
        else -> "F"
    }

    /**
     * Deterministic shuffle of questions and each question's options using an attempt-specific seed
     * so every student gets a different order while preserving exact original-index mapping for grading.
     */
    data class ShuffledQuestionItem(
        val question: QuestionEntity,
        // Maps displayed position (0..3) -> original option index (0..3)
        val optionOriginalIndices: List<Int>,
    ) {
        fun displayedOptions(): List<String> {
            val all = question.optionsList()
            return optionOriginalIndices.map { all[it] }
        }

        fun displayedCorrectIndex(): Int {
            return optionOriginalIndices.indexOf(question.correctOptionIndex)
        }
    }

    fun prepareShuffledExam(
        questions: List<QuestionEntity>,
        seed: Long,
        shuffleQuestions: Boolean,
        shuffleOptions: Boolean,
    ): List<ShuffledQuestionItem> {
        val orderedQuestions = if (shuffleQuestions) {
            questions.shuffled(Random(seed))
        } else {
            questions
        }
        return orderedQuestions.map { q ->
            val indices = listOf(0, 1, 2, 3)
            val shuffledIndices = if (shuffleOptions) {
                indices.shuffled(Random(seed + q.id * 31L + 17L))
            } else {
                indices
            }
            ShuffledQuestionItem(question = q, optionOriginalIndices = shuffledIndices)
        }
    }

    data class SubjectPerformance(
        val subject: String,
        val averagePercent: Double,
        val attemptsCount: Int,
        val bestPercent: Double,
        val correctTotal: Int,
        val questionsTotal: Int,
    ) {
        val statusLabel: String
            get() = when {
                averagePercent >= 80.0 -> "Strong"
                averagePercent >= 60.0 -> "Steady"
                else -> "Weak"
            }
    }

    data class TopicWeakPoint(
        val subject: String,
        val topic: String,
        val accuracyPercent: Double,
        val correctCount: Int,
        val totalCount: Int,
    ) {
        val severityLabel: String
            get() = when {
                accuracyPercent < 40.0 -> "Critical"
                accuracyPercent < 65.0 -> "Needs Work"
                else -> "Review"
            }

        val tip: String
            get() = when {
                accuracyPercent < 40.0 -> "Revisit fundamentals & solve 15 practice MCQs on $topic."
                accuracyPercent < 65.0 -> "Review mistakes on $topic and take a timed revision quiz."
                else -> "Solid progress — do a quick formula recap on $topic."
            }
    }

    fun computeSubjectPerformance(
        attempts: List<AttemptEntity>,
        answers: List<AttemptAnswerEntity>,
    ): List<SubjectPerformance> {
        if (attempts.isEmpty()) return emptyList()
        val grouped = attempts.groupBy { it.subject }
        val answersBySubject = answers.groupBy { it.subject }
        return grouped.map { (subject, list) ->
            val pcts = list.map { if (it.maxScore > 0) (it.score / it.maxScore) * 100.0 else 0.0 }
            val subAnswers = answersBySubject[subject].orEmpty()
            SubjectPerformance(
                subject = subject,
                averagePercent = pcts.average().coerceIn(0.0, 100.0),
                attemptsCount = list.size,
                bestPercent = (pcts.maxOrNull() ?: 0.0).coerceIn(0.0, 100.0),
                correctTotal = subAnswers.count { it.isCorrect },
                questionsTotal = subAnswers.size,
            )
        }.sortedByDescending { it.averagePercent }
    }

    fun computeWeakPoints(answers: List<AttemptAnswerEntity>): List<TopicWeakPoint> {
        if (answers.isEmpty()) return emptyList()
        return answers
            .groupBy { it.subject to it.topic }
            .map { (key, list) ->
                val correct = list.count { it.isCorrect }
                val total = list.size
                val acc = if (total > 0) (correct * 100.0 / total) else 0.0
                TopicWeakPoint(
                    subject = key.first,
                    topic = key.second,
                    accuracyPercent = acc,
                    correctCount = correct,
                    totalCount = total,
                )
            }
            .filter { it.accuracyPercent < 75.0 }
            .sortedBy { it.accuracyPercent }
    }

    fun formatPercent(value: Double): String {
        return "${value.roundToInt()}%"
    }

    fun formatScore(score: Double): String {
        return if (score % 1.0 == 0.0) {
            score.toInt().toString()
        } else {
            String.format(Locale.US, "%.1f", score)
        }
    }
}
