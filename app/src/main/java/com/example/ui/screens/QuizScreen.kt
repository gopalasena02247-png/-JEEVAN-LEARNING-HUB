package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.MockData
import com.example.data.model.Quiz
import com.example.ui.theme.EduGold
import com.example.ui.theme.EduOrange
import com.example.ui.viewmodel.LearningViewModel
import kotlinx.coroutines.delay

@Composable
fun QuizScreen(viewModel: LearningViewModel) {
    val activeQuiz by viewModel.activeQuiz.collectAsState()
    val quizState by viewModel.quizState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("quiz_screen")
    ) {
        if (quizState == LearningViewModel.QuizState.NOT_STARTED || activeQuiz == null) {
            // Title Header
            Text(
                text = viewModel.translate("Mock Test Hub", "मॉक टेस्ट हब"),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = viewModel.translate("Solve objective tests with instant analytical results", "त्वरित विश्लेषणात्मक परिणामों के साथ बहुविकल्पीय टेस्ट हल करें"),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Scrollable list of quizzes
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MockData.quizzes.forEach { quiz ->
                    QuizSelectionCard(
                        quiz = quiz,
                        viewModel = viewModel,
                        onClick = { viewModel.startQuiz(quiz) }
                    )
                }
            }
        } else {
            // Live Testing Screen Component
            LiveQuizConsole(
                quiz = activeQuiz!!,
                viewModel = viewModel
            )
        }
    }
}

