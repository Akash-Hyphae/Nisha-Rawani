package com.example.data

import com.example.util.ExamHelpers
import kotlinx.coroutines.flow.Flow

class CoachingRepository(private val dao: AppDao) {

    suspend fun ensureSeeded() {
        SeedData.populateIfNeeded(dao)
    }

    // Config
    fun observeConfig(): Flow<AppConfigEntity?> = dao.observeConfig()

    suspend fun verifyTeacherPin(pin: String): Boolean {
        val cfg = dao.getConfigOnce()
        val expected = cfg?.teacherPin ?: "1234"
        return pin.trim() == expected
    }

    suspend fun updateTeacherPin(newPin: String) {
        val cfg = dao.getConfigOnce() ?: AppConfigEntity()
        dao.upsertConfig(cfg.copy(teacherPin = newPin.trim()))
    }

    // Students
    fun observeAllStudents(): Flow<List<StudentEntity>> = dao.observeAllStudents()

    fun observeStudentById(studentId: Long): Flow<StudentEntity?> = dao.observeStudentById(studentId)

    suspend fun authenticateStudent(rollNumber: String, password: String): StudentEntity? {
        val student = dao.findStudentByRoll(rollNumber.trim()) ?: return null
        return if (student.examPassword.equals(password.trim(), ignoreCase = true)) {
            student
        } else {
            null
        }
    }

    suspend fun authenticateParent(rollNumber: String, parentCode: String): StudentEntity? {
        val student = dao.findStudentByRoll(rollNumber.trim()) ?: return null
        return if (student.parentCode.equals(parentCode.trim(), ignoreCase = true)) {
            student
        } else {
            null
        }
    }

