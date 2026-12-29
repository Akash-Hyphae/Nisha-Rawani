package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    // Config
    @Query("SELECT * FROM app_config WHERE id = 1 LIMIT 1")
    fun observeConfig(): Flow<AppConfigEntity?>

    @Query("SELECT * FROM app_config WHERE id = 1 LIMIT 1")
    suspend fun getConfigOnce(): AppConfigEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertConfig(config: AppConfigEntity)

    // Students
    @Query("SELECT * FROM students ORDER BY rollNumber ASC")
    fun observeAllStudents(): Flow<List<StudentEntity>>

    @Query("SELECT * FROM students WHERE UPPER(rollNumber) = UPPER(:rollNumber) LIMIT 1")
    suspend fun findStudentByRoll(rollNumber: String): StudentEntity?

    @Query("SELECT * FROM students WHERE id = :studentId LIMIT 1")
    suspend fun getStudentById(studentId: Long): StudentEntity?

    @Query("SELECT * FROM students WHERE id = :studentId LIMIT 1")
    fun observeStudentById(studentId: Long): Flow<StudentEntity?>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertStudent(student: StudentEntity): Long

    @Update
    suspend fun updateStudent(student: StudentEntity)

    @Delete
    suspend fun deleteStudent(student: StudentEntity)

    @Query("SELECT COUNT(*) FROM students")
    suspend fun getStudentCount(): Int

    // Tests
    @Query("SELECT * FROM tests ORDER BY unlockDateMillis ASC, createdAtMillis DESC")
    fun observeAllTests(): Flow<List<TestEntity>>

    @Query("SELECT * FROM tests WHERE isPublished = 1 ORDER BY unlockDateMillis ASC, createdAtMillis DESC")
    fun observePublishedTests(): Flow<List<TestEntity>>

    @Query("SELECT * FROM tests WHERE id = :testId LIMIT 1")
    suspend fun getTestById(testId: Long): TestEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTest(test: TestEntity): Long

    @Update
    suspend fun updateTest(test: TestEntity)

    @Delete
    suspend fun deleteTest(test: TestEntity)

    // Questions
    @Query("SELECT * FROM questions ORDER BY id ASC")
    fun observeAllQuestions(): Flow<List<QuestionEntity>>

    @Query("SELECT * FROM questions WHERE testId = :testId ORDER BY id ASC")
    fun observeQuestionsForTest(testId: Long): Flow<List<QuestionEntity>>

    @Query("SELECT * FROM questions WHERE testId = :testId ORDER BY id ASC")
    suspend fun getQuestionsForTestOnce(testId: Long): List<QuestionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestion(question: QuestionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestions(questions: List<QuestionEntity>)

    @Delete
    suspend fun deleteQuestion(question: QuestionEntity)

    // Attempts
    @Query("SELECT * FROM attempts ORDER BY submittedAtMillis DESC")
    fun observeAllAttempts(): Flow<List<AttemptEntity>>

    @Query("SELECT * FROM attempts WHERE studentId = :studentId ORDER BY submittedAtMillis DESC")
    fun observeAttemptsForStudent(studentId: Long): Flow<List<AttemptEntity>>

    @Query("SELECT * FROM attempts WHERE id = :attemptId LIMIT 1")
    suspend fun getAttemptById(attemptId: Long): AttemptEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttempt(attempt: AttemptEntity): Long

    // Attempt Answers
    @Query("SELECT * FROM attempt_answers")
    fun observeAllAttemptAnswers(): Flow<List<AttemptAnswerEntity>>

    @Query("SELECT * FROM attempt_answers WHERE attemptId = :attemptId")
    suspend fun getAnswersForAttemptOnce(attemptId: Long): List<AttemptAnswerEntity>

    @Query(
        """
        SELECT aa.* FROM attempt_answers aa
        INNER JOIN attempts a ON aa.attemptId = a.id
        WHERE a.studentId = :studentId
        """
    )
    fun observeAnswersForStudent(studentId: Long): Flow<List<AttemptAnswerEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttemptAnswers(answers: List<AttemptAnswerEntity>)
}
