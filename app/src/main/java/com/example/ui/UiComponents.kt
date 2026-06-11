package com.example.ui

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.db.SavedTranslation
import kotlinx.coroutines.launch

@Composable
fun SocialOnboardingScreen(
    viewModel: BoloViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val pref by viewModel.preferences.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // App Identity Header
        Box(
            modifier = Modifier
                .size(96.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary,
                            MaterialTheme.colorScheme.tertiary
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Face,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(56.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Bolo Learn Translate",
            fontWeight = FontWeight.Bold,
            fontSize = 32.sp,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center
        )

        Text(
            text = "Sikho English, Bolo Befikar! 🎓✨",
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.secondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp)
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Hinglish Explainer Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 480.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "App Kaise Unlocks Karein?",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Doston, is app ko hamesha ke liye free rakhne ke liye humein support karein. Niche diye gaye YouTube channel aur Instagram profile par click karke channel visit karein aur load hone ke baad wapas aayein—app turant unlock ho jayega!",
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f),
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Task Panels
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 480.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Task 1: YouTube
            TaskCard(
                title = "YouTube Channel Visit",
                handle = "@dkextream",
                isCompleted = pref.youtubeClicked,
                icon = Icons.Default.PlayArrow,
                buttonLabel = "Visit Channel 📺",
                onButtonClick = {
                    viewModel.clickYoutube()
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://youtube.com/@dkextream?si=AEF04NRzDYAPAdpo"))
                    context.startActivity(intent)
                }
            )

            // Task 2: Instagram
            TaskCard(
                title = "Instagram Profile Visit",
                handle = "@deepak.x5k",
                isCompleted = pref.instagramClicked,
                icon = Icons.Default.Share,
                buttonLabel = "Visit Profile 📸",
                onButtonClick = {
                    viewModel.clickInstagram()
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.instagram.com/deepak.x5k?igsh=MTE0d3Nmb3RxNHF5aQ=="))
                    context.startActivity(intent)
                }
            )
        }

        Spacer(modifier = Modifier.height(36.dp))

        // Unlock Action Button
        val bothTasksCompleted = pref.youtubeClicked && pref.instagramClicked
        Button(
            onClick = {
                if (bothTasksCompleted) {
                    viewModel.completeOnboarding()
                } else {
                    Toast.makeText(context, "Kripya dono links par click karein!", Toast.LENGTH_SHORT).show()
                }
            },
            enabled = bothTasksCompleted,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 480.dp)
                .height(56.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = if (bothTasksCompleted) Icons.Default.CheckCircle else Icons.Default.Warning,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (bothTasksCompleted) "App Kholein (Launch App) 🚀" else "Dono Tasks Pure Karein 🔒",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        // Credits Footer (Strict requirement)
        Text(
            text = "Credit by AI Studio and Deepak Gupta",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.8f),
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Text(
            text = "100% Free Educational Platform - No Ads, No Fees!",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun TaskCard(
    title: String,
    handle: String,
    isCompleted: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    buttonLabel: String,
    onButtonClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.cardColors(
            containerColor = if (isCompleted) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f) else MaterialTheme.colorScheme.surface
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (isCompleted) Color(0xFF4CAF50) else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = handle,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(start = 28.dp, top = 2.dp)
                )
                Text(
                    text = if (isCompleted) "Kar diya! ✅" else "Pending ⏳",
                    fontSize = 12.sp,
                    color = if (isCompleted) Color(0xFF4CAF50) else Color(0xFFFF9800),
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(start = 28.dp, top = 4.dp)
                )
            }

            Button(
                onClick = onButtonClick,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isCompleted) Color(0xFF4CAF50) else MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = if (isCompleted) Color.White else MaterialTheme.colorScheme.onSecondaryContainer
                )
            ) {
                Text(text = if (isCompleted) "Completed ✅" else buttonLabel, fontSize = 12.sp)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TranslateScreen(
    viewModel: BoloViewModel,
    onSpeakClick: (String, String) -> Unit,
    onMicClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val origText by viewModel.originalText.collectAsState()
    val transText by viewModel.translatedText.collectAsState()
    val isTranslating by viewModel.isTranslating.collectAsState()
    val errorText by viewModel.translationError.collectAsState()

    val sourceLang by viewModel.selectedSourceLang.collectAsState()
    val targetLang by viewModel.selectedTargetLang.collectAsState()

    var showSourceDropdown by remember { mutableStateOf(false) }
    var showTargetDropdown by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Lang Selector Bar
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Src Lang Selector
                Box {
                    TextButton(onClick = { showSourceDropdown = true }) {
                        Text(text = sourceLang, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Icon(imageVector = Icons.Default.KeyboardArrowDown, contentDescription = null)
                    }
                    DropdownMenu(
                        expanded = showSourceDropdown,
                        onDismissRequest = { showSourceDropdown = false }
                    ) {
                        viewModel.sourceLanguages.forEach { lang ->
                            DropdownMenuItem(
                                text = { Text(lang) },
                                onClick = {
                                    viewModel.updateSourceLang(lang)
                                    showSourceDropdown = false
                                }
                            )
                        }
                    }
                }

                // Swap Icon
                IconButton(onClick = { viewModel.swapLanguages() }) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Swap languages",
                        tint = MaterialTheme.colorScheme.secondary
                    )
                }

                // Dest Lang Selector
                Box {
                    TextButton(onClick = { showTargetDropdown = true }) {
                        Text(text = targetLang, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Icon(imageVector = Icons.Default.KeyboardArrowDown, contentDescription = null)
                    }
                    DropdownMenu(
                        expanded = showTargetDropdown,
                        onDismissRequest = { showTargetDropdown = false }
                    ) {
                        viewModel.targetLanguages.forEach { lang ->
                            DropdownMenuItem(
                                text = { Text(lang) },
                                onClick = {
                                    viewModel.updateTargetLang(lang)
                                    showTargetDropdown = false
                                }
                            )
                        }
                    }
                }
            }
        }

        // Original Text Card Input
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Apna Text Likhein ya Bolein:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    
                    if (origText.isNotEmpty()) {
                        IconButton(onClick = { viewModel.updateOriginalText("") }) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Clear input", modifier = Modifier.size(20.dp))
                        }
                    }
                }

                OutlinedTextField(
                    value = origText,
                    onValueChange = { viewModel.updateOriginalText(it) },
                    placeholder = { Text(text = "Yahan Hindi ya English me likhein...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent
                    )
                )

                // Voice mic + Action indicators
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Speech voice search
                    IconButton(
                        onClick = onMicClick,
                        modifier = Modifier
                            .background(
                                MaterialTheme.colorScheme.primaryContainer,
                                RoundedCornerShape(30)
                            )
                            .size(44.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow, // Fallback representing a microphone/play trigger in core icons safely
                            contentDescription = "Speak Input",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Button(
                        onClick = {
                            keyboardController?.hide()
                            viewModel.translateText()
                        },
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(text = "Translate ✨")
                    }
                }
            }
        }

        // Loading Overlay Spinner
        if (isTranslating) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        // Errors Screen
        if (errorText != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = errorText ?: "",
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        // Translation Outputs Panel
        AnimatedVisibility(
            visible = transText.isNotEmpty(),
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Anuvad (Translation Result):",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = transText,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    Spacer(modifier = Modifier.height(8.dp))

                    // Result Buttons: Speak, Save Bookmarks, Copy to Clipboard
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Speak Out translation
                        IconButton(onClick = { onSpeakClick(transText, targetLang) }) {
                            Icon(
                                imageVector = Icons.Default.Face, // Representing TTS nicely in default icons
                                contentDescription = "Listen to pronunciation",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }

                        // Bookmark
                        IconButton(onClick = {
                            viewModel.saveTranslation()
                            Toast.makeText(context, "Saved to Bookmarks! ⭐", Toast.LENGTH_SHORT).show()
                        }) {
                            Icon(
                                imageVector = Icons.Default.Favorite,
                                contentDescription = "Save translation",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }

                        // Copy Clipboard
                        IconButton(onClick = {
                            val clipboard = android.content.Context.CLIPBOARD_SERVICE
                            val clipService = context.getSystemService(clipboard) as android.content.Context
                            val clipboardManager = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                            val clip = android.content.ClipData.newPlainText("Bolo Translation", transText)
                            clipboardManager.setPrimaryClip(clip)
                            Toast.makeText(context, "Copied translation! 📋", Toast.LENGTH_SHORT).show()
                        }) {
                            Icon(
                                imageVector = Icons.Default.Done,
                                contentDescription = "Copy to clipboard",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TutorScreen(
    viewModel: BoloViewModel,
    modifier: Modifier = Modifier
) {
    val messages by viewModel.chatMessages.collectAsState()
    val isTutorResponding by viewModel.isChatTutorResponding.collectAsState()
    var userDraftMsg by remember { mutableStateOf("") }
    val keyboardController = LocalSoftwareKeyboardController.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Chatroom Header details
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(18.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Default.Face, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text("English AI Tutor 🎓", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text("Powered by Gemini 3.5 (100% Free)", fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)
                }
            }

            IconButton(onClick = { viewModel.clearChatHistory() }) {
                Icon(imageVector = Icons.Default.Refresh, contentDescription = "Clear Chat", tint = MaterialTheme.colorScheme.secondary)
            }
        }

        Divider(modifier = Modifier.padding(vertical = 10.dp))

        // Chats Thread
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            reverseLayout = false,
            contentPadding = PaddingValues(bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(messages) { msg ->
                ChatBubble(msg = msg)
            }

            if (isTutorResponding) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = "Tutor soch raha hai...", fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
        }

        // Action input message editor
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = userDraftMsg,
                onValueChange = { userDraftMsg = it },
                placeholder = { Text("English me talk karein...", fontSize = 14.sp) },
                shape = RoundedCornerShape(24.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
            )

            IconButton(
                onClick = {
                    if (userDraftMsg.trim().isNotEmpty()) {
                        viewModel.sendChatMessage(userDraftMsg)
                        userDraftMsg = ""
                        keyboardController?.hide()
                    }
                },
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(24.dp))
                    .size(48.dp)
            ) {
                Icon(imageVector = Icons.Default.Send, contentDescription = "Send Message", tint = Color.White)
            }
        }
    }
}

@Composable
fun ChatBubble(msg: ChatMessage) {
    val isUser = msg.isUser
    val alignment = if (isUser) Alignment.End else Alignment.Start
    val bg = if (isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp)
    val txtColor = if (isUser) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = alignment
    ) {
        Card(
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (isUser) 16.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 16.dp
            ),
            colors = CardDefaults.cardColors(containerColor = bg),
            modifier = Modifier
                .widthIn(max = 280.dp)
                .padding(horizontal = 4.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = msg.text,
                    color = txtColor,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
            }
        }
    }
}

