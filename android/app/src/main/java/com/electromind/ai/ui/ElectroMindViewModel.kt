package com.electromind.ai.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.electromind.ai.ElectroMindApp
import com.electromind.ai.data.AppSettings
import com.electromind.ai.data.ChatMessage
import com.electromind.ai.data.ChatSession
import com.electromind.ai.data.KbCategory
import com.electromind.ai.data.KnowledgeArticle
import com.electromind.ai.domain.SafetyGuard
import com.electromind.ai.llm.DeviceMemorySnapshot
import com.electromind.ai.llm.GgufValidator
import com.electromind.ai.llm.ModelState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ElectroMindViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as ElectroMindApp
    private val db = app.database
    private val settingsRepo = app.settingsRepository
    private val llmManager = app.llmManager

    val settings: StateFlow<AppSettings> = settingsRepo.settings
    val modelState: StateFlow<ModelState> = llmManager.modelState

    private val _currentSessionId = MutableStateFlow<Long?>(null)
    val currentSessionId: StateFlow<Long?> = _currentSessionId.asStateFlow()

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _streamingText = MutableStateFlow("")
    val streamingText: StateFlow<String> = _streamingText.asStateFlow()

    private val _isGenerating = MutableStateFlow(false)
    val isGenerating: StateFlow<Boolean> = _isGenerating.asStateFlow()

    private val _sessions = MutableStateFlow<List<ChatSession>>(emptyList())
    val sessions: StateFlow<List<ChatSession>> = _sessions.asStateFlow()

    private val _historyQuery = MutableStateFlow("")
    val historyQuery: StateFlow<String> = _historyQuery.asStateFlow()

    private val _kbQuery = MutableStateFlow("")
    val kbQuery: StateFlow<String> = _kbQuery.asStateFlow()

    private val _kbCategory = MutableStateFlow<KbCategory?>(null)
    val kbCategory: StateFlow<KbCategory?> = _kbCategory.asStateFlow()

    private val _kbArticles = MutableStateFlow<List<KnowledgeArticle>>(emptyList())
    val kbArticles: StateFlow<List<KnowledgeArticle>> = _kbArticles.asStateFlow()

    private val _deviceSnapshot = MutableStateFlow(
        GgufValidator.inspectDeviceMemoryAndThermal(application)
    )
    val deviceSnapshot: StateFlow<DeviceMemorySnapshot> = _deviceSnapshot.asStateFlow()

    private var generationJob: Job? = null

    init {
        refreshSessions()
        refreshKnowledgeBase()
        tryAutoLoadStoredModel()
    }

    fun refreshDeviceSnapshot() {
        _deviceSnapshot.value = GgufValidator.inspectDeviceMemoryAndThermal(app)
    }

    private fun tryAutoLoadStoredModel() {
        viewModelScope.launch(Dispatchers.IO) {
            val stored = llmManager.getStoredModelFile() ?: return@launch
            val snap = GgufValidator.inspectDeviceMemoryAndThermal(app)
            _deviceSnapshot.value = snap
            if (!snap.isLowMemory) {
                val cfg = settings.value
                llmManager.loadModelFile(stored, cfg.contextTokens, cfg.cpuThreads)
            }
        }
    }

    fun importModelFromUri(uri: Uri) {
        viewModelScope.launch {
            val cfg = settings.value
            llmManager.importAndLoadFromUri(uri, cfg.contextTokens, cfg.cpuThreads)
            refreshDeviceSnapshot()
        }
    }

    fun unloadModel() {
        viewModelScope.launch {
            llmManager.unloadModel()
            refreshDeviceSnapshot()
        }
    }

    fun deleteStoredModel() {
        viewModelScope.launch {
            llmManager.deleteStoredModel()
            refreshDeviceSnapshot()
        }
    }

    fun startNewChat() {
        stopGeneration()
        _currentSessionId.value = null
        _messages.value = emptyList()
        _streamingText.value = ""
    }

    fun openSession(sessionId: Long) {
        stopGeneration()
        viewModelScope.launch(Dispatchers.IO) {
            val loaded = db.getMessagesForSession(sessionId)
            _currentSessionId.value = sessionId
            _messages.value = loaded
        }
    }

    fun deleteSession(sessionId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            db.deleteSession(sessionId)
            if (_currentSessionId.value == sessionId) {
                _currentSessionId.value = null
                _messages.value = emptyList()
            }
            refreshSessions()
        }
    }

    fun updateHistoryQuery(query: String) {
        _historyQuery.value = query
        refreshSessions()
    }

    fun refreshSessions() {
        viewModelScope.launch(Dispatchers.IO) {
            _sessions.value = db.listSessions(_historyQuery.value)
        }
    }

    fun updateKbQuery(query: String) {
        _kbQuery.value = query
        refreshKnowledgeBase()
    }

    fun selectKbCategory(category: KbCategory?) {
        _kbCategory.value = category
        refreshKnowledgeBase()
    }

    private fun refreshKnowledgeBase() {
        viewModelScope.launch(Dispatchers.IO) {
            _kbArticles.value = db.searchKnowledgeBase(_kbQuery.value, _kbCategory.value, limit = 50)
        }
    }

    fun sendChatMessage(rawText: String) {
        val text = rawText.trim()
        if (text.isEmpty() || _isGenerating.value) return

        generationJob = viewModelScope.launch {
            val isArabic = settings.value.languageCode == "ar"
            val cfg = settings.value

            val sessionId = withContext(Dispatchers.IO) {
                val existing = _currentSessionId.value
                if (existing != null) {
                    existing
                } else {
                    val created = db.createSession(text.take(48))
                    _currentSessionId.value = created
                    created
                }
            }

            val userMessage = ChatMessage(
                sessionId = sessionId,
                role = "user",
                content = text
            )
            withContext(Dispatchers.IO) {
                db.insertMessage(userMessage)
                _messages.value = db.getMessagesForSession(sessionId)
                refreshSessions()
            }

            val assessment = SafetyGuard.assess(text)
            val kbMatches = withContext(Dispatchers.IO) {
                if (cfg.useKnowledgeBaseGrounding) {
                    db.searchKnowledgeBase(text, null, limit = 3)
                } else emptyList()
            }
            val refTitles = kbMatches.map { if (isArabic) it.titleAr else it.titleEn }

            _isGenerating.value = true
            _streamingText.value = ""

            try {
                val snap = withContext(Dispatchers.IO) {
                    GgufValidator.inspectDeviceMemoryAndThermal(app)
                }
                _deviceSnapshot.value = snap

                val replyBuilder = StringBuilder()

                if (assessment.isHighVoltageHazard) {
                    val warning = if (isArabic) assessment.hazardWarningAr else assessment.hazardWarningEn
                    if (!warning.isNullOrBlank()) {
                        replyBuilder.append("⚠️ ").append(warning).append("\n\n")
                    }
                }

                if (modelState.value is ModelState.Ready) {
                    val historyPairs = _messages.value
                        .dropLast(1)
                        .chunked(2)
                        .mapNotNull { pair ->
                            val u = pair.getOrNull(0)?.content
                            val a = pair.getOrNull(1)?.content ?: ""
                            if (u != null) u to a else null
                        }

                    val prompt = SafetyGuard.buildQwenChatMlPrompt(
                        userQuery = text,
                        historyPairs = historyPairs,
                        kbArticles = kbMatches,
                        assessment = assessment,
                        isArabicUi = isArabic
                    )

                    if (replyBuilder.isNotEmpty()) {
                        _streamingText.value = replyBuilder.toString()
                    }

                    val maxTokens = if (cfg.batteryThermalGuard && snap.shouldThrottleThreads) 280 else 480
                    llmManager.generateStream(
                        prompt = prompt,
                        maxTokens = maxTokens,
                        temperature = cfg.temperature
                    ).collect { chunk ->
                        replyBuilder.append(chunk)
                        _streamingText.value = replyBuilder.toString()
                    }
                } else {
                    val fallback = llmManager.buildOfflineKnowledgeFallback(
                        query = text,
                        kbArticles = kbMatches,
                        assessment = assessment,
                        isArabicUi = isArabic
                    )
                    replyBuilder.clear()
                    replyBuilder.append(fallback)
                }

                val finalContent = replyBuilder.toString().trim().ifEmpty {
                    if (isArabic) "تم إيقاف التوليد." else "Generation stopped."
                }

                val assistantMsg = ChatMessage(
                    sessionId = sessionId,
                    role = "assistant",
                    content = finalContent,
                    references = refTitles,
                    isSafetyWarning = assessment.isHighVoltageHazard
                )
                withContext(Dispatchers.IO) {
                    db.insertMessage(assistantMsg)
                    _messages.value = db.getMessagesForSession(sessionId)
                    refreshSessions()
                }
            } finally {
                _streamingText.value = ""
                _isGenerating.value = false
            }
        }
    }

    fun stopGeneration() {
        llmManager.stopGeneration()
    }

    fun setLanguage(langCode: String) = settingsRepo.setLanguage(langCode)
    fun setContextTokens(tokens: Int) = settingsRepo.setContextTokens(tokens)
    fun setCpuThreads(threads: Int) = settingsRepo.setCpuThreads(threads)
    fun setTemperature(temp: Float) = settingsRepo.setTemperature(temp)
    fun setKnowledgeBaseGrounding(enabled: Boolean) = settingsRepo.setKnowledgeBaseGrounding(enabled)
    fun setBatteryThermalGuard(enabled: Boolean) = settingsRepo.setBatteryThermalGuard(enabled)
}
