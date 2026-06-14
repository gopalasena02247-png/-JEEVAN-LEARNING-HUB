package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.Course
import com.example.data.model.Lesson
import com.example.ui.theme.EduGold
import com.example.ui.theme.EduOrange
import com.example.ui.theme.EduTealDark
import com.example.ui.viewmodel.LearningViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun CourseDetailScreen(
    course: Course,
    viewModel: LearningViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val bookmarks by viewModel.bookmarks.collectAsState()
    val courseProgress by viewModel.courseProgress.collectAsState()

    var selectedLessonIndex by remember { mutableStateOf(0) }
    val currentLesson = course.lessons[selectedLessonIndex]

    var activeTab by remember { mutableStateOf("video") } // video, notes, practice

    // Find progress percentage if any
    val currentProgress = courseProgress.find { it.courseId == course.id }?.progressPercent ?: 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("course_detail_screen")
    ) {
        // Topic Header Bar with Back-navigation & Bookmarks
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("back_button")) {
                Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }

            Text(
                text = viewModel.translate(course.titleEn, course.titleHi),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
            )

            val isBookmarked = bookmarks.any { it.lessonId == currentLesson.id }
            IconButton(
                onClick = {
                    viewModel.toggleBookmarkLesson(currentLesson, course.id)
                    Toast.makeText(
                        context,
                        if (!isBookmarked) "Added to Bookmarks!" else "Removed Bookmark!",
                        Toast.LENGTH_SHORT
                    ).show()
                },
                modifier = Modifier.testTag("bookmark_toggle")
            ) {
                Icon(
                    imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                    contentDescription = "Bookmark button",
                    tint = EduGold
                )
            }
        }

        // Horizontal list of lessons inside the course
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            course.lessons.forEachIndexed { index, lesson ->
                val isSelected = index == selectedLessonIndex
                Button(
                    onClick = {
                        selectedLessonIndex = index
                        activeTab = "video" // default tab back
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("lesson_tab_selector_$index")
                ) {
                    Text(
                        text = "L${index + 1}: ${viewModel.translate(lesson.titleEn, lesson.titleHi)}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Custom Multi-Tab layout for course contents
        TabRow(
            selectedTabIndex = when (activeTab) {
                "video" -> 0
                "notes" -> 1
                else -> 2
            },
            modifier = Modifier.fillMaxWidth().testTag("course_tab_row")
        ) {
            Tab(
                selected = activeTab == "video",
                onClick = { activeTab = "video" },
                text = { Text(viewModel.translate("Video Lesson", "वीडियो लेक्चर"), fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = activeTab == "notes",
                onClick = { activeTab = "notes" },
                text = { Text(viewModel.translate("PDF Notes", "लेख नोट"), fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = activeTab == "practice",
                onClick = { activeTab = "practice" },
                text = { Text(viewModel.translate("Practice Qs", "प्रैक्टिस प्रश्न"), fontWeight = FontWeight.Bold) }
            )
        }

        // Active Tab Display contents
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            when (activeTab) {
                "video" -> VideoLessonTabContent(
                    course = course,
                    lesson = currentLesson,
                    lessonIndex = selectedLessonIndex,
                    viewModel = viewModel
                )
                "notes" -> PDFNotesTabContent(
                    lesson = currentLesson,
                    viewModel = viewModel
                )
                "practice" -> PracticeQuestionsTabContent(
                    lesson = currentLesson,
                    viewModel = viewModel
                )
            }
        }
    }
}

// 1. VIDEOPLAYER Content Simulation Screen
@Composable
fun VideoLessonTabContent(
    course: Course,
    lesson: Lesson,
    lessonIndex: Int,
    viewModel: LearningViewModel
) {
    val context = LocalContext.current
    var isPlaying by remember { mutableStateOf(false) }
    var currentSpeed by remember { mutableStateOf(1.0f) }
    var mockPlayPosition by remember { mutableStateOf(0f) } // 0f to 1f representation

    // Reset simulator slider on lesson shift
    LaunchedEffect(lesson.id) {
        isPlaying = false
        mockPlayPosition = 0f
    }

    // Keep ticking while playing
    LaunchedEffect(isPlaying) {
        if (isPlaying) {
            while (mockPlayPosition < 1f) {
                delay((1000 / currentSpeed).toLong())
                mockPlayPosition += 0.02f
            }
            isPlaying = false
            mockPlayPosition = 1f
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = viewModel.translate("Interactive Lecture Simulator", "इंटरएक्टिव लेक्चर सिम्युलेटर"),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        // Simulated High Fidelity Video Screen Player Box
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .background(Color.Black, shape = RoundedCornerShape(12.dp))
                .testTag("video_player_container"),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // If finished
                if (mockPlayPosition >= 1f) {
                    Icon(imageVector = Icons.Default.CheckCircle, contentDescription = "Finished", tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(56.dp))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Lesson Finished! +30 XP", color = Color.White, fontWeight = FontWeight.Bold)
                } else {
                    IconButton(
                        onClick = { isPlaying = !isPlaying },
                        modifier = Modifier
                            .size(56.dp)
                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f), shape = CircleShape)
                            .testTag("video_play_pause_button")
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (isPlaying) "${(mockPlayPosition*100).toInt()}% " + viewModel.translate("Completed", "पूरा") else viewModel.translate("Simulator Paused", "वीडियो रुका हुआ है"),
                        color = Color.White.copy(alpha = 0.8f),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            // Bottom Player Slider
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("0:00", color = Color.White, style = MaterialTheme.typography.bodySmall)
                    Slider(
                        value = mockPlayPosition,
                        onValueChange = { mockPlayPosition = it },
                        modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                        colors = SliderDefaults.colors(
                            thumbColor = MaterialTheme.colorScheme.primary,
                            activeTrackColor = MaterialTheme.colorScheme.primary,
                            inactiveTrackColor = Color.White.copy(alpha = 0.3f)
                        )
                    )
                    Text(viewModel.translate(lesson.durationEn, lesson.durationHi), color = Color.White, style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        // Custom video play configurations
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Speed Toggles
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "Playback Speed: ", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.width(6.dp))
                listOf(1.0f, 1.5f, 2.0f).forEach { speed ->
                    val isSelected = speed == currentSpeed
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { currentSpeed = speed }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "${speed}x",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Fast rewind/forward simulations
            Row {
                IconButton(onClick = { mockPlayPosition = (mockPlayPosition - 0.1f).coerceAtLeast(0f) }) {
                    Icon(imageVector = Icons.Default.Replay10, contentDescription = "Rewind 10s")
                }
                IconButton(onClick = { mockPlayPosition = (mockPlayPosition + 0.1f).coerceAtMost(1f) }) {
                    Icon(imageVector = Icons.Default.Forward10, contentDescription = "Forward 10s")
                }
            }
        }

        Divider()

        // Complete Lesson Trigger
        Button(
            onClick = {
                viewModel.saveLessonProgress(course.id, lessonIndex, course.lessons.size)
                viewModel.addEarnedPoints(35) // award points for finishing lesson
                Toast.makeText(context, "Lesson marked Complete! Progress saved offline.", Toast.LENGTH_SHORT).show()
                // Auto complete position slider
                mockPlayPosition = 1f
            },
            modifier = Modifier.fillMaxWidth().testTag("mark_lesson_complete"),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(imageVector = Icons.Default.DoneAll, contentDescription = "Done")
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = viewModel.translate("Mark Complete & Save Progress", "पाठ को पूर्ण चिह्नित करें और आगे बढ़ें"), fontWeight = FontWeight.Bold)
        }
    }
}

// 2. DOCUMENT NOTES VIEW AND DLOAD TIMERS
@Composable
fun PDFNotesTabContent(
    lesson: Lesson,
    viewModel: LearningViewModel
) {
    val context = LocalContext.current
    var isDownloading by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableStateOf(0) }
    var isOfflineSaved by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Downloading header box
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = viewModel.translate(lesson.notesTitleEn, lesson.notesTitleHi),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = if (isOfflineSaved) viewModel.translate("Offline Saved (Cached)", "ऑफ़लाइन सहेजा गया (कैश्ड)") else viewModel.translate("Requires free download to read offline", "ऑफ़लाइन पढ़ने के लिए डाउनलोड करें"),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isOfflineSaved) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }

            if (!isOfflineSaved) {
                if (isDownloading) {
                    Box(modifier = Modifier.size(36.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                            progress = { downloadProgress / 100f },
                            modifier = Modifier.size(36.dp),
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = "$downloadProgress%",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    IconButton(
                        onClick = {
                            isDownloading = true
                            downloadProgress = 0
                            coroutineScope.launch {
                                while (downloadProgress < 100) {
                                    delay(200)
                                    downloadProgress += 15
                                }
                                downloadProgress = 100
                                isDownloading = false
                                isOfflineSaved = true
                                viewModel.addEarnedPoints(50) // notes download bonus
                                Toast.makeText(context, "${lesson.notesTitleEn} saved successfully! +50 XP", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.primaryContainer, shape = CircleShape)
                            .testTag("download_notes_button")
                    ) {
                        Icon(imageVector = Icons.Default.Download, contentDescription = "Download Notes", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            } else {
                IconButton(
                    onClick = { /* already saved feedback */ },
                    modifier = Modifier.background(MaterialTheme.colorScheme.secondaryContainer, shape = CircleShape)
                ) {
                    Icon(imageVector = Icons.Default.CloudDone, contentDescription = "Saved Done", tint = MaterialTheme.colorScheme.secondary)
                }
            }
        }

        // Formula/Document Cheat Sheet Box (gorgeous look)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "MATH-DESK CORE NOTES",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Badge(containerColor = MaterialTheme.colorScheme.secondaryContainer) {
                        Text("BILINGUAL", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                    }
                }

                // actual notes data from selected lesson
                SelectionContainer {
                    Text(
                        text = viewModel.translate(lesson.notesContentEn, lesson.notesContentHi),
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = FontFamily.Monospace,
                        lineHeight = androidx.compose.ui.unit.TextUnit.Unspecified,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

// 3. FLASH PRACTICE QUESTION CARD WITH ACCORDIONS
@Composable
fun PracticeQuestionsTabContent(
    lesson: Lesson,
    viewModel: LearningViewModel
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = viewModel.translate("Class 1-8 School Practice Drill (Self-Review)", "कक्षा 1-8 स्व-समीक्षा अभ्यास ड्रिल"),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        lesson.practiceQuestions.forEachIndexed { qIndex, questionBundle ->
            var answerExpanded by remember { mutableStateOf(false) }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "QUESTION ${qIndex + 1}:",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = EduOrange
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = viewModel.translate(questionBundle.questionEn, questionBundle.questionHi),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Accordion trigger button
                    Button(
                        onClick = { answerExpanded = !answerExpanded },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (answerExpanded) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (answerExpanded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.testTag("toggle_answer_$qIndex")
                    ) {
                        Icon(
                            imageVector = if (answerExpanded) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = "Toggle Show Answers"
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (answerExpanded) viewModel.translate("Hide Answer", "उत्तर छिपाएं") else viewModel.translate("Resolve & Show Answer", "हल करें और उत्तर देखें"),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Expandable drawer space
                    AnimatedVisibility(
                        visible = answerExpanded,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp)
                                .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.2f), shape = RoundedCornerShape(8.dp))
                                .padding(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.Done, contentDescription = "Correct", tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = viewModel.translate("EVALUATION & METHOD:", "मूल्यांकन और विधि:"),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = viewModel.translate(questionBundle.answerEn, questionBundle.answerHi),
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = FontFamily.Monospace,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}
