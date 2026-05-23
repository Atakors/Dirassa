package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    // Courses Queries
    @Query("SELECT * FROM courses WHERE grade = :grade")
    fun getCoursesByGrade(grade: String): Flow<List<Course>>

    @Query("SELECT * FROM courses")
    fun getAllCourses(): Flow<List<Course>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCourse(course: Course)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCourses(courses: List<Course>)

    // Lessons Queries
    @Query("SELECT * FROM lessons WHERE courseId = :courseId ORDER BY `order` ASC")
    fun getLessonsForCourse(courseId: String): Flow<List<Lesson>>

    @Query("SELECT * FROM lessons")
    fun getAllLessons(): Flow<List<Lesson>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLesson(lesson: Lesson)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLessons(lessons: List<Lesson>)

    // Quizzes Queries
    @Query("SELECT * FROM quiz_questions WHERE lessonId = :lessonId")
    fun getQuizQuestionsForLesson(lessonId: String): Flow<List<QuizQuestion>>

    @Query("SELECT * FROM quiz_questions")
    fun getAllQuizQuestions(): Flow<List<QuizQuestion>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizQuestion(question: QuizQuestion)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuizQuestions(questions: List<QuizQuestion>)

    // Progress Queries
    @Query("SELECT * FROM user_progress")
    fun getAllUserProgress(): Flow<List<UserProgress>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgress(progress: UserProgress)

    @Query("DELETE FROM user_progress")
    suspend fun clearProgress()

    // User Profile Queries
    @Query("SELECT * FROM user_profile WHERE id = 'current_student'")
    fun getUserProfile(): Flow<UserProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserProfile(userProfile: UserProfile)

    // Educator Feedback Queries
    @Query("SELECT * FROM educator_feedback ORDER BY id DESC")
    fun getEducatorFeedback(): Flow<List<EducatorFeedback>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeedback(feedback: EducatorFeedback)

    @Query("DELETE FROM educator_feedback WHERE id = :id")
    suspend fun deleteFeedbackById(id: Int)

    @Query("DELETE FROM courses")
    suspend fun clearCourses()

    @Query("DELETE FROM lessons")
    suspend fun clearLessons()

    @Query("DELETE FROM quiz_questions")
    suspend fun clearQuizQuestions()
}
