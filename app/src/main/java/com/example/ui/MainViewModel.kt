package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppConfigEntity
import com.example.data.AppDatabase
import com.example.data.AttemptAnswerEntity
import com.example.data.AttemptEntity
import com.example.data.CoachingRepository
import com.example.data.QuestionEntity
import com.example.data.StudentEntity
import com.example.data.TestEntity
import com.example.util.ExamHelpers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class UserRole { STUDENT, TEACHER, PARENT }

sealed interface AppScreen {
    data object Auth : AppScreen
    data class StudentDashboard(val studentId: Long) : AppScreen
    data class ExamRunner(val testId: Long, val studentId: Long) : AppScreen
    data class ResultView(val attemptId: Long, val returnTo: ReturnTarget) : AppScreen
    data object TeacherDashboard : AppScreen
    data class TeacherTestQuestions(val testId: Long) : AppScreen
    data class ParentDashboard(val studentId: Long) : AppScreen
}

enum class ReturnTarget { STUDENT, TEACHER, PARENT }

data class ActiveExamState(
    val test: TestEntity,
    val student: StudentEntity,
    val shuffledItems: List<ExamHelpers.ShuffledQuestionItem>,
    val seedUsed: Long,
    val currentIndex: Int = 0,
    // questionId -> original option index (0..3)
    val selectedOriginalIndexMap: Map<Long, Int> = emptyMap(),
    val markedForReviewIds: Set<Long> = emptySet(),
    val remainingSeconds: Int,
    val totalDurationSeconds: Int,
    val isSubmitting: Boolean = false,
)

data class AttemptDetailUi(
    val attempt: AttemptEntity,
    val answers: List<AttemptAnswerEntity>,
    val questionsById: Map<Long, QuestionEntity>,
)

