package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val name: String = "Siddharth Jeevan",
    val email: String = "student@jeevanhub.edu",
    val avatar: String = "avatar_1",
    val isDarkMode: Boolean = false,
    val language: String = "en", // "en" for English, "hi" for Hindi
    val points: Int = 120, // starts with some initial points
    val streakDays: Int = 3,
    val totalPlayMinutes: Int = 18
)

@Entity(tableName = "course_progress")
data class CourseProgress(
    @PrimaryKey val courseId: String,
    val progressPercent: Int,
    val lastAccessedTime: Long
)

@Entity(tableName = "lesson_bookmark")
data class LessonBookmark(
    @PrimaryKey val lessonId: String,
    val courseId: String,
    val title: String,
    val isBookmarked: Boolean = true
)

@Entity(tableName = "quiz_score")
data class QuizScore(
    @PrimaryKey val quizId: String,
    val quizTitle: String,
    val highestScore: Int,
    val totalQuestions: Int,
    val playedCount: Int,
    val lastPlayedTime: Long
)

@Entity(tableName = "earned_badge")
data class EarnedBadge(
    @PrimaryKey val badgeId: String,
    val title: String,
    val description: String,
    val iconName: String,
    val earnedTime: Long
)

@Entity(tableName = "daily_study_goal")
data class DailyStudyGoal(
    @PrimaryKey val date: String, // String representation format "yyyy-MM-dd"
    val goalMinutes: Int = 30,
    val studySeconds: Int = 0
)
