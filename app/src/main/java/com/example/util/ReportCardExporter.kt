package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.data.AttemptAnswerEntity
import com.example.data.AttemptEntity
import com.example.data.StudentEntity
import java.io.File
import java.io.FileOutputStream

object ReportCardExporter {

    private fun ensureReportsDir(context: Context): File {
        val dir = File(context.cacheDir, "reports")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    private fun shareFile(context: Context, file: File, mimeType: String, title: String) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, "$title — Nisha Rawani Coaching")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, title).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    /**
     * Generates a styled A4 PDF report card for a student (or single exam attempt)
     * branded prominently with "Nisha Rawani Coaching" and launches the Android share sheet.
     */
    fun exportStudentPdfReport(
        context: Context,
        student: StudentEntity,
        attempts: List<AttemptEntity>,
        answers: List<AttemptAnswerEntity>,
        focusAttempt: AttemptEntity? = null,
    ): Result<File> = runCatching {
        val pdf = PdfDocument()
        val pageWidth = 595 // A4 width in points
        val pageHeight = 842 // A4 height in points
        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        val page = pdf.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        val navy = Color.rgb(26, 43, 95)
        val gold = Color.rgb(217, 119, 6)
        val emerald = Color.rgb(15, 118, 110)
        val crimson = Color.rgb(190, 18, 60)
        val slateDark = Color.rgb(15, 23, 42)
        val slateMuted = Color.rgb(71, 85, 105)
        val softBg = Color.rgb(245, 247, 251)
        val softNavy = Color.rgb(227, 233, 250)
        val softGold = Color.rgb(254, 243, 199)
        val softRed = Color.rgb(255, 228, 230)
        val border = Color.rgb(226, 232, 240)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        // Header banner
        paint.color = navy
        canvas.drawRect(0f, 0f, pageWidth.toFloat(), 112f, paint)
        paint.color = gold
        canvas.drawRect(0f, 112f, pageWidth.toFloat(), 118f, paint)

        paint.color = Color.WHITE
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textSize = 24f
        canvas.drawText("NISHA RAWANI", 36f, 48f, paint)

        paint.textSize = 11.5f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        paint.color = Color.rgb(203, 213, 225)
        canvas.drawText("COACHING & TEST SERIES  •  OFFICIAL PERFORMANCE REPORT CARD", 36f, 70f, paint)

        paint.color = Color.rgb(253, 230, 138)
        paint.textSize = 10f
        canvas.drawText(
            if (focusAttempt != null) "Single Exam Report: ${focusAttempt.testTitle}"
            else "Cumulative Student Progress Report",
            36f,
            92f,
            paint
        )

        paint.color = Color.WHITE
        paint.textAlign = Paint.Align.RIGHT
        paint.textSize = 10f
        canvas.drawText("Generated: ${ExamHelpers.formatDate(System.currentTimeMillis())}", pageWidth - 36f, 46f, paint)
        canvas.drawText("Roll No: ${student.rollNumber}", pageWidth - 36f, 66f, paint)
        paint.textAlign = Paint.Align.LEFT

        // Student info box
        var y = 138f
        paint.color = softBg
        canvas.drawRoundRect(RectF(36f, y, pageWidth - 36f, y + 66f), 10f, 10f, paint)
        paint.style = Paint.Style.STROKE
        paint.color = border
        paint.strokeWidth = 1f
        canvas.drawRoundRect(RectF(36f, y, pageWidth - 36f, y + 66f), 10f, 10f, paint)
        paint.style = Paint.Style.FILL

        paint.color = slateDark
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textSize = 15f
        canvas.drawText(student.name, 52f, y + 26f, paint)

        paint.color = slateMuted
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        paint.textSize = 10.5f
        canvas.drawText("Batch: ${student.batch}", 52f, y + 48f, paint)
        canvas.drawText("Parent / Guardian: ${student.parentName}", 260f, y + 48f, paint)
        canvas.drawText("Roll No: ${student.rollNumber}", 260f, y + 26f, paint)

        val scopedAttempts = if (focusAttempt != null) listOf(focusAttempt) else attempts
        val avgPct = if (scopedAttempts.isNotEmpty()) {
            scopedAttempts.map { if (it.maxScore > 0) (it.score / it.maxScore) * 100.0 else 0.0 }.average()
        } else 0.0
        val bestPct = scopedAttempts.maxOfOrNull {
            if (it.maxScore > 0) (it.score / it.maxScore) * 100.0 else 0.0
        } ?: 0.0
        val grade = ExamHelpers.calculateGrade(avgPct)

        // 4 KPI Summary boxes
        y += 84f
        val boxGap = 10f
        val boxW = (pageWidth - 72f - boxGap * 3) / 4f
        val kpis = listOf(
            Triple("TESTS TAKEN", "${scopedAttempts.size}", navy),
            Triple("AVG SCORE", ExamHelpers.formatPercent(avgPct), emerald),
            Triple("BEST SCORE", ExamHelpers.formatPercent(bestPct), gold),
            Triple("OVERALL GRADE", grade, navy),
        )
        kpis.forEachIndexed { idx, (label, value, color) ->
            val x = 36f + idx * (boxW + boxGap)
            paint.color = if (idx == 1) softBg else if (idx == 2) softGold else softNavy
            canvas.drawRoundRect(RectF(x, y, x + boxW, y + 58f), 8f, 8f, paint)
            paint.color = slateMuted
            paint.textSize = 8.5f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText(label, x + 12f, y + 19f, paint)
            paint.color = color
            paint.textSize = 18f
            canvas.drawText(value, x + 12f, y + 44f, paint)
        }

        // Subject-wise Performance
        y += 80f
        paint.color = navy
        paint.textSize = 13f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Subject Performance Breakdown", 36f, y, paint)
        y += 10f
        paint.color = gold
        canvas.drawRect(36f, y, 120f, y + 2.5f, paint)
        y += 18f

        val subjectStats = ExamHelpers.computeSubjectPerformance(scopedAttempts, answers)
        if (subjectStats.isEmpty()) {
            paint.color = slateMuted
            paint.textSize = 10.5f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            canvas.drawText("No completed tests recorded yet.", 36f, y + 8f, paint)
            y += 28f
        } else {
            subjectStats.take(6).forEach { sub ->
                paint.color = slateDark
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                paint.textSize = 10.5f
                canvas.drawText(sub.subject, 36f, y + 10f, paint)

                // Progress track
                val barX = 165f
                val barW = 280f
                paint.color = border
                canvas.drawRoundRect(RectF(barX, y + 2f, barX + barW, y + 12f), 5f, 5f, paint)
                val fillColor = when {
                    sub.averagePercent >= 80.0 -> emerald
                    sub.averagePercent >= 60.0 -> gold
                    else -> crimson
                }
                paint.color = fillColor
                val filledW = ((sub.averagePercent / 100.0).coerceIn(0.0, 1.0) * barW).toFloat()
                canvas.drawRoundRect(RectF(barX, y + 2f, barX + filledW, y + 12f), 5f, 5f, paint)

                paint.color = fillColor
                paint.textSize = 10f
                canvas.drawText(
                    "${ExamHelpers.formatPercent(sub.averagePercent)} (${sub.statusLabel})",
                    barX + barW + 12f,
                    y + 10f,
                    paint
                )
                y += 24f
            }
        }

        // Weak Points & Focus Areas
        y += 14f
        val weakPoints = ExamHelpers.computeWeakPoints(answers)
        paint.color = crimson
        paint.textSize = 13f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Weak Points & Focus Recommendations", 36f, y, paint)
        y += 10f
        paint.color = crimson
        canvas.drawRect(36f, y, 120f, y + 2.5f, paint)
        y += 14f

        if (weakPoints.isEmpty()) {
            paint.color = emerald
            paint.textSize = 10.5f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            canvas.drawText("Great work! No critical weak topics identified below 75% accuracy.", 36f, y + 12f, paint)
            y += 28f
        } else {
            weakPoints.take(4).forEach { wp ->
                paint.color = softRed
                canvas.drawRoundRect(RectF(36f, y, pageWidth - 36f, y + 36f), 6f, 6f, paint)
                paint.color = crimson
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                paint.textSize = 10f
                canvas.drawText(
                    "${wp.subject} • ${wp.topic} — ${ExamHelpers.formatPercent(wp.accuracyPercent)} (${wp.correctCount}/${wp.totalCount})",
                    48f,
                    y + 14f,
                    paint
                )
                paint.color = slateDark
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                paint.textSize = 9.2f
                canvas.drawText(wp.tip, 48f, y + 28f, paint)
                y += 42f
            }
        }

        // Detailed Exam History Table
        y += 16f
        paint.color = navy
        paint.textSize = 13f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Exam Attempt History", 36f, y, paint)
        y += 10f
        paint.color = gold
        canvas.drawRect(36f, y, 120f, y + 2.5f, paint)
        y += 16f

        // Table Header
        paint.color = navy
        canvas.drawRect(36f, y, pageWidth - 36f, y + 22f, paint)
        paint.color = Color.WHITE
        paint.textSize = 9.2f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Test Name", 44f, y + 15f, paint)
        canvas.drawText("Subject", 225f, y + 15f, paint)
        canvas.drawText("Date", 315f, y + 15f, paint)
        canvas.drawText("Score", 405f, y + 15f, paint)
        canvas.drawText("Acc.", 468f, y + 15f, paint)
        canvas.drawText("Time", 514f, y + 15f, paint)
        y += 22f

        scopedAttempts.take(10).forEachIndexed { idx, att ->
            if (y > pageHeight - 95f) return@forEachIndexed
            if (idx % 2 == 1) {
                paint.color = softBg
                canvas.drawRect(36f, y, pageWidth - 36f, y + 22f, paint)
            }
            paint.color = slateDark
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            paint.textSize = 8.8f
            canvas.drawText(att.testTitle.take(28), 44f, y + 14f, paint)
            canvas.drawText(att.subject.take(14), 225f, y + 14f, paint)
            canvas.drawText(ExamHelpers.formatDate(att.submittedAtMillis), 315f, y + 14f, paint)
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText("${ExamHelpers.formatScore(att.score)}/${ExamHelpers.formatScore(att.maxScore)}", 405f, y + 14f, paint)
            canvas.drawText(ExamHelpers.formatPercent(att.accuracyPercent), 468f, y + 14f, paint)
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            canvas.drawText(ExamHelpers.formatDurationTaken(att.timeTakenSeconds), 514f, y + 14f, paint)
            y += 22f
            paint.color = border
            canvas.drawLine(36f, y, pageWidth - 36f, y, paint)
        }

        // Signature footer
        val footerY = pageHeight - 54f
        paint.color = border
        canvas.drawLine(36f, footerY - 12f, pageWidth - 36f, footerY - 12f, paint)
        paint.color = slateMuted
        paint.textSize = 9f
        canvas.drawText("Nisha Rawani Coaching  •  Computer-Generated Official Report Card", 36f, footerY + 6f, paint)
        paint.textAlign = Paint.Align.RIGHT
        paint.color = navy
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Authorized Signatory: Nisha Rawani", pageWidth - 36f, footerY + 6f, paint)

        pdf.finishPage(page)

        val fileName = "NishaRawani_Report_${student.rollNumber}_${System.currentTimeMillis()}.pdf"
        val file = File(ensureReportsDir(context), fileName)
        FileOutputStream(file).use { out -> pdf.writeTo(out) }
        pdf.close()

        shareFile(context, file, "application/pdf", "Report Card - ${student.name} (${student.rollNumber})")
        file
    }

    /**
     * Exports a CSV summary for a single student or the entire coaching class.
     */
    fun exportCsvReport(
        context: Context,
        title: String,
        attempts: List<AttemptEntity>,
        filePrefix: String,
    ): Result<File> = runCatching {
        val sb = StringBuilder()
        sb.appendLine("Coaching,Roll No,Student Name,Test Title,Subject,Score,Max Score,Percentage,Grade,Correct,Wrong,Unattempted,Time Taken,Date")
        attempts.forEach { a ->
            val pct = if (a.maxScore > 0) (a.score / a.maxScore) * 100.0 else 0.0
            val grade = ExamHelpers.calculateGrade(pct)
            val row = listOf(
                "Nisha Rawani",
                a.rollNumber,
                csvEscape(a.studentName),
                csvEscape(a.testTitle),
                csvEscape(a.subject),
                ExamHelpers.formatScore(a.score),
                ExamHelpers.formatScore(a.maxScore),
                ExamHelpers.formatPercent(pct),
                grade,
                a.correctCount.toString(),
                a.wrongCount.toString(),
                a.unattemptedCount.toString(),
                ExamHelpers.formatDurationTaken(a.timeTakenSeconds),
                csvEscape(ExamHelpers.formatDateTime(a.submittedAtMillis)),
            ).joinToString(",")
            sb.appendLine(row)
        }
        val file = File(ensureReportsDir(context), "${filePrefix}_${System.currentTimeMillis()}.csv")
        file.writeText(sb.toString())
        shareFile(context, file, "text/csv", title)
        file
    }

    private fun csvEscape(value: String): String {
        val escaped = value.replace("\"", "\"\"")
        return if (escaped.contains(",") || escaped.contains("\"") || escaped.contains("\n")) {
            "\"$escaped\""
        } else {
            escaped
        }
    }
}
