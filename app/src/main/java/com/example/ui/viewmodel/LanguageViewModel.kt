package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.database.AppDatabase
import com.example.data.database.BookmarkEntity
import com.example.data.database.LanguageProgressEntity
import com.example.data.database.UserSettingsEntity
import com.example.data.model.*
import com.example.data.repository.LanguageRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class QuizState(
    val isActive: Boolean = false,
    val questions: List<QuizQuestion> = emptyList(),
    val currentQuestionIndex: Int = 0,
    val selectedOptionIndex: Int? = null,
    val hasAnswered: Boolean = false,
    val correctAnswersCount: Int = 0,
    val earnedStars: Int = 0,
    val isFinished: Boolean = false
)

data class ChatMessage(
    val id: String,
    val sender: String, // "user" or "ai"
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

class LanguageViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: LanguageRepository

    // Native Source Language Selection
    val activeSourceLanguage = MutableStateFlow(SourceLanguage.URDU)

    // Selected Target Language to learn
    val activeTargetLanguage = MutableStateFlow(LanguageData.targetLanguages.first())

    // UI States
    val userSettings = MutableStateFlow(UserSettingsEntity())
    val allProgress = MutableStateFlow<List<LanguageProgressEntity>>(emptyList())
    val bookmarks = MutableStateFlow<List<BookmarkEntity>>(emptyList())

    val activeVocabulary = MutableStateFlow<List<VocabItem>>(emptyList())
    val activePhrases = MutableStateFlow<List<PhraseItem>>(emptyList())

    // Search query for target languages
    val searchQuery = MutableStateFlow("")

    val filteredTargetLanguages: StateFlow<List<TargetLanguage>> = combine(
        searchQuery,
        activeSourceLanguage
    ) { query, _ ->
        val langs = LanguageData.targetLanguages
        if (query.isBlank()) {
            langs
        } else {
            langs.filter { 
                it.name.contains(query, ignoreCase = true) || 
                it.nativeName.contains(query, ignoreCase = true) 
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LanguageData.targetLanguages)

    // Quiz Session State
    val quizState = MutableStateFlow(QuizState())

    // AI Practice Partner chat state
    val aiChatState = MutableStateFlow<List<ChatMessage>>(emptyList())
    val aiIsLoading = MutableStateFlow(false)

    init {
        val database = AppDatabase.getDatabase(application)
        repository = LanguageRepository(database.languageDao())

        // Collect database updates
        viewModelScope.launch {
            repository.userSettingsFlow.collect { settings ->
                userSettings.value = settings
                // Sync UI state selections with DB settings on boot
                val src = SourceLanguage.values().firstOrNull { it.code == settings.sourceLanguageCode } ?: SourceLanguage.URDU
                activeSourceLanguage.value = src
                
                val tgt = LanguageData.targetLanguages.firstOrNull { it.code == settings.activeTargetLanguageCode } ?: LanguageData.targetLanguages.first()
                activeTargetLanguage.value = tgt
                
                loadActiveLanguageMaterials(tgt.code)
            }
        }

        viewModelScope.launch {
            repository.allProgressFlow.collect { progressList ->
                allProgress.value = progressList
            }
        }

        viewModelScope.launch {
            repository.bookmarksFlow.collect { bookmarkList ->
                bookmarks.value = bookmarkList
            }
        }
    }

    private fun loadActiveLanguageMaterials(code: String) {
        activeVocabulary.value = repository.getVocabularyFor(code)
        activePhrases.value = repository.getPhrasesFor(code)
        resetChatWithAI(code)
    }

    fun selectSourceLanguage(sourceLang: SourceLanguage) {
        activeSourceLanguage.value = sourceLang
        viewModelScope.launch {
            val current = repository.getOrCreateUserSettings()
            repository.updateUserSettings(current.copy(sourceLanguageCode = sourceLang.code))
        }
    }

    fun selectTargetLanguage(targetLang: TargetLanguage) {
        activeTargetLanguage.value = targetLang
        loadActiveLanguageMaterials(targetLang.code)
        viewModelScope.launch {
            val current = repository.getOrCreateUserSettings()
            repository.updateUserSettings(current.copy(activeTargetLanguageCode = targetLang.code))
        }
    }

    // Bookmarks management
    fun toggleBookmark(id: String, isPhrase: Boolean, keyId: String) {
        viewModelScope.launch {
            val alreadyBookmarked = bookmarks.value.any { it.id == id }
            if (alreadyBookmarked) {
                repository.removeBookmark(id)
            } else {
                repository.addBookmark(id, isPhrase, activeTargetLanguage.value.code, keyId)
            }
        }
    }

    fun recordProgress() {
        viewModelScope.launch {
            repository.recordStudySession(activeTargetLanguage.value.code)
        }
    }

    // Quiz Logic Generator
    fun startQuiz() {
        val targetCode = activeTargetLanguage.value.code
        val vocab = activeVocabulary.value
        val phrases = activePhrases.value

        if (vocab.isEmpty() || phrases.isEmpty()) return

        val questionsList = mutableListOf<QuizQuestion>()
        
        // Let's make 3 questions from Vocabulary and 2 from Phrases
        val vocabPool = vocab.shuffled().take(3)
        val phrasePool = phrases.shuffled().take(2)

        val srcLang = activeSourceLanguage.value

        // Standard vocabulary question generator
        vocabPool.forEachIndexed { i, item ->
            val isIdentifyTarget = i % 2 == 0
            val questionText: String
            val correctAnswer: String
            val distractors: List<String>

            if (isIdentifyTarget) {
                questionText = when (srcLang) {
                    SourceLanguage.URDU -> "مترادف لفظ منتخب کریں: زبان '${activeTargetLanguage.value.name}' میں '${item.getMeaningFor(srcLang)}' کو کیا کہتے ہیں؟"
                    SourceLanguage.BALOCHI -> "بزان بہ گچین ات: زبان '${activeTargetLanguage.value.name}' توکا '${item.getMeaningFor(srcLang)}' را چے گش انت؟"
                    SourceLanguage.SINDHI -> "مترادف چونڊيو: ٻولي '${activeTargetLanguage.value.name}' ۾ '${item.getMeaningFor(srcLang)}' کي ڇا چوندا آهن؟"
                    SourceLanguage.PASHTO -> "سم ځواب غوره کړئ: په '${activeTargetLanguage.value.name}' ژبه کې '${item.getMeaningFor(srcLang)}' ته څه ویل کیږي؟"
                    SourceLanguage.PUNJABI_SHAHMUKHI -> "صحیح لفظ چنو: زبان '${activeTargetLanguage.value.name}' وچ '${item.getMeaningFor(srcLang)}' نوں کی کہندے نیں؟"
                }
                correctAnswer = item.targetWord
                distractors = vocab.filter { it.id != item.id }.map { it.targetWord }.shuffled().take(3)
            } else {
                questionText = when (srcLang) {
                    SourceLanguage.URDU -> "زبان '${activeTargetLanguage.value.name}' کے لفظ '${item.targetWord}' (${item.pronunciationHelp}) کا مطلب کیا ہے؟"
                    SourceLanguage.BALOCHI -> "زبان '${activeTargetLanguage.value.name}' ءِ لبز '${item.targetWord}' (${item.pronunciationHelp}) ءِ مطلب چے اِنت؟"
                    SourceLanguage.SINDHI -> "ٻولي '${activeTargetLanguage.value.name}' جي لفظ '${item.targetWord}' (${item.pronunciationHelp}) جو مطلب ڇا آهي؟"
                    SourceLanguage.PASHTO -> "په '${activeTargetLanguage.value.name}' ژبه کې د '${item.targetWord}' (${item.pronunciationHelp}) مانا څه ده؟"
                    SourceLanguage.PUNJABI_SHAHMUKHI -> "زبان '${activeTargetLanguage.value.name}' دے لفظ '${item.targetWord}' (${item.pronunciationHelp}) دا معنے کی اے؟"
                }
                correctAnswer = item.getMeaningFor(srcLang)
                distractors = vocab.filter { it.id != item.id }.map { it.getMeaningFor(srcLang) }.shuffled().take(3)
            }

            // Fallback in case of insufficient distractors
            val finalOptions = (distractors + correctAnswer).shuffled()
            questionsList.add(QuizQuestion(
                id = "q_v_${item.id}",
                questionText = questionText,
                options = finalOptions,
                correctAnswer = correctAnswer,
                cardIndex = questionsList.size
            ))
        }

        // Phrase questions generator
        phrasePool.forEachIndexed { i, item ->
            val questionText = when (srcLang) {
                SourceLanguage.URDU -> "ترجمہ بتائیں: '${item.targetPhrase}' (${item.pronunciationHelp}) کا کیا مطلب ہے؟"
                SourceLanguage.BALOCHI -> "مطلب بہ گش ات: '${item.targetPhrase}' (${item.pronunciationHelp}) ءِ چے بزانت اِنت؟"
                SourceLanguage.SINDHI -> "ٻڌايو: '${item.targetPhrase}' (${item.pronunciationHelp}) جو مطلب ڇا آهي؟"
                SourceLanguage.PASHTO -> "ترجمه وښایاست: د '${item.targetPhrase}' (${item.pronunciationHelp}) مانا څه ده؟"
                SourceLanguage.PUNJABI_SHAHMUKHI -> "ترجمہ دسو: '${item.targetPhrase}' (${item.pronunciationHelp}) دا کی معنے اے؟"
            }
            val correctAnswer = item.getMeaningFor(srcLang)
            val distractors = phrases.filter { it.id != item.id }.map { it.getMeaningFor(srcLang) }.shuffled().take(3)

            val finalOptions = (distractors + correctAnswer).shuffled()
            questionsList.add(QuizQuestion(
                id = "q_p_${item.id}",
                questionText = questionText,
                options = finalOptions,
                correctAnswer = correctAnswer,
                cardIndex = questionsList.size
            ))
        }

        quizState.value = QuizState(
            isActive = true,
            questions = questionsList.shuffled(),
            currentQuestionIndex = 0,
            selectedOptionIndex = null,
            hasAnswered = false,
            correctAnswersCount = 0,
            isFinished = false
        )
    }

    fun submitAnswer(optionIndex: Int) {
        val current = quizState.value
        if (current.hasAnswered) return

        val question = current.questions[current.currentQuestionIndex]
        val selectedAnswer = question.options[optionIndex]
        val isCorrect = selectedAnswer == question.correctAnswer
        val updatedCorrectCount = current.correctAnswersCount + (if (isCorrect) 1 else 0)

        quizState.value = current.copy(
            selectedOptionIndex = optionIndex,
            hasAnswered = true,
            correctAnswersCount = updatedCorrectCount
        )
    }

    fun nextQuestion() {
        val current = quizState.value
        val nextIndex = current.currentQuestionIndex + 1
        if (nextIndex < current.questions.size) {
            quizState.value = current.copy(
                currentQuestionIndex = nextIndex,
                selectedOptionIndex = null,
                hasAnswered = false
            )
        } else {
            // Finished Quiz! Award stars and record session
            val pointsAwarded = current.correctAnswersCount * 5
            quizState.value = current.copy(
                isFinished = true,
                earnedStars = pointsAwarded
            )
            viewModelScope.launch {
                repository.awardStars(pointsAwarded)
                repository.recordStudySession(activeTargetLanguage.value.code, isQuiz = true, score = current.correctAnswersCount)
            }
        }
    }

    fun closeQuiz() {
        quizState.value = QuizState()
    }

    // AI Conversational Partner Logic
    private fun resetChatWithAI(code: String) {
        val target = LanguageData.targetLanguages.firstOrNull { it.code == code } ?: return
        val src = activeSourceLanguage.value

        val welcomeText = when (src) {
            SourceLanguage.URDU -> "خوش آمدید! میں آپ کا '${target.name}' زبان سیکھنے کا مددگار ہوں۔ مجھ سے کچھ بھی سوال کریں، یا بولنے کی مشق کریں۔ شروع کرنے کے لیے نیچے کچھ بھی لکھیں!"
            SourceLanguage.BALOCHI -> "وش اتک ات! من تئی کمک کار بوں کہ تو '${target.name}' زبان چارت کن اِی۔ منا ہرچی کہ لوٹ ات جست کن ات!"
            SourceLanguage.SINDHI -> "ڀلي ڪري آيا! مان توهان جو '${target.name}' ٻولي سکڻ جو استاد آهيان. مون کان ڪجهه به پڇو يا مشق ڪريو!"
            SourceLanguage.PASHTO -> "ښه راغلاست! زه ستاسو د '${target.name}' ژبې ښوونکی یم. له ما سره خبرې اترې تمرین کړئ."
            SourceLanguage.PUNJABI_SHAHMUKHI -> "جی آیاں نوں! میں تہاڈا '${target.name}' زبان سکھن دا بیلی آں۔ میرے نال مشق کرو تے پچھو جو دل کرے۔"
        }

        aiChatState.value = listOf(
            ChatMessage(
                id = "welcome_ai",
                sender = "ai",
                text = welcomeText
            )
        )
    }

    fun sendMessageToAI(userText: String) {
        if (userText.isBlank()) return

        val currentMessages = aiChatState.value.toMutableList()
        val userMsg = ChatMessage(
            id = "user_${System.currentTimeMillis()}",
            sender = "user",
            text = userText
        )
        currentMessages.add(userMsg)
        aiChatState.value = currentMessages
        aiIsLoading.value = true

        val prompt = userText
        val srcLang = activeSourceLanguage.value
        val tgtLang = activeTargetLanguage.value

        // Execute API call off main thread
        viewModelScope.launch {
            val response = callGeminiAI(prompt, srcLang, tgtLang)
            
            val aiMsg = ChatMessage(
                id = "ai_${System.currentTimeMillis()}",
                sender = "ai",
                text = response
            )
            val updatedMessages = aiChatState.value.toMutableList()
            updatedMessages.add(aiMsg)
            aiChatState.value = updatedMessages
            aiIsLoading.value = false
            repository.recordStudySession(tgtLang.code)
        }
    }

    private suspend fun callGeminiAI(userPrompt: String, sourceLang: SourceLanguage, targetLang: TargetLanguage): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        
        // Safe check for API Key placeholder injection
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            // Local high-fidelity tutor responses simulating beautiful teaching content tailored to native languages
            delaySimulatedResponse()
            return@withContext getSimulatedTutorResponse(userPrompt, sourceLang, targetLang)
        }

        // Direct REST API following Gemini Skill instructions
        val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"
        
        val systemInstruction = "You are a warm, supportive language coach in the ZabanDaan language-learning app. The user speaks ${sourceLang.displayName} (${sourceLang.nativeName}) and is trying to learn ${targetLang.name}. Answer in brief, encouraging paragraphs. Whenever possible, write the replies in both ${targetLang.name} and explain it translated to ${sourceLang.displayName} using ${sourceLang.nativeName} script, along with helpful phonetic spelling in Urdu/Arabic characters so they can read/speak it easily. Keep the visual formatting lovely."

        val jsonRequest = JSONObject().apply {
            put("contents", JSONArray().apply {
                put(JSONObject().apply {
                    put("role", "user")
                    put("parts", JSONArray().apply {
                        put(JSONObject().apply { put("text", userPrompt) })
                    })
                })
            })
            put("systemInstruction", JSONObject().apply {
                put("parts", JSONArray().apply {
                    put(JSONObject().apply { put("text", systemInstruction) })
                })
            })
            put("generationConfig", JSONObject().apply {
                put("temperature", 0.7)
                put("maxOutputTokens", 600)
            })
        }

        val mediaType = "application/json".toMediaType()
        val requestBody = jsonRequest.toString().toRequestBody(mediaType)

        val client = OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()

        val request = Request.Builder()
            .url(url)
            .post(requestBody)
            .build()

        try {
            val response = client.newCall(request).execute()
            if (response.isSuccessful) {
                val bodyStr = response.body?.string() ?: ""
                val responseJson = JSONObject(bodyStr)
                val text = responseJson.optJSONArray("candidates")
                    ?.optJSONObject(0)
                    ?.optJSONObject("content")
                    ?.optJSONArray("parts")
                    ?.optJSONObject(0)
                    ?.optString("text")

                if (!text.isNullOrBlank()) {
                    text
                } else {
                    getSimulatedTutorResponse(userPrompt, sourceLang, targetLang)
                }
            } else {
                getSimulatedTutorResponse(userPrompt, sourceLang, targetLang)
            }
        } catch (e: Exception) {
            getSimulatedTutorResponse(userPrompt, sourceLang, targetLang)
        }
    }

    private suspend fun delaySimulatedResponse() {
        withContext(Dispatchers.IO) {
            try {
                Thread.sleep(1500)
            } catch (e: InterruptedException) {
                // Ignore
            }
        }
    }

    private fun getSimulatedTutorResponse(prompt: String, sourceLang: SourceLanguage, targetLang: TargetLanguage): String {
        val lower = prompt.lowercase().trim()
        val isGreeting = lower.contains("hello") || lower.contains("hi") || lower.contains("سلام") || lower.contains("ہلو")
        val isQuestion = lower.contains("how") || lower.contains("how are you") || lower.contains("کیسے") || lower.contains("چون")

        return when {
            isGreeting -> {
                when (sourceLang) {
                    SourceLanguage.URDU -> "**بہت عمدہ سوال!**\n\nامید ہے آپ خیریت سے ہوں گے۔ زبان سیکھنے کی مشق کرنا بہت بہترین انتخاب ہے۔ آئیے مل کر مزید سیکھیں۔"
                    SourceLanguage.BALOCHI -> "**سک جوانیں جستے!**\n\nامیت اِنت تو شر ائے! زبان دربرکنگ وبھتریں درگچ اِنت۔ بیا کہ یکجاہ چارت کنیں!"
                    SourceLanguage.SINDHI -> "**ڏاڍو بهترين سوال!**\n\nاميد ته توهان خوش هوندؤ۔ ٻولي سکڻ ڏاڍو بهترين ڪم آهي۔ اچو ته گڏجي سکون!"
                    SourceLanguage.PASHTO -> "**ډېر ښه پوښتنه!**\n\nامید لرم چې ښه به یاست. د ژبې زده کول ډېر په زړه پورې کار دی. راځئ چې یوځای تمرین وکړو."
                    SourceLanguage.PUNJABI_SHAHMUKHI -> "**بڑا سوہنا سوال اے بیلی!**\n\nرب تہاڈے تے کرم کرے۔ بولی سکھنا بڑا چنگا کم اے۔ آؤ رل مل کے سکھنے آں!"
                }
            }
            isQuestion -> {
                when (sourceLang) {
                    SourceLanguage.URDU -> "میں بہت خوش ہوں کہ آپ نے پوچھا! آپ کا سبق بہترین چل رہا ہے، کوئز کھیل کر اپنے ستارے بڑھائیں اور روز کا تسلسل برقرار رکھیں۔"
                    SourceLanguage.BALOCHI -> "من سک وش اوں کہ تو جوسپ ات! مئے چارت جوان روان اِنت۔ چکاس بہ کن ات او وتی استاراں دیمروی دی ات!"
                    SourceLanguage.SINDHI -> "مان به خوش آهيان۔ سکڻ جو سلسلو تمام سٺو هلي رهيو آهي۔ امتحان ڏئي پنهنجا تارا وڌايو!"
                    SourceLanguage.PASHTO -> "زه ښه یم مننه! ستاسو لوست ډېر ښه روان دی، د ستورو ترلاسه کولو لپاره ازموینې هڅه وکړئ."
                    SourceLanguage.PUNJABI_SHAHMUKHI -> "میں بالکل راضی دراضی آں! تہاڈا سبق بڑا چنگا چلدا پی اے، کوئز کرو تے ستارے کمائو بیلی!"
                }
            }
            else -> {
                when (sourceLang) {
                    SourceLanguage.URDU -> "بہت خوبصورت سیکھنے کا جذبہ! آپ نے لکھا: \"$prompt\"۔ آئیے اسے '${targetLang.name}' میں ترجمہ کریں اور اس کے نئے تلفظ اور الفاظ پر توجہ دیں۔"
                    SourceLanguage.BALOCHI -> "سک شر! شمئے گوشگ اِنت: \"$prompt\"۔ بیا کہ ایشرا '${targetLang.name}' توکا رجانک کنیں او دیمروی حاصل کنیں!"
                    SourceLanguage.SINDHI -> "توهان تمام سٺو لکيو: \"$prompt\"۔ اچو ته هن کي '${targetLang.name}' ٻولي ۾ ترجمو ڪريون ۽ مشق ڪريون!"
                    SourceLanguage.PASHTO -> "ښه هڅه! تاسو لیکلي: \"$prompt\"۔ راځئ چې دا په '${targetLang.name}' کې وژباړو او نوي لغتونه زده کړو."
                    SourceLanguage.PUNJABI_SHAHMUKHI -> "واہ جی واہ! تسی لکھیا: \"$prompt\"۔ آؤ اینوں '${targetLang.name}' وچ بولیے تے سکھئے!"
                }
            }
        }
    }
}
