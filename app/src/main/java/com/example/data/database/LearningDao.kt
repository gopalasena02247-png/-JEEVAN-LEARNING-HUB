package com.example.data.database

import androidx.room.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface LearningDao {

    // --- User Profile ---
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun getUserProfile(): Flow<UserProfile?>

    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    suspend fun getUserProfileSync(): UserProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserProfile(profile: UserProfile)

    @Query("UPDATE user_profile SET name = :name, email = :email WHERE id = 1")
    suspend fun updateProfileInfo(name: String, email: String)

    @Query("UPDATE user_profile SET isDarkMode = :isDark WHERE id = 1")
    suspend fun updateDarkMode(isDark: Boolean)

    @Query("UPDATE user_profile SET language = :lang WHERE id = 1")
    suspend fun updateLanguage(lang: String)

    @Query("UPDATE user_profile SET points = points + :addPoints WHERE id = 1")
    suspend fun addPoints(addPoints: Int)

    @Query("UPDATE user_profile SET streakDays = :streak WHERE id = 1")
    suspend fun updateStreak(streak: Int)

    @Query("UPDATE user_profile SET totalPlayMinutes = totalPlayMinutes + :minutes WHERE id = 1")
    suspend fun addStudyMinutes(minutes: Int)


    // --- Course Progress ---
    @Query("SELECT * FROM course_progress")
    fun getAllCourseProgress(): Flow<List<CourseProgress>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveCourseProgress(progress: CourseProgress)

    @Query("SELECT * FROM course_progress WHERE courseId = :courseId LIMIT 1")
    suspend fun getCourseProgressById(courseId: String): CourseProgress?


    // --- Bookmarks ---
    @Query("SELECT * FROM lesson_bookmark")
    fun getBookmarkedLessons(): Flow<List<LessonBookmark>>

    @Query("SELECT EXISTS(SELECT 1 FROM lesson_bookmark WHERE lessonId = :lessonId LIMIT 1)")
    fun isLessonBookmarked(lessonId: String): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveBookmark(bookmark: LessonBookmark)

    @Query("DELETE FROM lesson_bookmark WHERE lessonId = :lessonId")
    suspend fun removeBookmark(lessonId: String)


    // --- Quiz Scores ---
    @Query("SELECT * FROM quiz_score")
    fun getAllQuizScores(): Flow<List<QuizScore>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveQuizScore(score: QuizScore)


    // --- Earned Badges ---
    @Query("SELECT * FROM earned_badge ORDER BY earnedTime DESC")
    fun getEarnedBadges(): Flow<List<EarnedBadge>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveBadge(badge: EarnedBadge)


    // --- Daily Goal ---
    @Query("SELECT * FROM daily_study_goal WHERE date = :dateStr LIMIT 1")
    fun getDailyGoalFlow(dateStr: String): Flow<DailyStudyGoal?>

    @Query("SELECT * FROM daily_study_goal WHERE date = :dateStr LIMIT 1")
    suspend fun getDailyGoalSync(dateStr: String): DailyStudyGoal?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveDailyGoal(goal: DailyStudyGoal)

    @Query("UPDATE daily_study_goal SET studySeconds = studySeconds + :seconds WHERE date = :dateStr")
    suspend fun addStudySeconds(dateStr: String, seconds: Int)
}