@Composable
fun QuizSelectionCard(
    quiz: Quiz,
    viewModel: LearningViewModel,
    onClick: () -> Unit
) {
    val quizScores by viewModel.quizScores.collectAsState()
    // Check if user already solved it
    val bestTry = quizScores.find { it.quizId == quiz.id }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("quiz_card_${quiz.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = viewModel.translate(quiz.titleEn, quiz.titleHi),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Badge(containerColor = MaterialTheme.colorScheme.primaryContainer) {
                    Text(
                        text = "${quiz.questions.size} Qs",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = viewModel.translate(
                    "Topic test designed for junior school preparation. Suggested time: ${quiz.durationMin} mins.",
                    "कनिष्ठ स्कूली परीक्षाओं की तैयारी के लिए डिज़ाइन किया गया टेस्ट। सुझाई गई समय सीमा: ${quiz.durationMin} मिनट।"
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Display High Score if previously attempted
                if (bestTry != null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Check, contentDescription = "Done", tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = viewModel.translate("Best Score: ${bestTry.highestScore}/${bestTry.totalQuestions}", "सर्वश्रेष्ठ अंक: ${bestTry.highestScore}/${bestTry.totalQuestions}"),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                } else {
                    Text(
                        text = viewModel.translate("Not attempted yet", "अभी तक प्रयास नहीं किया गया"),
                        style = MaterialTheme.typography.bodySmall,
                        color = EduOrange,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Button(
                    onClick = onClick,
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    modifier = Modifier.height(36.dp).testTag("start_quiz_button_${quiz.id}")
                ) {
                    Text(viewModel.translate("Start Test", "टेस्ट शुरू करें"), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
fun LiveQuizConsole(
    quiz: Quiz,
    viewModel: LearningViewModel
) {
    val currentQuestionIndex by viewModel.currentQuestionIndex.collectAsState()
    val selectedOptionIndex by viewModel.selectedOptionIndex.collectAsState()
    val correctAnswersCount by viewModel.correctAnswersCount.collectAsState()
    val quizState by viewModel.quizState.collectAsState()

    val currentQuestion = quiz.questions[currentQuestionIndex]

    // Visual Timer countdown state per question
    var timerCountdownSec by remember { mutableStateOf(30) }

    // Reset clock whenever question index shifts
    LaunchedEffect(currentQuestionIndex) {
        timerCountdownSec = 30
    }

    // Tick the clock down every second
    LaunchedEffect(currentQuestionIndex, selectedOptionIndex) {
        if (selectedOptionIndex == null) {
            while (timerCountdownSec > 0) {
                delay(1000)
                timerCountdownSec -= 1
            }
            // Auto lock into placeholder or count as wrong
            if (selectedOptionIndex == null) {
                viewModel.selectQuizOption(-1) // timeout option lock
            }
        }
    }

    if (quizState == LearningViewModel.QuizState.FINISHED) {
        // Result scorecard screen
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .background(MaterialTheme.colorScheme.secondaryContainer, shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.EmojiEvents,
                    contentDescription = "Trophy Winner",
                    tint = EduGold,
                    modifier = Modifier.size(56.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = viewModel.translate("Test Completed!", "टेस्ट समाप्त!"),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = viewModel.translate(quiz.titleEn, quiz.titleHi),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Score display
            Card(
                modifier = Modifier.width(220.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = viewModel.translate("YOUR SCORE", "आपका स्कोर"),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "$correctAnswersCount / ${quiz.questions.size}",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Black
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "+${correctAnswersCount * 15} Learning XP",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = { viewModel.startQuiz(quiz) },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(viewModel.translate("Retry Test", "पुनः प्रयास करें"))
                }
                Button(
                    onClick = { viewModel.resetQuiz() },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("dismiss_result_screen")
                ) {
                    Text(viewModel.translate("Exit Hub", "बाहर निकलें"))
                }
            }
        }
    } else {
        // Active test HUD
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Live Status Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${viewModel.translate("Question", "प्रश्न")} ${currentQuestionIndex + 1}/${quiz.questions.size}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                // Visual circular Countdown progress ring
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Timer,
                        contentDescription = "Timer",
                        tint = if (timerCountdownSec < 8) EduOrange else MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${timerCountdownSec}s",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = if (timerCountdownSec < 8) EduOrange else MaterialTheme.colorScheme.secondary
                    )
                }
            }

            // Progress bar
            LinearProgressIndicator(
                progress = { (currentQuestionIndex + 1).toFloat() / quiz.questions.size.toFloat() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
            )

            // The actual question text box
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
            ) {
                Text(
                    text = viewModel.translate(currentQuestion.questionEn, currentQuestion.questionHi),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Start,
                    modifier = Modifier.padding(16.dp)
                )
            }

            // Option selection list
            val optionsList = if (viewModel.translate("en", "hi") == "hi") currentQuestion.optionsHi else currentQuestion.optionsEn
            optionsList.forEachIndexed { optIndex, optionText ->
                val hasClicked = selectedOptionIndex != null
                val isSelected = selectedOptionIndex == optIndex
                val isCorrect = optIndex == currentQuestion.correctIndex

                // Feedback coloring logic
                val cardBorderColor = when {
                    !hasClicked -> MaterialTheme.colorScheme.outlineVariant
                    isSelected && isCorrect -> MaterialTheme.colorScheme.secondary // Green for correct selected
                    isSelected && !isCorrect -> EduOrange                           // Red for incorrect selected
                    isCorrect -> MaterialTheme.colorScheme.secondary               // highlight correct answer in green on mistake
                    else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                }

                val cardBgColor = when {
                    !hasClicked -> MaterialTheme.colorScheme.surface
                    isSelected && isCorrect -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.15f)
                    isSelected && !isCorrect -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.15f)
                    isCorrect -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.15f)
                    else -> MaterialTheme.colorScheme.surface
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = !hasClicked) { viewModel.selectQuizOption(optIndex) }
                        .testTag("quiz_option_$optIndex"),
                    colors = CardDefaults.cardColors(containerColor = cardBgColor),
                    border = BorderStroke(if (isSelected || (hasClicked && isCorrect)) 2.dp else 1.dp, cardBorderColor)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Choice letter A, B, C, D
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = ('A' + optIndex).toString(),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Text(
                            text = optionText,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier.weight(1f)
                        )

                        // Status marker icons
                        if (hasClicked) {
                            if (isCorrect) {
                                Icon(imageVector = Icons.Default.CheckCircle, contentDescription = "Correct Choice", tint = MaterialTheme.colorScheme.secondary)
                            } else if (isSelected) {
                                Icon(imageVector = Icons.Default.Cancel, contentDescription = "Wrong Choice", tint = EduOrange)
                            }
                        }
                    }
                }
            }

            // Explanation drawer visible as feedback on choosing
            AnimatedVisibility(
                visible = selectedOptionIndex != null,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.25f)),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Lightbulb, contentDescription = "Explanation", tint = EduGold, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = viewModel.translate("EXPLANATION & ANALYSIS:", "स्पष्टीकरण और विश्लेषण:"),
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = viewModel.translate(currentQuestion.explanationEn, currentQuestion.explanationHi),
                            style = MaterialTheme.typography.bodySmall,
                            lineHeight = androidx.compose.ui.unit.TextUnit.Unspecified
                        )
                    }
                }
            }

            // Action: Next Question Button
            if (selectedOptionIndex != null) {
                Button(
                    onClick = { viewModel.nextQuizQuestion() },
                    modifier = Modifier.fillMaxWidth().testTag("next_question_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = if (currentQuestionIndex + 1 == quiz.questions.size) viewModel.translate("Finish Test & View Score", "टेस्ट समाप्त करें और स्कोर देखें") else viewModel.translate("Next Question", "अगला प्रश्न"),
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(imageVector = Icons.Default.ArrowForward, contentDescription = "Next")
                }
            }
        }
    }
}
