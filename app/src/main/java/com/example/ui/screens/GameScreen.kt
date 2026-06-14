package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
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
import com.example.ui.viewmodel.LearningViewModel

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GameScreen(viewModel: LearningViewModel) {
    val gameActive by viewModel.gameActive.collectAsState()
    val gameMode by viewModel.gameMode.collectAsState()
    val gameScore by viewModel.gameScore.collectAsState()
    val gameStreak by viewModel.gameStreak.collectAsState()
    val gameTimeLeft by viewModel.gameTimeLeft.collectAsState()
    val cardsList by viewModel.cardsList.collectAsState()
    val selectedCardIdx by viewModel.selectedCardIdx.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()

    if (!gameActive) {
        // --- Game Lobby ---
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
                .testTag("game_lobby_root"),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Intro Header Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(MaterialTheme.colorScheme.tertiary, shape = RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.SportsEsports,
                                contentDescription = "Game Icon",
                                tint = MaterialTheme.colorScheme.onTertiary
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = viewModel.translate("Junior Match Arena", "कनिष्ठ मिलान अखाड़ा"),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = viewModel.translate(
                            "Train your brain with Class 1-8 simple matches! Match the core science and math concepts on the left with their correct answers/meanings on the right before the time runs out.",
                            "कक्षा 1 से 8 के सरल मिलानों के साथ अपने दिमाग को प्रशिक्षित करें! समय समाप्त होने से पहले बाईं ओर के बुनियादी विज्ञान/गणित अवधारणाओं को दाईं ओर के सही उत्तरों से मिलाएँ।"
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = viewModel.translate("Current Balance:", "वर्तमान बोनस:"),
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.6f)
                        )
                        Text(
                            text = "${userProfile.points} XP Points",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }
            }

            // Game Instructions Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = viewModel.translate("How to Play:", "कैसे खेलें:"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = viewModel.translate(
                            "1. Select any of the subject modes below.\n" +
                            "2. Tap a scientific concept, then tap its corresponding matching formula.\n" +
                            "3. Earn +30 points for correct matches, and build multiplier STREAKS!\n" +
                            "4. Total points won will be directly added as XP towards your Study Terminal rank.",
                            "1. नीचे दिए गए किसी भी विषय मोड का चयन करें।\n" +
                            "2. एक वैज्ञानिक अवधारणा पर टैप करें, फिर उसके संबंधित सूत्र पर टैप करें।\n" +
                            "3. प्रत्येक सही मैच के लिए +30 अंक अर्जित करें, और बड़े कॉम्बो प्राप्त करें!\n" +
                            "4. जीतने वाले सभी अंकों को सीधे आपके अध्ययन टर्मिनल रैंक में जोड़ा जाएगा।"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        lineHeight = MaterialTheme.typography.bodySmall.lineHeight * 1.3
                    )
                }
            }

            // Mode Select buttons
            Text(
                text = viewModel.translate("Select Arena Arena Subject:", "अखाड़ा विषय चुनें:"),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Physics Arena
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.startGame("physics") }
                    .testTag("start_physics_game"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Bolt,
                        contentDescription = "Physics Icon",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = viewModel.translate("Class 1-8 Science Arena", "कक्षा 1-8 विज्ञान अखाड़ा"),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = viewModel.translate("Water cycle states, plants breathing, sources of light and magnets.", "जल चक्र की अवस्थाएं, पौधों की श्वसन प्रक्रिया, प्रकाश के स्रोत और चुंबक।"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Play Physics",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Chemistry Arena
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.startGame("chemistry") }
                    .testTag("start_chemistry_game"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Science,
                        contentDescription = "Chemistry Icon",
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = viewModel.translate("Class 1-8 Chemistry Room", "कक्षा 1-8 रसायन विज्ञान कक्ष"),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = viewModel.translate("Common water formulas, oxygen inhalation, salt elements and lemon tastes.", "पानी का सामान्य सूत्र, ऑक्सीजन का अंतःश्वसन, रसोई का नमक और नींबू का स्वाद।"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Play Chemistry",
                        tint = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            // Maths Arena
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.startGame("maths") }
                    .testTag("start_maths_game"),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.3f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Calculate,
                        contentDescription = "Maths Icon",
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = viewModel.translate("Class 1-8 Maths Speedrun", "कक्षा 1-8 गणित स्पीडरुन"),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                        Text(
                            text = viewModel.translate("Rectangle areas, triangle angle sums, fractional numbers, and square perimeters.", "आयत का क्षेत्रफल, त्रिभुज के अंतःकोणों का योग, बुनियादी भिन्न और वर्ग का परिमाप।"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Play Maths",
                        tint = MaterialTheme.colorScheme.tertiary
                    )
                }
            }
        }
    } else {
        // --- Active Game Scene ---
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .testTag("active_game_root"),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Live Status Header block
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .background(
                                        if (gameTimeLeft > 15) Color.Green else Color.Red,
                                        shape = RoundedCornerShape(4.dp)
                                    )
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = when (gameMode) {
                                    "physics" -> viewModel.translate("PHYSICS FIELD", "भौतिकी अखाड़ा")
                                    "chemistry" -> viewModel.translate("CHEMISTRY ROOM", "रसायन कक्ष")
                                    else -> viewModel.translate("MATHS ARENA", "गणित स्पीडरुन")
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Text(
                            text = "Time Left: ${gameTimeLeft}s",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (gameTimeLeft > 10) MaterialTheme.colorScheme.primary else Color.Red,
                            modifier = Modifier.testTag("game_timer")
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { gameTimeLeft.toFloat() / 45f },
                        modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)),
                        color = if (gameTimeLeft > 15) MaterialTheme.colorScheme.primary else Color.Red
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = viewModel.translate("CURRENT SCORE", "वर्तमान स्कोर"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                            )
                            Text(
                                text = "$gameScore XP",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.testTag("game_score")
                            )
                        }

                        if (gameStreak > 0) {
                            Row(
                                modifier = Modifier
                                    .background(MaterialTheme.colorScheme.tertiary, shape = RoundedCornerShape(12.dp))
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Whatshot,
                                    contentDescription = "Streak",
                                    tint = Color.Yellow,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Combo x$gameStreak",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onTertiary
                                )
                            }
                        }
                    }
                }
            }

            // Cards Matching Area Grid
            Text(
                text = viewModel.translate("Tap matching pairs:", "मिलते जोड़ियों पर टैप करें:"),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .testTag("game_cards_grid"),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(cardsList) { index, card ->
                    val isSelected = selectedCardIdx == index

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(90.dp)
                            .clickable(enabled = !card.isMatched) {
                                viewModel.handleCardSelection(index)
                            }
                            .animateItemPlacement()
                            .testTag("card_$index"),
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = when {
                                card.isMatched -> Color.Green.copy(alpha = 0.15f)
                                isSelected -> MaterialTheme.colorScheme.primaryContainer
                                else -> MaterialTheme.colorScheme.surface
                            }
                        ),
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = when {
                                card.isMatched -> Color.Green
                                isSelected -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.outlineVariant
                            }
                        )
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (card.isMatched) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Matched",
                                        tint = Color.Green,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = card.text,
                                        style = MaterialTheme.typography.bodySmall,
                                        textAlign = TextAlign.Center,
                                        fontWeight = FontWeight.Medium,
                                        color = Color.Green
                                    )
                                }
                            } else {
                                Text(
                                    text = card.text,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Lower Exit Action button
            Button(
                onClick = { viewModel.quitGame() },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("game_quit_button")
            ) {
                Icon(
                    imageVector = Icons.Default.ExitToApp,
                    contentDescription = "Exit game",
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = viewModel.translate("Quit Arena", "अखाड़ा छोड़ें"),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
