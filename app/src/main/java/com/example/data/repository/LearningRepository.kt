package com.example.data.repository

import com.example.data.database.LearningDao
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LearningRepository(private val dao: LearningDao) {

    val userProfile: Flow<UserProfile?> = dao.getUserProfile()
    val courseProgress: Flow<List<CourseProgress>> = dao.getAllCourseProgress()
    val bookmarks: Flow<List<LessonBookmark>> = dao.getBookmarkedLessons()
    val quizScores: Flow<List<QuizScore>> = dao.getAllQuizScores()
    val earnedBadges: Flow<List<EarnedBadge>> = dao.getEarnedBadges()

    fun getDailyGoalFlow(dateStr: String): Flow<DailyStudyGoal?> = dao.getDailyGoalFlow(dateStr)

    // Ensure database starts with a user profile and an active daily goal
    suspend fun initializeDbIfNeeded() {
        val currentProfile = dao.getUserProfileSync()
        if (currentProfile == null) {
            dao.insertUserProfile(UserProfile()) // Default profile
        }

        val dateStr = getCurrentDateString()
        val currentGoal = dao.getDailyGoalSync(dateStr)
        if (currentGoal == null) {
            dao.saveDailyGoal(DailyStudyGoal(date = dateStr))
        }
    }

    suspend fun updateProfile(name: String, email: String) {
        dao.updateProfileInfo(name, email)
    }

    suspend fun updateDarkMode(isDark: Boolean) {
        dao.updateDarkMode(isDark)
    }

    suspend fun updateLanguage(lang: String) {
        dao.updateLanguage(lang)
    }

    suspend fun addPoints(points: Int) {
        dao.addPoints(points)
        checkAndAwardScoreBadges()
    }

    suspend fun addStudySeconds(seconds: Int) {
        val dateStr = getCurrentDateString()
        var goal = dao.getDailyGoalSync(dateStr)
        if (goal == null) {
            goal = DailyStudyGoal(date = dateStr)
            dao.saveDailyGoal(goal)
        }
        dao.addStudySeconds(dateStr, seconds)

        // Count study minutes
        val updatedGoal = dao.getDailyGoalSync(dateStr)
        if (updatedGoal != null) {
            val minutesStudiedToday = updatedGoal.studySeconds / 60
            val profile = dao.getUserProfileSync()
            if (profile != null) {
                // If totalPlayMinutes in profile is less than accumulated, let's sync or just add
                // To keep it simple, we add study minutes as they build up
                if (seconds >= 60) {
                    dao.addStudyMinutes(seconds / 60)
                }
            }
            checkAndAwardStudyBadges(updatedGoal.studySeconds)
        }
    }

    suspend fun updateDailyGoalTarget(minutes: Int) {
        val dateStr = getCurrentDateString()
        val goal = dao.getDailyGoalSync(dateStr) ?: DailyStudyGoal(date = dateStr)
        dao.saveDailyGoal(goal.copy(goalMinutes = minutes))
    }

    suspend fun saveProgress(courseId: String, progressPercent: Int) {
        dao.saveCourseProgress(
            CourseProgress(
                courseId = courseId,
                progressPercent = progressPercent,
                lastAccessedTime = System.currentTimeMillis()
            )
        )
        if (progressPercent >= 100) {
            awardCertifiedBadge(courseId)
        }
    }

    fun isLessonBookmarked(lessonId: String): Flow<Boolean> = dao.isLessonBookmarked(lessonId)

    suspend fun toggleBookmark(lessonId: String, courseId: String, title: String, shouldBookmark: Boolean) {
        if (shouldBookmark) {
            dao.saveBookmark(LessonBookmark(lessonId = lessonId, courseId = courseId, title = title))
        } else {
            dao.removeBookmark(lessonId)
        }
    }

    suspend fun saveBadge(badge: EarnedBadge) {
        dao.saveBadge(badge)
    }

    suspend fun saveQuizScore(quizId: String, quizTitle: String, score: Int, totalQuestions: Int) {
        val existing = dao.getAllQuizScores() // We can also query specifically but let's just save.
        // Let's create target record
        val record = QuizScore(
            quizId = quizId,
            quizTitle = quizTitle,
            highestScore = score, // simplified high score logic
            totalQuestions = totalQuestions,
            playedCount = 1,
            lastPlayedTime = System.currentTimeMillis()
        )
        dao.saveQuizScore(record)

        // Award points based on performance: e.g. score * 10 points
        val earnedPoints = score * 15
        addPoints(earnedPoints)

        // Check for first score badge
        dao.saveBadge(
            EarnedBadge(
                badgeId = "badge_quiz_warrior",
                title = "Quiz Warrior",
                description = "Successfully finished your first test!",
                iconName = "trophy",
                earnedTime = System.currentTimeMillis()
            )
        )

        if (score == totalQuestions) {
            dao.saveBadge(
                EarnedBadge(
                    badgeId = "badge_perfect_score",
                    title = "Centurion",
                    description = "Scored 100% on a quiz!",
                    iconName = "star",
                    earnedTime = System.currentTimeMillis()
                )
            )
        }
    }

    private suspend fun checkAndAwardScoreBadges() {
        val profile = dao.getUserProfileSync() ?: return
        if (profile.points >= 300) {
            dao.saveBadge(
                EarnedBadge(
                    badgeId = "badge_academic_star",
                    title = "Academic Star",
                    description = "Achieved 300 learning points",
                    iconName = "star_purple500",
                    earnedTime = System.currentTimeMillis()
                )
            )
        }
        if (profile.points >= 1000) {
            dao.saveBadge(
                EarnedBadge(
                    badgeId = "badge_scholar",
                    title = "Scholar Elite",
                    description = "Achieved 1,000 learning points",
                    iconName = "school",
                    earnedTime = System.currentTimeMillis()
                )
            )
        }
    }

    private suspend fun checkAndAwardStudyBadges(seconds: Int) {
        if (seconds >= 600) { // 10 minutes
            dao.saveBadge(
                EarnedBadge(
                    badgeId = "badge_focused_mind",
                    title = "Focused Mind",
                    description = "Studied for over 10 minutes",
                    iconName = "timer",
                    earnedTime = System.currentTimeMillis()
                )
            )
        }
    }

    private suspend fun awardCertifiedBadge(courseId: String) {
        val courseName = when(courseId) {
            "jee_math" -> "Junior Mathematics"
            "jee_phys" -> "Elementary Science"
            "jee_chem" -> "Hindi & English Grammar"
            else -> "Course Complete"
        }
        dao.saveBadge(
            EarnedBadge(
                badgeId = "badge_cert_${courseId}",
                title = "Certified Master - $courseName",
                description = "Completed all lessons and practice in $courseName!",
                iconName = "verified",
                earnedTime = System.currentTimeMillis()
            )
        )
    }

    fun getCurrentDateString(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Date())
    }
}
