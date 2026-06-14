package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.model.*
import com.example.data.repository.LearningRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class LearningViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: LearningRepository = LearningRepository(
        com.example.data.database.AppDatabase.getDatabase(application).learningDao()
    )

    // Streams from Room DB
    val userProfile: StateFlow<UserProfile> = repository.userProfile
        .map { it ?: UserProfile() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, UserProfile())

    val courseProgress: StateFlow<List<CourseProgress>> = repository.courseProgress
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarks: StateFlow<List<LessonBookmark>> = repository.bookmarks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val quizScores: StateFlow<List<QuizScore>> = repository.quizScores
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val earnedBadges: StateFlow<List<EarnedBadge>> = repository.earnedBadges
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _currentDate = MutableStateFlow("")
    val dailyGoal: StateFlow<DailyStudyGoal>

    // Study Timer State (Active session)
    private val _isTimerRunning = MutableStateFlow(false)
    val isTimerRunning: StateFlow<Boolean> = _isTimerRunning.asStateFlow()

    private val _sessionSeconds = MutableStateFlow(0)
    val sessionSeconds: StateFlow<Int> = _sessionSeconds.asStateFlow()

    private var timerJob: Job? = null

    // Search query on courses screen
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    // Current quiz engine state
    private val _activeQuiz = MutableStateFlow<Quiz?>(null)
    val activeQuiz = _activeQuiz.asStateFlow()

    private val _currentQuestionIndex = MutableStateFlow(0)
    val currentQuestionIndex = _currentQuestionIndex.asStateFlow()

    private val _selectedOptionIndex = MutableStateFlow<Int?>(null)
    val selectedOptionIndex = _selectedOptionIndex.asStateFlow()

    private val _correctAnswersCount = MutableStateFlow(0)
    val correctAnswersCount = _correctAnswersCount.asStateFlow()

    private val _quizState = MutableStateFlow(QuizState.NOT_STARTED) // NOT_STARTED, ACTIVE, FINISHED
    val quizState = _quizState.asStateFlow()

    enum class QuizState { NOT_STARTED, ACTIVE, FINISHED }

    init {
        _currentDate.value = repository.getCurrentDateString()

        // Daily Goal
        dailyGoal = _currentDate.flatMapLatest { date ->
            repository.getDailyGoalFlow(date).map { it ?: DailyStudyGoal(date = date) }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DailyStudyGoal(date = _currentDate.value))

        viewModelScope.launch {
            repository.initializeDbIfNeeded()
        }
    }

    // Helper for bilingual strings
    fun translate(en: String, hi: String): String {
        return if (userProfile.value.language == "hi") hi else en
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    // --- Profile & Theme/Language Settings ---
    fun toggleTheme() {
        viewModelScope.launch {
            val newDark = !userProfile.value.isDarkMode
            repository.updateDarkMode(newDark)
        }
    }

    fun selectLanguage(lang: String) {
        viewModelScope.launch {
            repository.updateLanguage(lang)
        }
    }

    fun updateProfileInfo(name: String, email: String) {
        viewModelScope.launch {
            repository.updateProfile(name, email)
        }
    }

    fun addEarnedPoints(pts: Int) {
        viewModelScope.launch {
            repository.addPoints(pts)
        }
    }

    // --- Study Timer System ---
    fun toggleStudyTimer() {
        if (_isTimerRunning.value) {
            pauseStudyTimer()
        } else {
            startStudyTimer()
        }
    }

    private fun startStudyTimer() {
        _isTimerRunning.value = true
        timerJob = viewModelScope.launch {
            while (_isTimerRunning.value) {
                delay(1000)
                _sessionSeconds.value += 1

                // Every 10 seconds of active study, persist it directly to DB
                if (_sessionSeconds.value % 10 == 0) {
                    repository.addStudySeconds(10)
                }
            }
        }
    }

    fun pauseStudyTimer() {
        _isTimerRunning.value = false
        timerJob?.cancel()
        timerJob = null

        // Flush remaining seconds of active session to database
        val remainderSeconds = _sessionSeconds.value % 10
        viewModelScope.launch {
            if (remainderSeconds > 0) {
                repository.addStudySeconds(remainderSeconds)
            }
        }
    }

    fun resetStudyTimer() {
        pauseStudyTimer()
        _sessionSeconds.value = 0
    }

    fun adjustGoalMinutes(minutes: Int) {
        viewModelScope.launch {
            repository.updateDailyGoalTarget(minutes)
        }
    }

    // --- Bookmark Lessons ---
    fun toggleBookmarkLesson(lesson: Lesson, courseId: String) {
        viewModelScope.launch {
            val isBookmarkedCurrently = bookmarks.value.any { it.lessonId == lesson.id }
            repository.toggleBookmark(
                lessonId = lesson.id,
                courseId = courseId,
                title = lesson.titleEn,
                shouldBookmark = !isBookmarkedCurrently
            )
        }
    }

    fun saveLessonProgress(courseId: String, currentLessonIndex: Int, totalLessonsCount: Int) {
        viewModelScope.launch {
            val calculatedProgress = ((currentLessonIndex + 1).toFloat() / totalLessonsCount.toFloat() * 100).toInt()
            repository.saveProgress(courseId, calculatedProgress)
        }
    }

    // --- Quiz Engine ---
    fun startQuiz(quiz: Quiz) {
        _activeQuiz.value = quiz
        _currentQuestionIndex.value = 0
        _selectedOptionIndex.value = null
        _correctAnswersCount.value = 0
        _quizState.value = QuizState.ACTIVE
    }

    fun selectQuizOption(index: Int) {
        if (_selectedOptionIndex.value == null) {
            _selectedOptionIndex.value = index
            val quiz = _activeQuiz.value ?: return
            val question = quiz.questions[_currentQuestionIndex.value]
            if (index == question.correctIndex) {
                _correctAnswersCount.value += 1
            }
        }
    }

    fun nextQuizQuestion() {
        val quiz = _activeQuiz.value ?: return
        val nextIndex = _currentQuestionIndex.value + 1
        if (nextIndex < quiz.questions.size) {
            _currentQuestionIndex.value = nextIndex
            _selectedOptionIndex.value = null
        } else {
            // Quiz completed!
            _quizState.value = QuizState.FINISHED
            viewModelScope.launch {
                repository.saveQuizScore(
                    quizId = quiz.id,
                    quizTitle = quiz.titleEn,
                    score = _correctAnswersCount.value,
                    totalQuestions = quiz.questions.size
                )
            }
        }
    }

    fun resetQuiz() {
        _activeQuiz.value = null
        _quizState.value = QuizState.NOT_STARTED
        _currentQuestionIndex.value = 0
        _selectedOptionIndex.value = null
        _correctAnswersCount.value = 0
    }

    // --- Utility Settings Actions ---
    fun handleShareApp(context: Context) {
        val shareIntent = Intent().apply {
            action = Intent.ACTION_SEND
            type = "text/plain"
            putExtra(
                Intent.EXTRA_TEXT,
                "📚 Study with JEEVAN LEARNING HUB! Master Class 1-8 Mathematics, Science, and Grammar offline with video notes, timers, quizzes, and live progress dashboards. Download now!"
            )
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share via"))
    }

    fun triggerNotesDownload(context: Context, noteTitle: String, onFinished: () -> Unit) {
        viewModelScope.launch {
            Toast.makeText(context, "Initializing offline notes download...", Toast.LENGTH_SHORT).show()
            delay(1500) // Mock downloading duration
            Toast.makeText(context, "$noteTitle successfully saved offline!", Toast.LENGTH_LONG).show()
            // Add downloading success points
            repository.addPoints(50)
            onFinished()
        }
    }

    // --- AI Guru State & Methods ---
    private val _aiResponse = MutableStateFlow<String?>(null)
    val aiResponse: StateFlow<String?> = _aiResponse.asStateFlow()

    private val _aiLoading = MutableStateFlow(false)
    val aiLoading: StateFlow<Boolean> = _aiLoading.asStateFlow()

    fun askAiGuru(prompt: String, contextStr: String? = null) {
        viewModelScope.launch {
            _aiLoading.value = true
            _aiResponse.value = null
            
            val systemInstructions = """
                You are a friendly and highly knowledgeable school tutor in India called "Jeevan Junior AI Guru".
                Your primary goal is to help young school students from Class 1 to 8 learn Mathematics, Science, and English/Hindi Grammar.
                Provide extremely clear, simple, age-appropriate answers, step-by-step explanations, and easy examples suitable for an elementary/middle school student.
                Avoid college-level math or advanced IIT-JEE physics/calculus, keeping everything playful, encouraging, and illustrative.
                The student's active language preference is ${if (userProfile.value.language == "hi") "Hindi" else "English"}.
                Respond primarily in ${if (userProfile.value.language == "hi") "Hindi (using devanagari script with simple technical words in English where needed)" else "English with clear child-friendly academic headings"}.
                Be warm, structured, and encouraging.
            """.trimIndent()
            
            val combinedPrompt = if (contextStr != null) {
                "Topic context: $contextStr\n\nStudent's Query: $prompt"
            } else {
                prompt
            }
            
            val response = com.example.data.api.GeminiClient.getAIOfflineOrOnlineResponse(combinedPrompt, systemInstructions)
            _aiResponse.value = response
            _aiLoading.value = false
            
            // Award some bonus points for active research of topics
            addEarnedPoints(10)
        }
    }

    fun clearAiResponse() {
        _aiResponse.value = null
    }

    // --- Formula Quest Game State & Methods ---
    data class GameCard(val text: String, val type: CardType, val matchId: Int, val isMatched: Boolean = false)
    enum class CardType { CONCEPT, FORMULA }

    private val _gameActive = MutableStateFlow(false)
    val gameActive: StateFlow<Boolean> = _gameActive.asStateFlow()

    private val _gameMode = MutableStateFlow("physics") // physics, chemistry, maths
    val gameMode: StateFlow<String> = _gameMode.asStateFlow()

    private val _gameScore = MutableStateFlow(0)
    val gameScore: StateFlow<Int> = _gameScore.asStateFlow()

    private val _gameStreak = MutableStateFlow(0)
    val gameStreak: StateFlow<Int> = _gameStreak.asStateFlow()

    private val _gameTimeLeft = MutableStateFlow(45)
    val gameTimeLeft: StateFlow<Int> = _gameTimeLeft.asStateFlow()

    private val _cardsList = MutableStateFlow<List<GameCard>>(emptyList())
    val cardsList: StateFlow<List<GameCard>> = _cardsList.asStateFlow()

    private val _selectedCardIdx = MutableStateFlow<Int?>(null)
    val selectedCardIdx: StateFlow<Int?> = _selectedCardIdx.asStateFlow()

    private var gameTimerJob: Job? = null

    fun startGame(mode: String) {
        _gameMode.value = mode
        _gameScore.value = 0
        _gameStreak.value = 0
        _gameTimeLeft.value = 45
        _selectedCardIdx.value = null
        
        // Populate matching pairs (Class 1-8 elementary levels)
        val pairs = when (mode) {
            "physics" -> listOf(
                Pair("State of Ice", "Solid State"),
                Pair("Plants Breath in", "Carbon Dioxide"),
                Pair("Water Drop cooling", "Condensation"),
                Pair("Source of Light", "The Sun"),
                Pair("Boiling Water Temp", "100°C"),
                Pair("Magnet Attracts", "Iron Nails")
            )
            "chemistry" -> listOf(
                Pair("Chemical of Water", "H₂O"),
                Pair("Gas we inhale", "Oxygen (O₂)"),
                Pair("Common Salt", "NaCl"),
                Pair("Lemon Acidic Taste", "Sour (Khatta)"),
                Pair("Atom Center", "Proton + Neutron"),
                Pair("Rusting requires", "Iron + Oxygen + Moisture")
            )
            else -> listOf( // maths
                Pair("Area of Rectangle", "Length * Width"),
                Pair("Sum of Triangle Angles", "180 degrees"),
                Pair("Smallest Prime Symbol", "2"),
                Pair("Fraction numerator", "Top parts count"),
                Pair("Product of 7 * 8", "56"),
                Pair("Perimeter of Square", "4 * Side")
            )
        }

        val cards = mutableListOf<GameCard>()
        pairs.forEachIndexed { index, pair ->
            cards.add(GameCard(text = pair.first, type = CardType.CONCEPT, matchId = index))
            cards.add(GameCard(text = pair.second, type = CardType.FORMULA, matchId = index))
        }
        _cardsList.value = cards.shuffled()
        _gameActive.value = true

        startGameTimer()
    }

    private fun startGameTimer() {
        gameTimerJob?.cancel()
        gameTimerJob = viewModelScope.launch {
            while (_gameActive.value && _gameTimeLeft.value > 0) {
                delay(1000)
                _gameTimeLeft.value -= 1
            }
            if (_gameTimeLeft.value == 0) {
                finishGame()
            }
        }
    }

    fun handleCardSelection(index: Int) {
        val currentCards = _cardsList.value.toMutableList()
        val tappedCard = currentCards.getOrNull(index) ?: return
        if (tappedCard.isMatched) return

        val selectedIdx = _selectedCardIdx.value
        if (selectedIdx == null) {
            _selectedCardIdx.value = index
        } else {
            if (selectedIdx == index) {
                _selectedCardIdx.value = null
                return
            }
            val firstCard = currentCards[selectedIdx]
            if (firstCard.matchId == tappedCard.matchId && firstCard.type != tappedCard.type) {
                currentCards[selectedIdx] = firstCard.copy(isMatched = true)
                currentCards[index] = tappedCard.copy(isMatched = true)
                _cardsList.value = currentCards
                _gameScore.value += 30 + (_gameStreak.value * 5)
                _gameStreak.value += 1
                
                if (currentCards.all { it.isMatched }) {
                    finishGame()
                }
            } else {
                _gameStreak.value = 0
            }
            _selectedCardIdx.value = null
        }
    }

    fun finishGame() {
        gameTimerJob?.cancel()
        gameTimerJob = null
        _gameActive.value = false
        val finalScore = _gameScore.value
        
        viewModelScope.launch {
            val rewardPoints = (finalScore / 3).coerceAtLeast(15)
            repository.addPoints(rewardPoints)
            
            repository.saveBadge(
                EarnedBadge(
                    badgeId = "badge_game_master_" + System.currentTimeMillis(),
                    title = "Equation Master",
                    description = "Finished a Formula Quest Arena challenge!",
                    iconName = "sports_esports",
                    earnedTime = System.currentTimeMillis()
                )
            )
        }
    }

    fun quitGame() {
        gameTimerJob?.cancel()
        gameTimerJob = null
        _gameActive.value = false
        _selectedCardIdx.value = null
    }
}