    suspend fun createStudent(
        name: String,
        rollNumber: String,
        batch: String,
        parentName: String,
        customExamPassword: String? = null,
    ): Result<StudentEntity> = try {
        val cleanRoll = rollNumber.trim().uppercase()
        require(name.isNotBlank()) { "Student name is required" }
        require(cleanRoll.isNotBlank()) { "Roll number is required" }
        val existing = dao.findStudentByRoll(cleanRoll)
        if (existing != null) {
            Result.failure(IllegalArgumentException("Roll number $cleanRoll already exists"))
        } else {
            val entity = StudentEntity(
                name = name.trim(),
                rollNumber = cleanRoll,
                batch = batch.trim().ifBlank { "Class 12 Science" },
                examPassword = customExamPassword?.trim()?.uppercase()?.ifBlank { null }
                    ?: ExamHelpers.generateExamPassword(),
                parentName = parentName.trim().ifBlank { "Parent of ${name.trim()}" },
                parentCode = ExamHelpers.generateParentCode(),
            )
            val id = dao.insertStudent(entity)
            Result.success(entity.copy(id = id))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun regenerateStudentPassword(student: StudentEntity): StudentEntity {
        val updated = student.copy(examPassword = ExamHelpers.generateExamPassword())
        dao.updateStudent(updated)
        return updated
    }

    suspend fun regenerateParentCode(student: StudentEntity): StudentEntity {
        val updated = student.copy(parentCode = ExamHelpers.generateParentCode())
        dao.updateStudent(updated)
        return updated
    }

    suspend fun deleteStudent(student: StudentEntity) = dao.deleteStudent(student)

    // Tests
    fun observeAllTests(): Flow<List<TestEntity>> = dao.observeAllTests()
    fun observePublishedTests(): Flow<List<TestEntity>> = dao.observePublishedTests()
    suspend fun getTestById(testId: Long): TestEntity? = dao.getTestById(testId)

    suspend fun createTest(test: TestEntity): Long = dao.insertTest(test)
    suspend fun updateTest(test: TestEntity) = dao.updateTest(test)
    suspend fun deleteTest(test: TestEntity) = dao.deleteTest(test)

    // Questions
    fun observeAllQuestions(): Flow<List<QuestionEntity>> = dao.observeAllQuestions()
    fun observeQuestionsForTest(testId: Long): Flow<List<QuestionEntity>> =
        dao.observeQuestionsForTest(testId)

    suspend fun getQuestionsForTestOnce(testId: Long): List<QuestionEntity> =
        dao.getQuestionsForTestOnce(testId)

    suspend fun addQuestion(question: QuestionEntity): Long = dao.insertQuestion(question)
    suspend fun deleteQuestion(question: QuestionEntity) = dao.deleteQuestion(question)

    // Attempts & Instant Result Grading
    fun observeAllAttempts(): Flow<List<AttemptEntity>> = dao.observeAllAttempts()
    fun observeAttemptsForStudent(studentId: Long): Flow<List<AttemptEntity>> =
        dao.observeAttemptsForStudent(studentId)

    fun observeAllAttemptAnswers(): Flow<List<AttemptAnswerEntity>> = dao.observeAllAttemptAnswers()
    fun observeAnswersForStudent(studentId: Long): Flow<List<AttemptAnswerEntity>> =
        dao.observeAnswersForStudent(studentId)

    suspend fun getAttemptDetails(attemptId: Long): Pair<AttemptEntity?, List<AttemptAnswerEntity>> {
        val attempt = dao.getAttemptById(attemptId)
        val answers = dao.getAnswersForAttemptOnce(attemptId)
        return attempt to answers
    }

    suspend fun submitExamAttempt(
        test: TestEntity,
        student: StudentEntity,
        questions: List<QuestionEntity>,
        selectedOriginalIndexByQuestionId: Map<Long, Int>,
        timeTakenSeconds: Int,
        seedUsed: Long,
    ): AttemptEntity {
        var correct = 0
        var wrong = 0
        var unattempted = 0
        val answerDrafts = mutableListOf<AttemptAnswerEntity>()

        for (q in questions) {
            val chosen = selectedOriginalIndexByQuestionId[q.id] ?: -1
            when {
                chosen == -1 -> {
                    unattempted++
                    answerDrafts.add(
                        AttemptAnswerEntity(
                            attemptId = 0,
                            questionId = q.id,
                            topic = q.topic,
                            subject = q.subject,
                            selectedOriginalIndex = -1,
                            correctOriginalIndex = q.correctOptionIndex,
                            isCorrect = false,
                        )
                    )
                }
                chosen == q.correctOptionIndex -> {
                    correct++
                    answerDrafts.add(
                        AttemptAnswerEntity(
                            attemptId = 0,
                            questionId = q.id,
                            topic = q.topic,
                            subject = q.subject,
                            selectedOriginalIndex = chosen,
                            correctOriginalIndex = q.correctOptionIndex,
                            isCorrect = true,
                        )
                    )
                }
                else -> {
                    wrong++
                    answerDrafts.add(
                        AttemptAnswerEntity(
                            attemptId = 0,
                            questionId = q.id,
                            topic = q.topic,
                            subject = q.subject,
                            selectedOriginalIndex = chosen,
                            correctOriginalIndex = q.correctOptionIndex,
                            isCorrect = false,
                        )
                    )
                }
            }
        }

        val maxScore = questions.size * test.marksPerQuestion
        val rawScore = (correct * test.marksPerQuestion) - (wrong * test.negativeMarks)
        val finalScore = rawScore.coerceAtLeast(0.0)
        val accuracy = if (questions.isNotEmpty()) (correct * 100.0 / questions.size) else 0.0

        val attempt = AttemptEntity(
            testId = test.id,
            testTitle = test.title,
            subject = test.subject,
            studentId = student.id,
            studentName = student.name,
            rollNumber = student.rollNumber,
            score = finalScore,
            maxScore = maxScore,
            correctCount = correct,
            wrongCount = wrong,
            unattemptedCount = unattempted,
            accuracyPercent = accuracy,
            timeTakenSeconds = timeTakenSeconds,
            submittedAtMillis = System.currentTimeMillis(),
            seedUsed = seedUsed,
        )
        val attemptId = dao.insertAttempt(attempt)
        dao.insertAttemptAnswers(answerDrafts.map { it.copy(attemptId = attemptId) })
        return attempt.copy(id = attemptId)
    }
}
