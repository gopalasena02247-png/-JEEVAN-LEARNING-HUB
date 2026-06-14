package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.EduGold
import com.example.ui.viewmodel.LearningViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsOverlay(
    viewModel: LearningViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val userProfile by viewModel.userProfile.collectAsState()

    var showContactForm by remember { mutableStateOf(false) }
    var showPrivacyPolicy by remember { mutableStateOf(false) }
    var showTerms by remember { mutableStateOf(false) }
    var showFeedbackForm by remember { mutableStateOf(false) }
    var showAboutApp by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .testTag("settings_overlay"),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(16.dp)
            ) {
                // Settings Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings Icon",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = viewModel.translate("Settings", "सेटिंग्स"),
                            style = MaterialTheme.styleScheme.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_settings")
                    ) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Scrollable List of Settings
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                ) {
                    // Title: Aesthetics
                    Text(
                        text = viewModel.translate("Preferences", "प्राथमिकताएं"),
                        style = MaterialTheme.styleScheme.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    // Dark mode toggle
                    SettingsRowCard(
                        icon = if (userProfile.isDarkMode) Icons.Default.DarkMode else Icons.Default.LightMode,
                        title = viewModel.translate("Dark Mode", "डार्क मोड"),
                        subtitle = viewModel.translate("Set comfortable dark canvas", "आंखों के आराम के लिए डार्क मोड"),
                        tag = "theme_toggle_row"
                    ) {
                        Switch(
                            checked = userProfile.isDarkMode,
                            onCheckedChange = { viewModel.toggleTheme() },
                            modifier = Modifier.testTag("dark_mode_switch")
                        )
                    }

                    // Language toggler
                    SettingsRowCard(
                        icon = Icons.Default.Language,
                        title = viewModel.translate("App Language", "भाषा चुनें"),
                        subtitle = viewModel.translate("Switch English & Hindi", "अंग्रेजी और हिंदी चुनें"),
                        tag = "language_selector_row"
                    ) {
                        Row {
                            Button(
                                onClick = { viewModel.selectLanguage("en") },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (userProfile.language == "en") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = if (userProfile.language == "en") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                shape = RoundedCornerShape(topStart = 8.dp, bottomStart = 8.dp),
                                modifier = Modifier.height(36.dp).testTag("lang_en_button")
                            ) {
                                Text("EN")
                            }
                            Button(
                                onClick = { viewModel.selectLanguage("hi") },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (userProfile.language == "hi") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    contentColor = if (userProfile.language == "hi") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                shape = RoundedCornerShape(topEnd = 8.dp, bottomEnd = 8.dp),
                                modifier = Modifier.height(36.dp).testTag("lang_hi_button")
                            ) {
                                Text("हिन्दी")
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Title: App Actions
                    Text(
                        text = viewModel.translate("App & Support", "ऐप और सहायता"),
                        style = MaterialTheme.styleScheme.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    // Share app
                    SettingsRowCard(
                        icon = Icons.Default.Share,
                        title = viewModel.translate("Share App", "ऐप साझा करें"),
                        subtitle = viewModel.translate("Invite friends to study together", "दोस्तों को अध्ययन के लिए आमंत्रित करें"),
                        tag = "share_app_row"
                    ) {
                        IconButton(
                            onClick = { viewModel.handleShareApp(context) },
                            modifier = Modifier.testTag("share_button")
                        ) {
                            Icon(imageVector = Icons.Default.ArrowForwardIos, contentDescription = "Share", modifier = Modifier.size(16.dp))
                        }
                    }

                    // Contact us
                    SettingsRowCard(
                        icon = Icons.Default.Email,
                        title = viewModel.translate("Contact Us", "हमसे संपर्क करें"),
                        subtitle = viewModel.translate("Need Help? Drop a message", "मदद चाहिए? संदेश भेजें"),
                        tag = "contact_us_row"
                    ) {
                        IconButton(
                            onClick = { showContactForm = true },
                            modifier = Modifier.testTag("contact_us_trigger")
                        ) {
                            Icon(imageVector = Icons.Default.ArrowForwardIos, contentDescription = "Contact")
                        }
                    }

                    // Feedback Option
                    SettingsRowCard(
                        icon = Icons.Default.RateReview,
                        title = viewModel.translate("Submit Feedback", "प्रतिक्रिया दें"),
                        subtitle = viewModel.translate("Help us improve your studies", "ऐप को बेहतर बनाने में मदद करें"),
                        tag = "feedback_row"
                    ) {
                        IconButton(
                            onClick = { showFeedbackForm = true },
                            modifier = Modifier.testTag("feedback_trigger")
                        ) {
                            Icon(imageVector = Icons.Default.ArrowForwardIos, contentDescription = "Feedback")
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Title: Legals & Information
                    Text(
                        text = viewModel.translate("Legal & About", "कानूनी और विवरण"),
                        style = MaterialTheme.styleScheme.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    // About application
                    SettingsRowCard(
                        icon = Icons.Default.Info,
                        title = viewModel.translate("About App", "ऐप के बारे में"),
                        subtitle = viewModel.translate("Who we are & our mission", "हमारा उद्देश्य और विशेषताएं"),
                        tag = "about_row"
                    ) {
                        IconButton(
                            onClick = { showAboutApp = true }
                        ) {
                            Icon(imageVector = Icons.Default.ArrowForwardIos, contentDescription = "About")
                        }
                    }

                    // Privacy Policy
                    SettingsRowCard(
                        icon = Icons.Default.Security,
                        title = viewModel.translate("Privacy Policy", "गोपनीयता नीति"),
                        subtitle = viewModel.translate("How we protect student data", "आपके डेटा की सुरक्षा कैसे होती है"),
                        tag = "privacy_row"
                    ) {
                        IconButton(
                            onClick = { showPrivacyPolicy = true }
                        ) {
                            Icon(imageVector = Icons.Default.ArrowForwardIos, contentDescription = "Privacy Policy")
                        }
                    }

                    // Terms & Conditions
                    SettingsRowCard(
                        icon = Icons.Default.Description,
                        title = viewModel.translate("Terms & Conditions", "नियम एवं शर्तें"),
                        subtitle = viewModel.translate("User agreement of Jeevan Hub", "जीवन हब का उपयोगकर्ता समझौता"),
                        tag = "terms_row"
                    ) {
                        IconButton(
                            onClick = { showTerms = true }
                        ) {
                            Icon(imageVector = Icons.Default.ArrowForwardIos, contentDescription = "Terms")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Footer section (App Version)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "JEEVAN LEARNING HUB - Offline Engine",
                            style = MaterialTheme.styleScheme.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = viewModel.translate("App Version: 2.4.0 (Stable Build)", "ऐप संस्करण: 2.4.0 (स्थिर बिल्ड)"),
                            style = MaterialTheme.styleScheme.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        }
    }

    // --- Sub Dialogs Implementation ---

    // 1. Contact Us Dialog
    if (showContactForm) {
        var queryName by remember { mutableStateOf("") }
        var queryEmail by remember { mutableStateOf("") }
        var queryMessage by remember { mutableStateOf("") }
        var formSaved by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showContactForm = false },
            title = { Text(text = viewModel.translate("Contact Support", "सहायता से संपर्क करें")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (!formSaved) {
                        OutlinedTextField(
                            value = queryName,
                            onValueChange = { queryName = it },
                            label = { Text(viewModel.translate("Full Name", "पूरा नाम")) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = queryEmail,
                            onValueChange = { queryEmail = it },
                            label = { Text("Email Address") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = queryMessage,
                            onValueChange = { queryMessage = it },
                            label = { Text(viewModel.translate("Query / Problem Desk", "आपका प्रश्न / समस्या")) },
                            modifier = Modifier.fillMaxWidth().height(100.dp)
                        )
                    } else {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Success",
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(56.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = viewModel.translate("Ticket Raised Successfully!", "टिकट सफलतापूर्वक दर्ज की गई!"),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = viewModel.translate("Our tutors will reply within 2 hours.", "हमारे शिक्षक 2 घंटे के भीतर जवाब देंगे।"),
                                style = MaterialTheme.styleScheme.bodySmall,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            },
            confirmButton = {
                if (!formSaved) {
                    Button(
                        onClick = {
                            if (queryName.isBlank() || queryMessage.isBlank()) {
                                Toast.makeText(context, "Please fill in all details", Toast.LENGTH_SHORT).show()
                            } else {
                                formSaved = true
                                viewModel.addEarnedPoints(10) // reward for contact interaction
                            }
                        }
                    ) {
                        Text(viewModel.translate("Submit", "जमा करें"))
                    }
                } else {
                    Button(onClick = { showContactForm = false }) {
                        Text(viewModel.translate("Close", "बंद करें"))
                    }
                }
            },
            dismissButton = {
                if (!formSaved) {
                    TextButton(onClick = { showContactForm = false }) {
                        Text(viewModel.translate("Cancel", "रद्द करें"))
                    }
                }
            }
        )
    }

    // 2. Feedback Dialog
    if (showFeedbackForm) {
        var remarks by remember { mutableStateOf("") }
        var rating by remember { mutableStateOf(5) }
        var isSubmitted by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showFeedbackForm = false },
            title = { Text(text = viewModel.translate("Tell Us Your Experience", "हमें अपना अनुभव बताएं")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (!isSubmitted) {
                        Text(viewModel.translate("Rate Jeevan Learning Hub:", "जीवन लर्निंग हब को रेटिंग दें:"))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            (1..5).forEach { starIndex ->
                                IconButton(onClick = { rating = starIndex }) {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = "$starIndex Stars",
                                        tint = if (starIndex <= rating) EduGold else MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier.size(36.dp)
                                    )
                                }
                            }
                        }
                        OutlinedTextField(
                            value = remarks,
                            onValueChange = { remarks = it },
                            label = { Text(viewModel.translate("Any suggestions for Class 1-8 topics?", "कक्षा 1-8 विषयों के लिए सुझाव?")) },
                            modifier = Modifier.fillMaxWidth().height(80.dp)
                        )
                    } else {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(imageVector = Icons.Default.ThumbUp, contentDescription = "Thumb Up", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(48.dp))
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = viewModel.translate("Thank you for your feedback!", "प्रतिक्रिया के लिए धन्यवाद!"),
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.styleScheme.titleMedium
                            )
                        }
                    }
                }
            },
            confirmButton = {
                if (!isSubmitted) {
                    Button(
                        onClick = {
                            isSubmitted = true
                            viewModel.addEarnedPoints(15) // small reward for feedback
                            Toast.makeText(context, "Feedback Submitted!", Toast.LENGTH_SHORT).show()
                        }
                    ) {
                        Text(viewModel.translate("Submit", "जमा करें"))
                    }
                } else {
                    Button(onClick = { showFeedbackForm = false }) {
                        Text(viewModel.translate("Close", "बंद करें"))
                    }
                }
            }
        )
    }

    // 3. About App Dialog
    if (showAboutApp) {
        AlertDialog(
            onDismissRequest = { showAboutApp = false },
            title = { Text(text = "About Jeevan Hub") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "📚 Jeevan Learning Hub",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.styleScheme.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = viewModel.translate(
                            "Jeevan Learning Hub is a high-fidelity, secure offline learning console designed beautifully for school students in Classes 1 to 8. We offer curated curricula, robust quizzes, automated progress logs, match play games, and badges to make your academic success joyful.",
                            "जीवन लर्निंग हब एक उच्च-गुणवत्ता वाला, सुरक्षित ऑफ़लाइन सीखने का कंसोल है जिसे विशेष रूप से कक्षा 1 से 8 के स्कूली छात्रों के लिए डिज़ाइन किया गया है। हम आपकी शैक्षणिक सफलता को आनंदमयी बनाने के लिए विशेष पाठ्यक्रम, रोमांचक प्रश्नोत्तरी, स्वचालित प्रगति लॉग, मिलान खेल और बैच प्रदान करते हैं।"
                        ),
                        textAlign = TextAlign.Justify,
                        style = MaterialTheme.styleScheme.bodyMedium
                    )
                    Divider(modifier = Modifier.padding(vertical = 6.dp))
                    Text(text = "Key Modules Included:", fontWeight = FontWeight.Bold, style = MaterialTheme.styleScheme.labelLarge)
                    Text("• Micro-Classroom Video Simulators\n• High-Value Class notes\n• Interactive Quizzes with Instant Feedbacks\n• Study Target Monitor with focus timers\n• Unified Certificate Generator")
                }
            },
            confirmButton = {
                Button(onClick = { showAboutApp = false }) {
                    Text("OK")
                }
            }
        )
    }

    // 4. Privacy Policy Dialog
    if (showPrivacyPolicy) {
        AlertDialog(
            onDismissRequest = { showPrivacyPolicy = false },
            title = { Text(text = viewModel.translate("Privacy Policy", "गोपनीयता नीति")) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(
                        text = "Last updated: June 2026\n\n1. Information Collection\nWe respect student privacy. This app runs completely offline locally inside safe sandbox environments. No study patterns, typed contact responses, or notes are uploaded to corporate clouds.\n\n2. Database Encryptions\nYour Room database matches industry standards for device isolation. Bookmarks are encrypted locally.\n\n3. Contact Security\nYour contact form acts inside simulation channels to aid practice and doesn't route user information onward.",
                        style = MaterialTheme.styleScheme.bodySmall
                    )
                }
            },
            confirmButton = {
                Button(onClick = { showPrivacyPolicy = false }) {
                    Text("Understood")
                }
            }
        )
    }

    // 5. Terms & Conditions
    if (showTerms) {
        AlertDialog(
            onDismissRequest = { showTerms = false },
            title = { Text(text = viewModel.translate("Terms & Conditions", "नियम एवं शर्तें")) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(
                        text = "1. Utilization License\nJEEVAN LEARNING HUB grants a personal, revocable, non-exclusive license to students preparing for academic classes and school examinations.\n\n2. Study Analytics\nAll progress bars, medals, and credentials are state computations saved purely inside this terminal instance. Resetting application configurations will restore progress back to zero.\n\n3. Intellectual Property\nStudy sheets, notes, formulas, and mock problems are educational contents curated under open education initiatives for school students.",
                        style = MaterialTheme.styleScheme.bodySmall
                    )
                }
            },
            confirmButton = {
                Button(onClick = { showTerms = false }) {
                    Text("Accept")
                }
            }
        )
    }
}

@Composable
fun SettingsRowCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    tag: String,
    actionArea: @Composable () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp)
            .testTag(tag),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(8.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(text = title, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyLarge)
                    Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                }
            }
            Box(modifier = Modifier.padding(start = 8.dp)) {
                actionArea()
            }
        }
    }
}

private val MaterialTheme.styleScheme: androidx.compose.material3.Typography
    @Composable
    @ReadOnlyComposable
    get() = this.typography

