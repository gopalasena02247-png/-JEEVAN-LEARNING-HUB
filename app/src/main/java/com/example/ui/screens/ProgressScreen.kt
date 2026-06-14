package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.EarnedBadge
import com.example.data.model.MockData
import com.example.ui.theme.EduBlueLight
import com.example.ui.theme.EduGold
import com.example.ui.theme.EduOrange
import com.example.ui.theme.EduTealDark
import com.example.ui.viewmodel.LearningViewModel

@Composable
fun ProgressScreen(
    viewModel: LearningViewModel,
    onNavigateToLesson: (String) -> Unit
) {
    val context = LocalContext.current
    val dailyGoal by viewModel.dailyGoal.collectAsState()
    val isTimerRunning by viewModel.isTimerRunning.collectAsState()
    val sessionSeconds by viewModel.sessionSeconds.collectAsState()
    val earnedBadges by viewModel.earnedBadges.collectAsState()
    val bookmarks by viewModel.bookmarks.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()

    var activeSubTab by remember { mutableStateOf("timer") } // timer, leaderboard, badges, bookmarks

    val completedGoalRatio = remember(dailyGoal.studySeconds, dailyGoal.goalMinutes) {
        val secondsTarget = dailyGoal.goalMinutes * 60
        if (secondsTarget == 0) 1f else (dailyGoal.studySeconds.toFloat() / secondsTarget.toFloat()).coerceAtMost(1f)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("progress_screen")
    ) {
        // Tracker Header
        Text(
            text = viewModel.translate("Analytics & Study Desk", "विश्लेषण और अध्ययन डेस्क"),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = viewModel.translate("Maintain your daily study clock & earn achievements", "अपनी दैनिक अध्ययन घड़ी प्रबंधित करें और पदक अर्जित करें"),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // Sub Navigator Toggles
        ScrollableTabRow(
            selectedTabIndex = when (activeSubTab) {
                "timer" -> 0
                "leaderboard" -> 1
                "badges" -> 2
                else -> 3
            },
            edgePadding = 0.dp,
            modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp)
        ) {
            Tab(selected = activeSubTab == "timer", onClick = { activeSubTab = "timer" }) {
                Row(modifier = Modifier.padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.HourglassEmpty, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(viewModel.translate("Study Timer", "अध्ययन घड़ी"), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                }
            }
            Tab(selected = activeSubTab == "leaderboard", onClick = { activeSubTab = "leaderboard" }) {
                Row(modifier = Modifier.padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Leaderboard, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(viewModel.translate("Leaderboard", "लीडरबोर्ड"), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                }
            }
            Tab(selected = activeSubTab == "badges", onClick = { activeSubTab = "badges" }) {
                Row(modifier = Modifier.padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.MilitaryTech, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(viewModel.translate("Badges", "पदक"), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                }
            }
            Tab(selected = activeSubTab == "bookmarks", onClick = { activeSubTab = "bookmarks" }) {
                Row(modifier = Modifier.padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Bookmarks, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(viewModel.translate("Bookmarks", "बुकमार्क"), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        // Sub tab container views
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (activeSubTab) {
                "timer" -> StudyTimerTabProduct(viewModel, dailyGoal, isTimerRunning, sessionSeconds, completedGoalRatio)
                "leaderboard" -> LeaderboardTabProduct(viewModel, userProfile)
                "badges" -> BadgesGridTabProduct(viewModel, earnedBadges)
                "bookmarks" -> BookmarkedLessonsTabProduct(viewModel, bookmarks, onNavigateToLesson)
            }
        }
    }
}

// ------ 1. STUDY TIMER TAB ------
@Composable
fun StudyTimerTabProduct(
    viewModel: LearningViewModel,
    dailyGoal: com.example.data.model.DailyStudyGoal,
    isTimerRunning: Boolean,
    sessionSeconds: Int,
    completedGoalRatio: Float
) {
    val context = LocalContext.current
    val isDark = viewModel.userProfile.collectAsState().value.isDarkMode

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Highlight study stats
        Card(
            modifier = Modifier.fillMaxWidth(),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = viewModel.translate("Daily Study Progress", "दैनिक अध्ययन प्रगति"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(
                        text = "${dailyGoal.studySeconds / 60}m studied today",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Target: ${dailyGoal.goalMinutes}m",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { completedGoalRatio },
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                )
            }
        }

        // Beautiful Glowing Circular Focus Gauge
        Box(
            modifier = Modifier
                .size(180.dp)
                .then(
                    if (isTimerRunning) {
                        Modifier.background(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f),
                                    Color.Transparent
                                )
                            ),
                            shape = CircleShape
                        )
                    } else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            // Circular Progress ring
            CircularProgressIndicator(
                progress = { completedGoalRatio },
                modifier = Modifier.size(170.dp),
                color = if (isTimerRunning) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                strokeWidth = 10.dp
            )

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (isTimerRunning) viewModel.translate("ACTIVE SESSION", "सक्रिय सत्र") else viewModel.translate("FOCUS TIMER", "फोकस टाइमर"),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = if (isTimerRunning) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Standard stopwatch representation
                val minutesString = String.format("%02d", sessionSeconds / 60)
                val secondsString = String.format("%02d", sessionSeconds % 60)
                Text(
                    text = "$minutesString:$secondsString",
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Black
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = viewModel.translate("Keep this visible inside study time", "अध्ययन के दौरान ऐप को खुला रखें"),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
            }
        }

        // Controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Start/Pause action button
            Button(
                onClick = { viewModel.toggleStudyTimer() },
                colors = ButtonDefaults.buttonColors(containerColor = if (isTimerRunning) EduOrange else MaterialTheme.colorScheme.secondary),
                modifier = Modifier.width(140.dp).testTag("timer_control_button")
            ) {
                Icon(imageVector = if (isTimerRunning) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = if (isTimerRunning) viewModel.translate("Pause Session", "विराम") else viewModel.translate("Start Focus", "शुरू करें"), fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Reset session
            OutlinedButton(
                onClick = {
                    viewModel.resetStudyTimer()
                    Toast.makeText(context, "Session timer reset done", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.testTag("timer_reset_button")
            ) {
                Icon(imageVector = Icons.Default.Refresh, contentDescription = "Reset Timer")
                Spacer(modifier = Modifier.width(4.dp))
                Text(viewModel.translate("Reset", "रीसेट"))
            }
        }

        Divider()

        // Daily goal controller (adjustable slider)
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = viewModel.translate("Modify Study Goal target:", "अध्ययन लक्ष्य संशोधित करें:"),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(15, 30, 45, 60).forEach { mins ->
                    val isSelected = mins == dailyGoal.goalMinutes
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(4.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface)
                            .border(1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
                            .clickable {
                                viewModel.adjustGoalMinutes(mins)
                                Toast.makeText(context, "Daily goal set to $mins mins!", Toast.LENGTH_SHORT).show()
                            }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${mins}m",
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

// ------ 2. LEADERBOARD TAB ------
@Composable
fun LeaderboardTabProduct(
    viewModel: LearningViewModel,
    profile: com.example.data.model.UserProfile
) {
    // Generate leaderboard with user placed inside dynamically according to points!
    val consolidatedLeaderboard = remember(profile.points) {
        val list = ArrayList(MockData.leaderboardUsers)
        list.add(
            com.example.data.model.LeaderboardUser(
                name = "${profile.name} " + if (profile.language == "hi") "(आप)" else "(You)",
                points = profile.points,
                rank = 0, // calculated next
                isCurrentUser = true,
                avatarName = "avatar_1"
            )
        )
        // Sort dry values descending
        val sorted = list.sortedByDescending { it.points }
        sorted.mapIndexed { idx, item ->
            item.copy(rank = idx + 1)
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = viewModel.translate("All-India Jeevan Rankings", "अखिल भारतीय जीवन रैंकिंग"),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            consolidatedLeaderboard.forEach { student ->
                val isSelf = student.isCurrentUser
                val cardBg = if (isSelf) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surface

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            if (isSelf) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(12.dp)
                        ),
                    colors = CardDefaults.cardColors(containerColor = cardBg)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Rank Indicator
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(
                                        when (student.rank) {
                                            1 -> EduGold
                                            2 -> Color(0xFFC0C0C0) // Silver
                                            3 -> Color(0xFFCD7F32) // Bronze
                                            else -> MaterialTheme.colorScheme.surfaceVariant
                                        },
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${student.rank}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (student.rank <= 3) Color(0xFF0F172A) else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            // Name
                            Text(
                                text = student.name,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isSelf) FontWeight.ExtraBold else FontWeight.Bold
                            )
                        }

                        // Points
                        Text(
                            text = "${student.points} XP",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelf) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

// ------ 3. BADGES/ACHIEVEMENTS TAB ------
@Composable
fun BadgesGridTabProduct(
    viewModel: LearningViewModel,
    unlockedBadges: List<EarnedBadge>
) {
    // Constant list of global badges
    val allGridBadges = listOf(
        Pair("badge_quiz_warrior", "Quiz Warrior"),
        Pair("badge_perfect_score", "Centurion"),
        Pair("badge_academic_star", "Academic Star"),
        Pair("badge_scholar", "Scholar Elite"),
        Pair("badge_focused_mind", "Focused Mind")
    )

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = viewModel.translate("Earned Achievements & Medals", "अर्जित सफलताएँ और पदक"),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(allGridBadges) { item ->
                val badgeId = item.first
                val defaultTitle = item.second
                val matchedEarned = unlockedBadges.find { it.badgeId == badgeId }
                val isUnlocked = matchedEarned != null

                val description = when (badgeId) {
                    "badge_quiz_warrior" -> viewModel.translate("Finish your first mock test", "पहला मॉक टेस्ट पूरा करें")
                    "badge_perfect_score" -> viewModel.translate("Score 100% on a test", "किसी टेस्ट में 100% स्कोर करें")
                    "badge_academic_star" -> viewModel.translate("Collect 300 points", "300 अंक एकत्रित करें")
                    "badge_scholar" -> viewModel.translate("Collect 1,000 points", "1,000 अंक एकत्रित करें")
                    else -> viewModel.translate("Study for over 10 minutes", "10 मिनट से अधिक समय तक अध्ययन करें")
                }

                Card(
                    modifier = Modifier.fillMaxWidth().height(140.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isUnlocked) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                    ),
                    border = BorderStroke(1.dp, if (isUnlocked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp).fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        if (isUnlocked) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f), shape = CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when (badgeId) {
                                        "badge_quiz_warrior" -> Icons.Default.EmojiEvents
                                        "badge_perfect_score" -> Icons.Default.Quiz
                                        "badge_academic_star" -> Icons.Default.Stars
                                        "badge_scholar" -> Icons.Default.School
                                        else -> Icons.Default.HourglassFull
                                    },
                                    contentDescription = null,
                                    tint = EduGold,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(MaterialTheme.colorScheme.outlineVariant, shape = CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(imageVector = Icons.Outlined.Lock, contentDescription = "Locked Badge", tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f))
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = defaultTitle,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = description,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

// ------ 4. BOOKMARKED ARTICLES TAB ------
@Composable
fun BookmarkedLessonsTabProduct(
    viewModel: LearningViewModel,
    bookmarks: List<com.example.data.model.LessonBookmark>,
    onNavigateToLesson: (String) -> Unit
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = viewModel.translate("Bookmarked Formulas & Sheets", "सहेजे गए सूत्र और नोट्स"),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        if (bookmarks.isEmpty()) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = viewModel.translate("No bookmarks saved yet.", "अभी तक कोई बुकमार्क नहीं सहेजा गया।"),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                bookmarks.forEach { bookmark ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigateToLesson(bookmark.courseId) },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.Bookmark, contentDescription = "Bookmark Logo", tint = EduGold, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(text = bookmark.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                    Text(text = bookmark.courseId.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                                }
                            }
                            Icon(imageVector = Icons.Default.ArrowForward, contentDescription = "Go to Lesson", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}
