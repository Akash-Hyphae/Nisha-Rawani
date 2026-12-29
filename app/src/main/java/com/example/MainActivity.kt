package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.AppScreen
import com.example.ui.MainViewModel
import com.example.ui.ReturnTarget
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ExamRunnerScreen
import com.example.ui.screens.ParentDashboardScreen
import com.example.ui.screens.ResultScreen
import com.example.ui.screens.StudentDashboardScreen
import com.example.ui.screens.TeacherDashboardScreen
import com.example.ui.screens.TeacherQuestionsScreen
import com.example.ui.theme.NishaRawaniTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NishaRawaniTheme {
                NishaRawaniApp()
            }
        }
    }
}

@Composable
fun NishaRawaniApp(
    viewModel: MainViewModel = viewModel(),
) {
    val screen by viewModel.screen.collectAsStateWithLifecycle()
    val students by viewModel.students.collectAsStateWithLifecycle()
    val tests by viewModel.tests.collectAsStateWithLifecycle()
    val allQuestions by viewModel.allQuestions.collectAsStateWithLifecycle()
    val allAttempts by viewModel.allAttempts.collectAsStateWithLifecycle()
    val allAnswers by viewModel.allAnswers.collectAsStateWithLifecycle()
    val activeStudent by viewModel.activeStudent.collectAsStateWithLifecycle()
    val activeExam by viewModel.activeExam.collectAsStateWithLifecycle()
    val attemptDetail by viewModel.attemptDetail.collectAsStateWithLifecycle()
    val authError by viewModel.authError.collectAsStateWithLifecycle()
    val authLoading by viewModel.authLoading.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(toastMessage) {
        val msg = toastMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when (val current = screen) {
            AppScreen.Auth -> {
                AuthScreen(
                    sampleStudents = students,
                    authError = authError,
                    isLoading = authLoading,
                    onClearError = viewModel::clearAuthError,
                    onStudentLogin = viewModel::loginAsStudent,
                    onTeacherLogin = viewModel::loginAsTeacher,
                    onParentLogin = viewModel::loginAsParent,
                )
            }
            is AppScreen.StudentDashboard -> {
                val student = students.firstOrNull { it.id == current.studentId } ?: activeStudent
                if (student != null) {
                    val myAttempts = remember(allAttempts, student.id) {
                        allAttempts.filter { it.studentId == student.id }
                    }
                    val myAttemptIds = remember(myAttempts) { myAttempts.map { it.id }.toSet() }
                    val myAnswers = remember(allAnswers, myAttemptIds) {
                        allAnswers.filter { it.attemptId in myAttemptIds }
                    }
                    StudentDashboardScreen(
                        student = student,
                        tests = tests,
                        questions = allQuestions,
                        attempts = myAttempts,
                        answers = myAnswers,
                        onStartExamWithPassword = { test, enteredPwd ->
                            viewModel.startExamAfterGate(test, student, enteredPwd)
                        },
                        onOpenAttemptResult = { attemptId ->
                            viewModel.openAttemptResult(attemptId, ReturnTarget.STUDENT)
                        },
                        onShowMessage = viewModel::showToast,
                        onLogout = viewModel::logout,
                    )
                } else {
                    LaunchedEffect(current.studentId) { viewModel.logout() }
                }
            }
            is AppScreen.ExamRunner -> {
                val exam = activeExam
                if (exam != null) {
                    ExamRunnerScreen(
                        examState = exam,
                        onSelectAnswer = viewModel::selectAnswer,
                        onClearAnswer = viewModel::clearAnswer,
                        onToggleReview = viewModel::toggleMarkForReview,
                        onJumpToQuestion = viewModel::jumpToQuestion,
                        onSubmitExam = { viewModel.submitActiveExam(autoSubmitted = false) },
                        onCancelExam = viewModel::cancelActiveExam,
                    )
                }
            }
            is AppScreen.ResultView -> {
                val detail = attemptDetail
                if (detail != null) {
                    val targetStudent = students.firstOrNull { it.id == detail.attempt.studentId }
                    ResultScreen(
                        detail = detail,
                        student = targetStudent,
                        onBack = { viewModel.navigateBackFromResult(current.returnTo) },
                        onShowMessage = viewModel::showToast,
                    )
                } else {
                    LaunchedEffect(current.attemptId) { viewModel.navigateBackFromResult(current.returnTo) }
                }
            }
            AppScreen.TeacherDashboard -> {
                TeacherDashboardScreen(
                    students = students,
                    tests = tests,
                    questions = allQuestions,
                    attempts = allAttempts,
                    allAnswers = allAnswers,
                    onCreateTest = { title, subject, desc, dur, unlockMillis, marks, neg, shufQ, shufO ->
                        viewModel.createOrUpdateTest(
                            existing = null,
                            title = title,
                            subject = subject,
                            description = desc,
                            durationMinutes = dur,
                            unlockDateMillis = unlockMillis,
                            marksPerQuestion = marks,
                            negativeMarks = neg,
                            shuffleQuestions = shufQ,
                            shuffleOptions = shufO,
                            isPublished = true,
                        )
                    },
                    onUpdateUnlockDate = viewModel::updateTestUnlockDate,
                    onDeleteTest = viewModel::deleteTest,
                    onOpenTestQuestions = viewModel::navigateToTeacherTestQuestions,
                    onAddStudent = viewModel::addStudent,
                    onRegenerateExamPassword = viewModel::regenerateStudentExamPassword,
                    onRegenerateParentCode = viewModel::regenerateParentAccessCode,
                    onDeleteStudent = viewModel::deleteStudent,
                    onOpenAttemptResult = { attemptId ->
                        viewModel.openAttemptResult(attemptId, ReturnTarget.TEACHER)
                    },
                    onUpdatePin = viewModel::updateTeacherPin,
                    onShowMessage = viewModel::showToast,
                    onLogout = viewModel::logout,
                )
            }
            is AppScreen.TeacherTestQuestions -> {
                val test = tests.firstOrNull { it.id == current.testId }
                if (test != null) {
                    val testQuestions = remember(allQuestions, test.id) {
                        allQuestions.filter { it.testId == test.id }
                    }
                    TeacherQuestionsScreen(
                        test = test,
                        questions = testQuestions,
                        onAddQuestion = { topic, prompt, a, b, c, d, correct, exp ->
                            viewModel.addQuestionToTest(test, topic, prompt, a, b, c, d, correct, exp)
                        },
                        onDeleteQuestion = viewModel::deleteQuestion,
                        onBack = viewModel::navigateBackToTeacherDashboard,
                    )
                } else {
                    LaunchedEffect(current.testId) { viewModel.navigateBackToTeacherDashboard() }
                }
            }
            is AppScreen.ParentDashboard -> {
                val student = students.firstOrNull { it.id == current.studentId } ?: activeStudent
                if (student != null) {
                    val myAttempts = remember(allAttempts, student.id) {
                        allAttempts.filter { it.studentId == student.id }
                    }
                    val myAttemptIds = remember(myAttempts) { myAttempts.map { it.id }.toSet() }
                    val myAnswers = remember(allAnswers, myAttemptIds) {
                        allAnswers.filter { it.attemptId in myAttemptIds }
                    }
                    ParentDashboardScreen(
                        student = student,
                        attempts = myAttempts,
                        answers = myAnswers,
                        onOpenAttemptResult = { attemptId ->
                            viewModel.openAttemptResult(attemptId, ReturnTarget.PARENT)
                        },
                        onShowMessage = viewModel::showToast,
                        onLogout = viewModel::logout,
                    )
                } else {
                    LaunchedEffect(current.studentId) { viewModel.logout() }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp)
        )
    }
}
