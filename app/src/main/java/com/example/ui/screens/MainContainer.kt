package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import com.example.data.model.Course
import com.example.data.model.MockData
import com.example.ui.viewmodel.LearningViewModel

@Composable
fun MainContainer(viewModel: LearningViewModel) {
    val userProfile by viewModel.userProfile.collectAsState()

    var activeTab by remember { mutableStateOf("home") } // home, courses, quiz, progress, profile
    var activeCourseDetail by remember { mutableStateOf<Course?>(null) }
    var showSettingsOverlay by remember { mutableStateOf(false) }

    // Scaffold holding top bar or bottom navigation rails
    Scaffold(
        bottomBar = {
            if (activeCourseDetail == null) {
                NavigationBar(
                    modifier = Modifier.testTag("bottom_nav_bar")
                ) {
                    // Home Tab
                    NavigationBarItem(
                        selected = activeTab == "home",
                        onClick = { activeTab = "home" },
                        icon = { Icon(imageVector = Icons.Default.Home, contentDescription = "Home Tab Button") },
                        label = { Text(viewModel.translate("Home", "होम"), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall) },
                        modifier = Modifier.testTag("nav_home")
                    )

                    // Courses Tab
                    NavigationBarItem(
                        selected = activeTab == "courses",
                        onClick = { activeTab = "courses" },
                        icon = { Icon(imageVector = Icons.Default.MenuBook, contentDescription = "Courses Tab Button") },
                        label = { Text(viewModel.translate("Courses", "कोर्स"), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall) },
                        modifier = Modifier.testTag("nav_courses")
                    )

                    // Quiz Tab
                    NavigationBarItem(
                        selected = activeTab == "quiz",
                        onClick = { activeTab = "quiz" },
                        icon = { Icon(imageVector = Icons.Default.Quiz, contentDescription = "Quiz Tab Button") },
                        label = { Text(viewModel.translate("Quiz", "क्विज़"), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall) },
                        modifier = Modifier.testTag("nav_quiz")
                    )

                    // Progress Tab
                    NavigationBarItem(
                        selected = activeTab == "progress",
                        onClick = { activeTab = "progress" },
                        icon = { Icon(imageVector = Icons.Default.Timeline, contentDescription = "Progress Tab Button") },
                        label = { Text(viewModel.translate("Progress", "प्रगति"), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall) },
                        modifier = Modifier.testTag("nav_progress")
                    )

                    // Profile Tab
                    NavigationBarItem(
                        selected = activeTab == "profile",
                        onClick = { activeTab = "profile" },
                        icon = { Icon(imageVector = Icons.Default.Person, contentDescription = "Profile Tab Button") },
                        label = { Text(viewModel.translate("Profile", "प्रोफ़ाइल"), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall) },
                        modifier = Modifier.testTag("nav_profile")
                    )
                }
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing,
        modifier = Modifier.testTag("main_scaffold_root")
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Screen router animation switch
            if (activeCourseDetail != null) {
                // Course learning console details sheet
                CourseDetailScreen(
                    course = activeCourseDetail!!,
                    viewModel = viewModel,
                    onBack = { activeCourseDetail = null }
                )
            } else {
                when (activeTab) {
                    "home" -> HomeScreen(
                        viewModel = viewModel,
                        onNavigateToCourse = { activeCourseDetail = it },
                        onOpenSettings = { showSettingsOverlay = true },
                        onSwitchTab = { activeTab = it }
                    )
                    "courses" -> CoursesScreen(
                        viewModel = viewModel,
                        onNavigateToCourse = { activeCourseDetail = it }
                    )
                    "quiz" -> QuizScreen(
                        viewModel = viewModel
                    )
                    "progress" -> ProgressScreen(
                        viewModel = viewModel,
                        onNavigateToLesson = { courseId ->
                            val matched = MockData.courses.find { it.id == courseId }
                            if (matched != null) {
                                activeCourseDetail = matched
                            }
                        }
                    )
                    "profile" -> ProfileScreen(
                        viewModel = viewModel
                    )
                    "ai" -> AiScreen(
                        viewModel = viewModel
                    )
                    "game" -> GameScreen(
                        viewModel = viewModel
                    )
                }
            }
        }
    }

    // Settings overlay dialog popup
    if (showSettingsOverlay) {
        SettingsOverlay(
            viewModel = viewModel,
            onDismiss = { showSettingsOverlay = false }
        )
    }
}