// Interactive English Courses and Quizzes
@Composable
fun QuizCreditsScreen(
    viewModel: BoloViewModel,
    onSpeakClick: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTabSubIndex by remember { mutableStateOf(0) } // 0: Daily Phrases, 1: Quiz Challenge, 2: Saved Bokmarks & Credits

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Top sub selectors (Sub tabs inside tab 3)
        TabRow(selectedTabIndex = activeTabSubIndex, modifier = Modifier.clip(RoundedCornerShape(10.dp))) {
            Tab(selected = activeTabSubIndex == 0, onClick = { activeTabSubIndex = 0 }) {
                Text("Phrases 🗣️", modifier = Modifier.padding(12.dp), fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            Tab(selected = activeTabSubIndex == 1, onClick = { activeTabSubIndex = 1 }) {
                Text("Quiz 🏆", modifier = Modifier.padding(12.dp), fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            Tab(selected = activeTabSubIndex == 2, onClick = { activeTabSubIndex = 2 }) {
                Text("Bookmarks ⭐", modifier = Modifier.padding(12.dp), fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Content
        when (activeTabSubIndex) {
            0 -> LivePhrasesSubSection(onSpeakClick = onSpeakClick)
            1 -> QuizSubSection(viewModel = viewModel)
            2 -> BookmarksAndCreditsSubSection(viewModel = viewModel, onSpeakClick = onSpeakClick)
        }
    }
}

@Composable
fun LivePhrasesSubSection(
    onSpeakClick: (String, String) -> Unit
) {
    val dailyUsefulPhrases = listOf(
        "How are you?" to "Aap kaise hain? (आप कैसे हैं?)",
        "What is your name?" to "Aapka naam kya hai? (आपका नाम क्या है?)",
        "I need some support" to "Mujhe thodi sahayata chahiye (मुझे थोड़ी सहायता चाहिए)",
        "Where is the market?" to "Bazar kahan hai? (बाज़ार कहाँ है?)",
        "Pleased to meet you!" to "Aapse milkar khushi hui (आपसे मिलकर खुशी हुई!)",
        "Thank you very much!" to "Aapka bahut-bahut dhanyavad (आपका बहुत-बहुत धन्यवाद!)",
        "I am learning English." to "Main English seekh raha hu (मैं इंग्लिश सीख रहा हूँ।)",
        "Can you speak slowly?" to "Kya aap dheere bol sakte hain? (क्या आप धीरे बोल सकते हैं?)",
        "Have a nice day!" to "Aapka din shubh rahe (आपका दिन शुभ रहे!)"
    )

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text(
                text = "Rozana Bolchal ke English Vakya (Daily Phrases)",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        items(dailyUsefulPhrases) { phrase ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = phrase.first, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = phrase.second, fontSize = 13.sp, color = MaterialTheme.colorScheme.secondary)
                    }

                    IconButton(onClick = { onSpeakClick(phrase.first, "English") }) {
                        Icon(imageVector = Icons.Default.Face, contentDescription = "Speak option", tint = MaterialTheme.colorScheme.secondary)
                    }
                }
            }
        }
    }
}

@Composable
fun QuizSubSection(viewModel: BoloViewModel) {
    val currentIdx by viewModel.currentQuizIndex.collectAsState()
    val score by viewModel.quizScore.collectAsState()
    val selAnswer by viewModel.selectedQuizAnswer.collectAsState()
    val isAnswered by viewModel.quizIsAnswered.collectAsState()
    val isFinished by viewModel.isQuizFinished.collectAsState()
    val prefs by viewModel.preferences.collectAsState()

    if (isFinished) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Star,
                contentDescription = null,
                tint = Color(0xFFFFC107),
                modifier = Modifier.size(72.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Mubarak Ho! Quiz Completed! 🎉",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Score: $score / ${viewModel.quizQuestions.size}",
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "All-Time High Score: ${kotlin.math.max(score, prefs.quizHighScore)}",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(30.dp))
            Button(onClick = { viewModel.resetQuiz() }) {
                Text("Dobara Kheleinand Learn! 🔄")
            }
        }
    } else {
        val q = viewModel.quizQuestions[currentIdx]

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header stats
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Question ${currentIdx + 1} of ${viewModel.quizQuestions.size}",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                     text = "Score: $score",
                     fontWeight = FontWeight.Bold,
                     fontSize = 14.sp,
                     color = MaterialTheme.colorScheme.primary
                )
            }

            // Progress bar
            LinearProgressIndicator(
                progress = (currentIdx + 1).toFloat() / viewModel.quizQuestions.size,
                modifier = Modifier.fillMaxWidth()
            )

            // Question Card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = q.question,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(18.dp)
                )
            }

            // Options Selection Buttons
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                q.options.forEach { option ->
                    val isSelected = selAnswer == option
                    val isCorrect = option == q.correctAnswer
                    
                    val cardBg = when {
                        !isAnswered -> MaterialTheme.colorScheme.surface
                        isSelected && isCorrect -> Color(0xFFC8E6C9) // Friendly green
                        isSelected && !isCorrect -> Color(0xFFFFCDD2) // Friendly red
                        isCorrect -> Color(0xFFC8E6C9) // Always show correct answer in green
                        else -> MaterialTheme.colorScheme.surface
                    }

                    val cardBorderColor = when {
                        !isAnswered -> MaterialTheme.colorScheme.outlineVariant
                        isSelected || isCorrect -> Color.Transparent
                        else -> MaterialTheme.colorScheme.outlineVariant
                    }

                    Card(
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = cardBg),
                        border = BorderStroke(1.dp, cardBorderColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !isAnswered) { viewModel.selectQuizAnswer(option) }
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = option,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            if (isAnswered) {
                                Icon(
                                    imageVector = if (isCorrect) Icons.Default.Check else Icons.Default.Close,
                                    contentDescription = null,
                                    tint = if (isCorrect) Color(0xFF388E3C) else Color(0xFFD32F2F)
                                )
                            }
                        }
                    }
                }
            }

            // Explanatory Panel
            if (isAnswered) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Grammar Explanation:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = q.explanation, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                    }
                }

                Button(
                    onClick = { viewModel.nextQuizQuestion() },
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Agla Sawal (Next) ➡️")
                }
            }
        }
    }
}

