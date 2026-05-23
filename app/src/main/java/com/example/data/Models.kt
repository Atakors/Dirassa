package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "courses")
data class Course(
    @PrimaryKey val id: String,
    val titleAr: String,
    val titleFr: String,
    val grade: String, // "BAC" or "BEM"
    val iconName: String,
    val colorHex: String
)

@Entity(tableName = "lessons")
data class Lesson(
    @PrimaryKey val id: String,
    val courseId: String,
    val titleAr: String,
    val titleFr: String,
    val contentAr: String,
    val contentFr: String,
    val order: Int
)

@Entity(tableName = "quiz_questions")
data class QuizQuestion(
    @PrimaryKey val id: String,
    val lessonId: String,
    val questionAr: String,
    val questionFr: String,
    val option1Ar: String,
    val option1Fr: String,
    val option2Ar: String,
    val option2Fr: String,
    val option3Ar: String,
    val option3Fr: String,
    val option4Ar: String,
    val option4Fr: String,
    val correctAnswerIndex: Int // 0 to 3
)

@Entity(tableName = "user_progress")
data class UserProgress(
    @PrimaryKey val lessonId: String,
    val completed: Boolean,
    val quizCompleted: Boolean,
    val maxQuizScore: Int // maximum score achieved, e.g. 0 to 100
)

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: String = "current_student",
    val name: String,
    val grade: String, // "BAC" or "BEM"
    val xp: Int = 0,
    val streak: Int = 1,
    val lastActiveTimestamp: Long = System.currentTimeMillis(),
    val level: Int = 1,
    val badgesString: String = "" // comma-separated badges, e.g. "BEM_WARRIOR,PERFECT_TEN"
)

@Entity(tableName = "educator_feedback")
data class EducatorFeedback(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val textAr: String,
    val textFr: String,
    val date: String,
    val author: String,
    val targetSubject: String
)
