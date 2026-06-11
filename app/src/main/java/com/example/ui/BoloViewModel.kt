package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.api.*
import com.example.db.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class ChatMessage(
    val isUser: Boolean,
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

class BoloViewModel(application: Application) : AndroidViewModel(application) {

    private val db = BoloDatabase.getInstance(application)
    private val prefDao = db.userPreferenceDao
    private val translationDao = db.savedTranslationDao

    // User Preferences Flow (Onboarding, Scores)
    val preferences: StateFlow<UserPreference> = prefDao.getPreferenceFlow()
        .filterNotNull()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserPreference()
        )

    init {
        // Initialize preferences if not present
        viewModelScope.launch(Dispatchers.IO) {
            val pref = prefDao.getPreference()
            if (pref == null) {
                prefDao.insert(UserPreference())
            }
        }
    }

    // Saved Bookmarked Translations
    val savedTranslations: StateFlow<List<SavedTranslation>> = translationDao.getAllSaved()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Current Translation State
    private val _originalText = MutableStateFlow("")
    val originalText: StateFlow<String> = _originalText.asStateFlow()

    private val _translatedText = MutableStateFlow("")
    val translatedText: StateFlow<String> = _translatedText.asStateFlow()

    private val _isTranslating = MutableStateFlow(false)
    val isTranslating: StateFlow<Boolean> = _isTranslating.asStateFlow()

    private val _translationError = MutableStateFlow<String?>(null)
    val translationError: StateFlow<String?> = _translationError.asStateFlow()

    val sourceLanguages = listOf("Auto-Detect", "Hindi", "English", "Sanskrit", "Spanish", "French", "German", "Japanese")
    val targetLanguages = listOf("English", "Hindi", "Sanskrit", "Spanish", "French", "German", "Japanese")

    private val _selectedSourceLang = MutableStateFlow("Auto-Detect")
    val selectedSourceLang: StateFlow<String> = _selectedSourceLang.asStateFlow()

    private val _selectedTargetLang = MutableStateFlow("English")
    val selectedTargetLang: StateFlow<String> = _selectedTargetLang.asStateFlow()

    fun updateOriginalText(text: String) {
        _originalText.value = text
    }

    fun updateSourceLang(lang: String) {
        _selectedSourceLang.value = lang
    }

    fun updateTargetLang(lang: String) {
        _selectedTargetLang.value = lang
    }

    fun swapLanguages() {
        if (_selectedSourceLang.value != "Auto-Detect") {
            val temp = _selectedSourceLang.value
            _selectedSourceLang.value = _selectedTargetLang.value
            _selectedTargetLang.value = temp
            
            val tempText = _originalText.value
            _originalText.value = _translatedText.value
            _translatedText.value = tempText
        }
    }

    // Save Preference Click Tasks
    fun clickYoutube() {
        viewModelScope.launch(Dispatchers.IO) {
            val current = prefDao.getPreference() ?: UserPreference()
            prefDao.insert(current.copy(youtubeClicked = true))
        }
    }

    fun clickInstagram() {
        viewModelScope.launch(Dispatchers.IO) {
            val current = prefDao.getPreference() ?: UserPreference()
            prefDao.insert(current.copy(instagramClicked = true))
        }
    }

    fun completeOnboarding() {
        viewModelScope.launch(Dispatchers.IO) {
            val current = prefDao.getPreference() ?: UserPreference()
            prefDao.insert(current.copy(completedOnboarding = true))
        }
    }

    fun resetOnboarding() {
        viewModelScope.launch(Dispatchers.IO) {
            val current = prefDao.getPreference() ?: UserPreference()
            prefDao.insert(current.copy(
                youtubeClicked = false,
                instagramClicked = false,
                completedOnboarding = false
            ))
        }
    }

    // Call Gemini for translation
    fun translateText() {
        val text = _originalText.value.trim()
        if (text.isEmpty()) return

        _isTranslating.value = true
        _translationError.value = null

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val apiKey = BuildConfig.GEMINI_API_KEY
                val source = _selectedSourceLang.value
                val target = _selectedTargetLang.value

                val prompt = """
                    You are an expert bilingual direct translation engine. 
                    Translate the following text exactly from $source to $target. 
                    If auto-detect is requested, detect the language first.
                    Provide ONLY the translated words directly, do not add any quotes, greetings, explanations, notes or other texts. 
                    Text to translate:
                    "$text"
                """.trimIndent()

                val request = GenerateContentRequest(
                    contents = listOf(Content(parts = listOf(Part(text = prompt)))),
                    generationConfig = GenerationConfig(temperature = 0.3f)
                )

                val response = RetrofitClient.service.generateContent(apiKey, request)
                val responseText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text?.trim()
                
                withContext(Dispatchers.Main) {
                    if (!responseText.isNullOrEmpty()) {
                        // Strip wrapping quotes if LLM added them
                        var cleanResult = responseText
                        if (cleanResult.startsWith("\"") && cleanResult.endsWith("\"")) {
                            cleanResult = cleanResult.substring(1, cleanResult.length - 1)
                        }
                        _translatedText.value = cleanResult
                    } else {
                        _translationError.value = "Kripya apne internets/key check karein."
                    }
                    _isTranslating.value = false
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    _translationError.value = "Error: Translate nahi ho saka. Connection check karein!"
                    _isTranslating.value = false
                }
            }
        }
    }

    // Save current translation
    fun saveTranslation() {
        val orig = _originalText.value
        val trans = _translatedText.value
        if (orig.isEmpty() || trans.isEmpty()) return

        viewModelScope.launch(Dispatchers.IO) {
            translationDao.insert(
                SavedTranslation(
                    originalText = orig,
                    translatedText = trans,
                    sourceLang = _selectedSourceLang.value,
                    targetLang = _selectedTargetLang.value
                )
            )
        }
    }

    fun deleteBookmark(translation: SavedTranslation) {
        viewModelScope.launch(Dispatchers.IO) {
            translationDao.delete(translation)
        }
    }

    // --- English AI Conversational Tutor State ---
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage(
                isUser = false,
                text = "Hello! Main aapka English AI Study Tutor hu. Niche English me likhein, main aapki sentences correct karunga aur aapse baatein karunga! (Aap Hindi me bhi likh sakte hain, main clear hindi explanation de dunga! Practice karte hain!)"
            )
        )
    )
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _isChatTutorResponding = MutableStateFlow(false)
    val isChatTutorResponding: StateFlow<Boolean> = _isChatTutorResponding.asStateFlow()

    fun sendChatMessage(userText: String) {
        if (userText.trim().isEmpty()) return

        val newMessage = ChatMessage(isUser = true, text = userText)
        _chatMessages.value = _chatMessages.value + newMessage
        _isChatTutorResponding.value = true

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val apiKey = BuildConfig.GEMINI_API_KEY
                
                // Keep history simple for prototype constraints but effective
                val recentHistory = _chatMessages.value.takeLast(10).map { msg ->
                    if (msg.isUser) "Student: ${msg.text}" else "Tutor: ${msg.text}"
                }.joinToString("\n")

                val systemPrompt = """
                    You are "Deepak Learn App's Friendly English Tutor" created by AI Studio and Deepak Gupta. 
                    Your goal is to teach English to Hindi speakers. 
                    Be friendly, patient, and polite. 
                    Analyze the Student's English in their last message. If there are any grammatical errors, point them out gently, correct them, and explain in simple Hinglish (Hindi + English) so they actually understand. 
                    Then, reply with a short, easy English conversation question so they can naturally reply and practice speaking. Keep responses concise (under 4 sentences).
                    
                    Conversation History so far:
                    $recentHistory
                """.trimIndent()

                val request = GenerateContentRequest(
                    contents = listOf(Content(parts = listOf(Part(text = systemPrompt)))),
                    generationConfig = GenerationConfig(temperature = 0.7f),
                    systemInstruction = Content(parts = listOf(Part(text = "Teach English patiently using Hinglish/English. Always credit AI Studio and Deepak Gupta if asked.")))
                )

                val response = RetrofitClient.service.generateContent(apiKey, request)
                val responseText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text ?: "Nikal nahi saka! Try again."

                withContext(Dispatchers.Main) {
                    _chatMessages.value = _chatMessages.value + ChatMessage(isUser = false, text = responseText)
                    _isChatTutorResponding.value = false
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    _chatMessages.value = _chatMessages.value + ChatMessage(isUser = false, text = "Oops, connection error! Kripya connection check karein.")
                    _isChatTutorResponding.value = false
                }
            }
        }
    }

    fun clearChatHistory() {
        _chatMessages.value = listOf(
            ChatMessage(
                isUser = false,
                text = "Chat history saaf ho gayi! Aaiye naye sire se practice karein. Niche koi bhi English ya Hindi sentence likhiye!"
            )
        )
    }

    // --- Interactive Quiz State ---
    data class QuizQuestion(
        val question: String,
        val options: List<String>,
        val correctAnswer: String,
        val explanation: String
    )

    val quizQuestions = listOf(
        QuizQuestion(
            question = "Translate into English: 'मेरा नाम दीपक है'",
            options = listOf("My name was Deepak", "My name are Deepak", "My name is Deepak", "I is Deepak"),
            correctAnswer = "My name is Deepak",
            explanation = "Present simple terms use 'is' for singular subject 'name'."
        ),
        QuizQuestion(
            question = "Choose the correct grammatically correct sentence:",
            options = listOf("I goes to school daily", "I go to school daily", "I going to school daily", "I does goes to school"),
            correctAnswer = "I go to school daily",
            explanation = "With first person pronoun 'I' we use the base verb 'go' in present simple tense."
        ),
        QuizQuestion(
            question = "Translate 'पानी पियो' into English",
            options = listOf("Eat water", "Swim water", "Drink water", "Play water"),
            correctAnswer = "Drink water",
            explanation = "'Liquid' elements are 'drunk', not eaten or played."
        ),
        QuizQuestion(
            question = "What is the English meaning of 'धन्यवाद'?",
            options = listOf("Sorry", "Hello", "Thank you", "Excuse me"),
            correctAnswer = "Thank you",
            explanation = "'धन्यवाद' expresses gratitude, which translates to 'Thank you'."
        ),
        QuizQuestion(
            question = "Fill in the blank: 'He ______ playing cricket yesterday.'",
            options = listOf("is", "was", "were", "are"),
            correctAnswer = "was",
            explanation = "Yesterday points to past continuous tense, where singular subject 'He' takes 'was'."
        ),
        QuizQuestion(
            question = "Translate 'किताब' into English:",
            options = listOf("Pen", "Notebook", "Chair", "Book"),
            correctAnswer = "Book",
            explanation = "'किताब' is directly translated as 'Book'."
        ),
        QuizQuestion(
            question = "Choose the correct opposite of 'Happy' (खुश):",
            options = listOf("Beautiful", "Sad", "Fast", "Angry"),
            correctAnswer = "Sad",
            explanation = "Opposite of Happy is Sad (उदास/दुखी)."
        )
    )

    private val _currentQuizIndex = MutableStateFlow(0)
    val currentQuizIndex: StateFlow<Int> = _currentQuizIndex.asStateFlow()

    private val _quizScore = MutableStateFlow(0)
    val quizScore: StateFlow<Int> = _quizScore.asStateFlow()

    private val _selectedQuizAnswer = MutableStateFlow<String?>(null)
    val selectedQuizAnswer: StateFlow<String?> = _selectedQuizAnswer.asStateFlow()

    private val _quizIsAnswered = MutableStateFlow(false)
    val quizIsAnswered: StateFlow<Boolean> = _quizIsAnswered.asStateFlow()

    private val _isQuizFinished = MutableStateFlow(false)
    val isQuizFinished: StateFlow<Boolean> = _isQuizFinished.asStateFlow()

    fun selectQuizAnswer(answer: String) {
        if (_quizIsAnswered.value) return
        _selectedQuizAnswer.value = answer
        _quizIsAnswered.value = true

        val currentQuestion = quizQuestions[_currentQuizIndex.value]
        if (answer == currentQuestion.correctAnswer) {
            _quizScore.value += 1
        }
    }

    fun nextQuizQuestion() {
        if (_currentQuizIndex.value + 1 < quizQuestions.size) {
            _currentQuizIndex.value += 1
            _selectedQuizAnswer.value = null
            _quizIsAnswered.value = false
        } else {
            _isQuizFinished.value = true
            // Save High Score to DB
            viewModelScope.launch(Dispatchers.IO) {
                val currentPref = prefDao.getPreference() ?: UserPreference()
                if (_quizScore.value > currentPref.quizHighScore) {
                    prefDao.insert(currentPref.copy(quizHighScore = _quizScore.value))
                }
            }
        }
    }

    fun resetQuiz() {
        _currentQuizIndex.value = 0
        _quizScore.value = 0
        _selectedQuizAnswer.value = null
        _quizIsAnswered.value = false
        _isQuizFinished.value = false
    }
}