@Composable
fun BookmarksAndCreditsSubSection(
    viewModel: BoloViewModel,
    onSpeakClick: (String, String) -> Unit
) {
    val savedLists by viewModel.savedTranslations.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Bookmarks title
        Text(
            text = "Saved Bookmarked Translations ⭐",
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.primary
        )

        if (savedLists.isEmpty()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Koi bookmark abhi nahi hai. Translate tab me jaakar translation ke star button par click karein!",
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            savedLists.forEach { bookmark ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${bookmark.sourceLang} ➔ ${bookmark.targetLang}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.Bold
                            )

                            Row {
                                IconButton(onClick = { onSpeakClick(bookmark.translatedText, bookmark.targetLang) }) {
                                    Icon(imageVector = Icons.Default.Face, contentDescription = "TTS playback", modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { viewModel.deleteBookmark(bookmark) }) {
                                    Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = bookmark.originalText, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(text = bookmark.translatedText, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Divider()
        Spacer(modifier = Modifier.height(8.dp))

        // Credits Segment (Strict user's request)
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "APPLICATION CREDITS",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Crafted with ❤️ by AI Studio and Deepak Gupta",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Yeh app sabhi sikhne walo ke liye hamesha ke liye 100% free hai. Iska udeshya bina kisi shulk ke sabhi bhashao ka anuvad aur sikhna aasan banana hai.",
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(12.dp))
                
                // Extra verification debug option button to clear/reset onboarding state
                OutlinedButton(
                    onClick = { viewModel.resetOnboarding() },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("De-authorize (Show Onboarding Task Screen Again)", fontSize = 11.sp)
                }
            }
        }
    }
}
