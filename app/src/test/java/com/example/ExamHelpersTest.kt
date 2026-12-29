package com.example

import com.example.data.AttemptAnswerEntity
import com.example.data.QuestionEntity
import com.example.util.ExamHelpers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExamHelpersTest {

    @Test
    fun dateLockingAllowsTodayAndPastAndBlocksFuture() {
        val today = ExamHelpers.addDaysFromToday(0)
        val yesterday = ExamHelpers.addDaysFromToday(-1)
        val tomorrow = ExamHelpers.addDaysFromToday(1)
        val nextWeek = ExamHelpers.addDaysFromToday(7)

        assertTrue(ExamHelpers.isTestUnlocked(today))
        assertTrue(ExamHelpers.isTestUnlocked(yesterday))
        assertFalse(ExamHelpers.isTestUnlocked(tomorrow))
        assertEquals(1, ExamHelpers.daysUntilUnlock(tomorrow))
        assertEquals(7, ExamHelpers.daysUntilUnlock(nextWeek))
    }

    @Test
    fun generatedPasswordsHaveExpectedFormatAndVariation() {
        val p1 = ExamHelpers.generateExamPassword()
        val p2 = ExamHelpers.generateExamPassword()
        assertTrue(p1.startsWith("NR-") && p1.length == 9)
        assertTrue(p2.startsWith("NR-") && p2.length == 9)
        assertNotEquals(p1, p2)
    }

    @Test
    fun shuffledOptionsPreserveCorrectAnswerMapping() {
        val sampleQuestions = listOf(
            QuestionEntity(
                id = 1,
                testId = 10,
                subject = "Math",
                topic = "Calculus",
                prompt = "d/dx sin(x)?",
                optionA = "cos(x)",
                optionB = "-cos(x)",
                optionC = "tan(x)",
                optionD = "-sin(x)",
                correctOptionIndex = 0,
            ),
            QuestionEntity(
                id = 2,
                testId = 10,
                subject = "Math",
                topic = "Vectors",
                prompt = "Perpendicular dot product?",
                optionA = "1",
                optionB = "-1",
                optionC = "0",
                optionD = "2",
                correctOptionIndex = 2,
            ),
        )

        val shuffled = ExamHelpers.prepareShuffledExam(
            questions = sampleQuestions,
            seed = 987654L,
            shuffleQuestions = true,
            shuffleOptions = true,
        )

        assertEquals(2, shuffled.size)
        shuffled.forEach { item ->
            val displayedCorrectIdx = item.displayedCorrectIndex()
            val expectedCorrectText = item.question.optionsList()[item.question.correctOptionIndex]
            assertEquals(expectedCorrectText, item.displayedOptions()[displayedCorrectIdx])
            assertEquals(4, item.optionOriginalIndices.toSet().size)
        }
    }

    @Test
    fun weakPointsIdentifiedAndSortedLowestFirst() {
        val answers = listOf(
            AttemptAnswerEntity(attemptId = 1, questionId = 1, topic = "Optics", subject = "Physics", selectedOriginalIndex = 0, correctOriginalIndex = 0, isCorrect = true),
            AttemptAnswerEntity(attemptId = 1, questionId = 2, topic = "Optics", subject = "Physics", selectedOriginalIndex = 0, correctOriginalIndex = 0, isCorrect = true),
            AttemptAnswerEntity(attemptId = 1, questionId = 3, topic = "Rotation", subject = "Physics", selectedOriginalIndex = 1, correctOriginalIndex = 0, isCorrect = false),
            AttemptAnswerEntity(attemptId = 1, questionId = 4, topic = "Rotation", subject = "Physics", selectedOriginalIndex = 2, correctOriginalIndex = 0, isCorrect = false),
            AttemptAnswerEntity(attemptId = 1, questionId = 5, topic = "Vectors", subject = "Math", selectedOriginalIndex = 0, correctOriginalIndex = 0, isCorrect = true),
            AttemptAnswerEntity(attemptId = 1, questionId = 6, topic = "Vectors", subject = "Math", selectedOriginalIndex = 1, correctOriginalIndex = 0, isCorrect = false),
        )

        val weak = ExamHelpers.computeWeakPoints(answers)
        assertEquals(2, weak.size)
        assertEquals("Rotation", weak[0].topic)
        assertEquals(0.0, weak[0].accuracyPercent, 0.01)
        assertEquals("Critical", weak[0].severityLabel)
        assertEquals("Vectors", weak[1].topic)
        assertEquals(50.0, weak[1].accuracyPercent, 0.01)
    }
}