class MainViewModel @JvmOverloads constructor(
    application: Application,
) : AndroidViewModel(application) {

    private val repository = CoachingRepository(AppDatabase.getInstance(application).appDao())

    private val _screen = MutableStateFlow<AppScreen>(AppScreen.Auth)
    val screen: StateFlow<AppScreen> = _screen.asStateFlow()

    private val _activeStudent = MutableStateFlow<StudentEntity?>(null)
    val activeStudent: StateFlow<StudentEntity?> = _activeStudent.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _authLoading = MutableStateFlow(false)
    val authLoading: StateFlow<Boolean> = _authLoading.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _activeExam = MutableStateFlow<ActiveExamState?>(null)
    val activeExam: StateFlow<ActiveExamState?> = _activeExam.asStateFlow()

    private val _attemptDetail = MutableStateFlow<AttemptDetailUi?>(null)
    val attemptDetail: StateFlow<AttemptDetailUi?> = _attemptDetail.asStateFlow()

    private var timerJob: Job? = null

    val config: StateFlow<AppConfigEntity?> = repository.observeConfig()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val students: StateFlow<List<StudentEntity>> = repository.observeAllStudents()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tests: StateFlow<List<TestEntity>> = repository.observeAllTests()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allQuestions: StateFlow<List<QuestionEntity>> = repository.observeAllQuestions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAttempts: StateFlow<List<AttemptEntity>> = repository.observeAllAttempts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAnswers: StateFlow<List<AttemptAnswerEntity>> = repository.observeAllAttemptAnswers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun clearAuthError() {
        _authError.value = null
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    // ---- Role-Based Authentication ----

    fun loginAsStudent(rollNumber: String, examPassword: String) {
        if (rollNumber.isBlank() || examPassword.isBlank()) {
            _authError.value = "Please enter both Roll Number and Exam Password."
            return
        }
        viewModelScope.launch {
            _authLoading.value = true
            _authError.value = null
            val student = repository.authenticateStudent(rollNumber, examPassword)
            _authLoading.value = false
            if (student != null) {
                _activeStudent.value = student
                _screen.value = AppScreen.StudentDashboard(student.id)
            } else {
                _authError.value = "Invalid Roll Number or Exam Password. Ask Nisha Rawani Coaching for your generated password."
            }
        }
    }

    fun loginAsTeacher(pin: String) {
        if (pin.isBlank()) {
            _authError.value = "Please enter your Teacher Access PIN."
            return
        }
        viewModelScope.launch {
            _authLoading.value = true
            _authError.value = null
            val ok = repository.verifyTeacherPin(pin)
            _authLoading.value = false
            if (ok) {
                _activeStudent.value = null
                _screen.value = AppScreen.TeacherDashboard
            } else {
                _authError.value = "Incorrect Teacher PIN. Default PIN is 1234."
            }
        }
    }

    fun loginAsParent(rollNumber: String, parentCode: String) {
        if (rollNumber.isBlank() || parentCode.isBlank()) {
            _authError.value = "Please enter Student Roll Number and Parent Access Code."
            return
        }
        viewModelScope.launch {
            _authLoading.value = true
            _authError.value = null
            val student = repository.authenticateParent(rollNumber, parentCode)
            _authLoading.value = false
            if (student != null) {
                _activeStudent.value = student
                _screen.value = AppScreen.ParentDashboard(student.id)
            } else {
                _authError.value = "Invalid Roll Number or Parent Access Code."
            }
        }
    }

    fun logout() {
        timerJob?.cancel()
        timerJob = null
        _activeExam.value = null
        _activeStudent.value = null
        _attemptDetail.value = null
        _authError.value = null
        _screen.value = AppScreen.Auth
    }

    // ---- Navigation Helpers ----

    fun navigateToTeacherTestQuestions(testId: Long) {
        _screen.value = AppScreen.TeacherTestQuestions(testId)
    }

    fun navigateBackToTeacherDashboard() {
        _screen.value = AppScreen.TeacherDashboard
    }

    fun navigateBackFromResult(returnTo: ReturnTarget) {
        val currentStudent = _activeStudent.value
        _attemptDetail.value = null
        _screen.value = when (returnTo) {
            ReturnTarget.STUDENT -> currentStudent?.let { AppScreen.StudentDashboard(it.id) } ?: AppScreen.Auth
            ReturnTarget.TEACHER -> AppScreen.TeacherDashboard
            ReturnTarget.PARENT -> currentStudent?.let { AppScreen.ParentDashboard(it.id) } ?: AppScreen.Auth
        }
    }

    fun openAttemptResult(attemptId: Long, returnTo: ReturnTarget) {
        viewModelScope.launch {
            val (attempt, answers) = repository.getAttemptDetails(attemptId)
            if (attempt == null) {
                showToast("Result record not found.")
                return@launch
            }
            val questions = repository.getQuestionsForTestOnce(attempt.testId)
            _attemptDetail.value = AttemptDetailUi(
                attempt = attempt,
                answers = answers,
                questionsById = questions.associateBy { it.id }
            )
            _screen.value = AppScreen.ResultView(attemptId = attempt.id, returnTo = returnTo)
        }
    }

    // ---- Student Exam Execution Engine ----

    fun startExamAfterGate(
        test: TestEntity,
        student: StudentEntity,
        enteredPassword: String,
    ): String? {
        if (!ExamHelpers.isTestUnlocked(test.unlockDateMillis)) {
            return "This exam is locked until ${ExamHelpers.formatDate(test.unlockDateMillis)}."
        }
        if (!student.examPassword.equals(enteredPassword.trim(), ignoreCase = true)) {
            return "Incorrect Exam Password. Use the password issued by your teacher."
        }
        viewModelScope.launch {
            val questions = repository.getQuestionsForTestOnce(test.id)
            if (questions.isEmpty()) {
                showToast("No questions added to this test yet.")
                return@launch
            }
            val attemptSeed = System.currentTimeMillis() xor (student.id * 7919L) xor (test.id * 104729L)
            val shuffledItems = ExamHelpers.prepareShuffledExam(
                questions = questions,
                seed = attemptSeed,
                shuffleQuestions = test.shuffleQuestions,
                shuffleOptions = test.shuffleOptions,
            )
            val durationSec = (test.durationMinutes.coerceAtLeast(1)) * 60
            _activeExam.value = ActiveExamState(
                test = test,
                student = student,
                shuffledItems = shuffledItems,
                seedUsed = attemptSeed,
                currentIndex = 0,
                remainingSeconds = durationSec,
                totalDurationSeconds = durationSec,
            )
            _screen.value = AppScreen.ExamRunner(test.id, student.id)
            startCountdownTimer()
        }
        return null
    }

    private fun startCountdownTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val current = _activeExam.value ?: break
                if (current.isSubmitting) break
                val next = current.remainingSeconds - 1
                if (next <= 0) {
                    _activeExam.update { it?.copy(remainingSeconds = 0) }
                    submitActiveExam(autoSubmitted = true)
                    break
                } else {
                    _activeExam.update { it?.copy(remainingSeconds = next) }
                }
            }
        }
    }

    fun selectAnswer(questionId: Long, originalOptionIndex: Int) {
        _activeExam.update { state ->
            if (state == null || state.isSubmitting) return@update state
            val updatedMap = state.selectedOriginalIndexMap.toMutableMap()
            updatedMap[questionId] = originalOptionIndex
            state.copy(selectedOriginalIndexMap = updatedMap)
        }
    }

    fun clearAnswer(questionId: Long) {
        _activeExam.update { state ->
            if (state == null || state.isSubmitting) return@update state
            val updatedMap = state.selectedOriginalIndexMap.toMutableMap()
            updatedMap.remove(questionId)
            state.copy(selectedOriginalIndexMap = updatedMap)
        }
    }

    fun toggleMarkForReview(questionId: Long) {
        _activeExam.update { state ->
            if (state == null || state.isSubmitting) return@update state
            val updated = state.markedForReviewIds.toMutableSet()
            if (!updated.add(questionId)) updated.remove(questionId)
            state.copy(markedForReviewIds = updated)
        }
    }

    fun jumpToQuestion(index: Int) {
        _activeExam.update { state ->
            if (state == null) return@update null
            val safe = index.coerceIn(0, (state.shuffledItems.size - 1).coerceAtLeast(0))
            state.copy(currentIndex = safe)
        }
    }

    fun cancelActiveExam() {
        timerJob?.cancel()
        timerJob = null
        val studentId = _activeExam.value?.student?.id ?: _activeStudent.value?.id
        _activeExam.value = null
        _screen.value = studentId?.let { AppScreen.StudentDashboard(it) } ?: AppScreen.Auth
    }

    fun submitActiveExam(autoSubmitted: Boolean = false) {
        val state = _activeExam.value ?: return
        if (state.isSubmitting) return
        timerJob?.cancel()
        timerJob = null
        _activeExam.update { it?.copy(isSubmitting = true) }

        viewModelScope.launch {
            val timeTaken = (state.totalDurationSeconds - state.remainingSeconds).coerceAtLeast(1)
            val attempt = repository.submitExamAttempt(
                test = state.test,
                student = state.student,
                questions = state.shuffledItems.map { it.question },
                selectedOriginalIndexByQuestionId = state.selectedOriginalIndexMap,
                timeTakenSeconds = timeTaken,
                seedUsed = state.seedUsed,
            )
            _activeExam.value = null
            if (autoSubmitted) {
                showToast("Time's up! Your exam was auto-submitted.")
            }
            openAttemptResult(attempt.id, ReturnTarget.STUDENT)
        }
    }

    // ---- Teacher Management Actions ----

    fun updateTeacherPin(newPin: String) {
        if (newPin.trim().length < 4) {
            showToast("PIN must be at least 4 digits.")
            return
        }
        viewModelScope.launch {
            repository.updateTeacherPin(newPin)
            showToast("Teacher PIN updated successfully.")
        }
    }

    fun addStudent(name: String, rollNumber: String, batch: String, parentName: String) {
        viewModelScope.launch {
            val result = repository.createStudent(name, rollNumber, batch, parentName)
            result.onSuccess { student ->
                showToast("Added ${student.name} • Password: ${student.examPassword}")
            }.onFailure { err ->
                showToast(err.message ?: "Failed to add student.")
            }
        }
    }

    fun regenerateStudentExamPassword(student: StudentEntity) {
        viewModelScope.launch {
            val updated = repository.regenerateStudentPassword(student)
            showToast("New exam password for ${updated.rollNumber}: ${updated.examPassword}")
        }
    }

    fun regenerateParentAccessCode(student: StudentEntity) {
        viewModelScope.launch {
            val updated = repository.regenerateParentCode(student)
            showToast("New parent code for ${updated.rollNumber}: ${updated.parentCode}")
        }
    }

    fun deleteStudent(student: StudentEntity) {
        viewModelScope.launch {
            repository.deleteStudent(student)
            showToast("Removed ${student.name}.")
        }
    }

    fun createOrUpdateTest(
        existing: TestEntity? = null,
        title: String,
        subject: String,
        description: String,
        durationMinutes: Int,
        unlockDateMillis: Long,
        marksPerQuestion: Double,
        negativeMarks: Double,
        shuffleQuestions: Boolean,
        shuffleOptions: Boolean,
        isPublished: Boolean,
    ) {
        if (title.isBlank() || subject.isBlank()) {
            showToast("Test title and subject are required.")
            return
        }
        viewModelScope.launch {
            if (existing == null) {
                val id = repository.createTest(
                    TestEntity(
                        title = title.trim(),
                        subject = subject.trim(),
                        description = description.trim(),
                        durationMinutes = durationMinutes.coerceIn(1, 300),
                        unlockDateMillis = ExamHelpers.startOfDayMillis(unlockDateMillis),
                        marksPerQuestion = marksPerQuestion.coerceAtLeast(1.0),
                        negativeMarks = negativeMarks.coerceAtLeast(0.0),
                        isPublished = isPublished,
                        shuffleQuestions = shuffleQuestions,
                        shuffleOptions = shuffleOptions,
                    )
                )
                showToast("Test created! Now add questions.")
                navigateToTeacherTestQuestions(id)
            } else {
                repository.updateTest(
                    existing.copy(
                        title = title.trim(),
                        subject = subject.trim(),
                        description = description.trim(),
                        durationMinutes = durationMinutes.coerceIn(1, 300),
                        unlockDateMillis = ExamHelpers.startOfDayMillis(unlockDateMillis),
                        marksPerQuestion = marksPerQuestion.coerceAtLeast(1.0),
                        negativeMarks = negativeMarks.coerceAtLeast(0.0),
                        isPublished = isPublished,
                        shuffleQuestions = shuffleQuestions,
                        shuffleOptions = shuffleOptions,
                    )
                )
                showToast("Test updated.")
            }
        }
    }

    fun updateTestUnlockDate(test: TestEntity, newUnlockDateMillis: Long) {
        viewModelScope.launch {
            val normalized = ExamHelpers.startOfDayMillis(newUnlockDateMillis)
            repository.updateTest(test.copy(unlockDateMillis = normalized))
            showToast("Unlock date updated to ${ExamHelpers.formatDate(normalized)}")
        }
    }

    fun deleteTest(test: TestEntity) {
        viewModelScope.launch {
            repository.deleteTest(test)
            showToast("Deleted test \"${test.title}\".")
        }
    }

    fun addQuestionToTest(
        test: TestEntity,
        topic: String,
        prompt: String,
        optionA: String,
        optionB: String,
        optionC: String,
        optionD: String,
        correctIndex: Int,
        explanation: String,
    ) {
        if (prompt.isBlank() || optionA.isBlank() || optionB.isBlank() || optionC.isBlank() || optionD.isBlank()) {
            showToast("Question text and all 4 options are required.")
            return
        }
        viewModelScope.launch {
            repository.addQuestion(
                QuestionEntity(
                    testId = test.id,
                    subject = test.subject,
                    topic = topic.trim().ifBlank { test.subject },
                    prompt = prompt.trim(),
                    optionA = optionA.trim(),
                    optionB = optionB.trim(),
                    optionC = optionC.trim(),
                    optionD = optionD.trim(),
                    correctOptionIndex = correctIndex.coerceIn(0, 3),
                    explanation = explanation.trim(),
                )
            )
            showToast("Question added (options auto-shuffle per student).")
        }
    }

    fun deleteQuestion(question: QuestionEntity) {
        viewModelScope.launch {
            repository.deleteQuestion(question)
            showToast("Question removed.")
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
