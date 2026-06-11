package com.example

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.ui.BoloViewModel
import com.example.ui.SocialOnboardingScreen
import com.example.ui.TranslateScreen
import com.example.ui.TutorScreen
import com.example.ui.QuizCreditsScreen
import com.example.ui.theme.MyApplicationTheme
import java.util.Locale

class MainActivity : ComponentActivity(), TextToSpeech.OnInitListener {

    private val viewModel: BoloViewModel by viewModels()
    private var tts: TextToSpeech? = null
    private var isTtsReady = false

    // Voice recognition result launcher
    private val speechRecognizerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            val spokenText = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (spokenText != null) {
                viewModel.updateOriginalText(spokenText)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize Native Text To Speech Engine
        tts = TextToSpeech(this, this)

        setContent {
            MyApplicationTheme {
                val pref by viewModel.preferences.collectAsState()

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    if (!pref.completedOnboarding) {
                        SocialOnboardingScreen(
                            viewModel = viewModel,
                            modifier = Modifier.padding(innerPadding)
                        )
                    } else {
                        MainDashboardScreen(
                            viewModel = viewModel,
                            onSpeakText = { text, lang -> speakText(text, lang) },
                            onMicClick = { launchSpeechToText() },
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                }
            }
        }
    }

    // Handle vocal Speech synthesis (TTS)
    private fun speakText(text: String, lang: String) {
        if (!isTtsReady || tts == null) {
            Toast.makeText(this, "Speech engine ready nahi hai!", Toast.LENGTH_SHORT).show()
            return
        }

        // Apply locale rules based on selected target languages
        val locale = when (lang.lowercase()) {
            "hindi" -> Locale("hi", "IN")
            "english" -> Locale.US
            "spanish" -> Locale("es", "ES")
            "french" -> Locale.FRANCE
            "german" -> Locale.GERMANY
            "japanese" -> Locale.JAPAN
            else -> Locale.US
        }

        val result = tts?.setLanguage(locale)
        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            // Fallback locale standard
            tts?.setLanguage(Locale.US)
        }

        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
    }

    // Launches Native Android Speech Recognizer Dialog
    private fun launchSpeechToText() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Boliye (Speak now)...")
        }
        try {
            speechRecognizerLauncher.launch(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "Aapka device voice typing support nahi karta!", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            isTtsReady = true
        } else {
            isTtsReady = false
        }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}

@Composable
fun MainDashboardScreen(
    viewModel: BoloViewModel,
    onSpeakText: (String, String) -> Unit,
    onMicClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf(0) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Translate") },
                    label = { Text("Translate") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.Face, contentDescription = "AI Tutor") },
                    label = { Text("AI Tutor") }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Star, contentDescription = "Courses") },
                    label = { Text("Courses") }
                )
            }
        },
        modifier = modifier
    ) { innerPadding ->
        when (selectedTab) {
            0 -> TranslateScreen(
                viewModel = viewModel,
                onSpeakClick = onSpeakText,
                onMicClick = onMicClick,
                modifier = Modifier.padding(innerPadding)
            )
            1 -> TutorScreen(
                viewModel = viewModel,
                modifier = Modifier.padding(innerPadding)
            )
            2 -> QuizCreditsScreen(
                viewModel = viewModel,
                onSpeakClick = onSpeakText,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}
