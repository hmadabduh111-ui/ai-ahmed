package com.electromind.ai.ui

import android.app.Application
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.electromind.ai.ElectroMindApp
import com.electromind.ai.data.AppSettings
import com.electromind.ai.data.ChatMessage
import com.electromind.ai.data.ChatSession
import com.electromind.ai.data.KbCategory
import com.electromind.ai.data.KbSection
import com.electromind.ai.data.KnowledgeArticle
import com.electromind.ai.data.LibraryFilterMode
import com.electromind.ai.domain.RagEngine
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

data class PackImportBanner(
    val isSuccess: Boolean,
    val messageEn: String,
    val messageAr: String
)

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

    private val _kbSection = MutableStateFlow<KbSection?>(null)
    val kbSection: StateFlow<KbSection?> = _kbSection.asStateFlow()

    private val _kbCategory = MutableStateFlow<KbCategory?>(null)
    val kbCategory: StateFlow<KbCategory?> = _kbCategory.asStateFlow()

    private val _kbFilterMode = MutableStateFlow(LibraryFilterMode.ALL)
    val kbFilterMode: StateFlow<LibraryFilterMode> = _kbFilterMode.asStateFlow()

    private val _kbArticles = MutableStateFlow<List<KnowledgeArticle>>(emptyList())
    val kbArticles: StateFlow<List<KnowledgeArticle>> = _kbArticles.asStateFlow()

    private val _kbFavoriteSlugs = MutableStateFlow<Set<String>>(emptySet())
    val kbFavoriteSlugs: StateFlow<Set<String>> = _kbFavoriteSlugs.asStateFlow()

    private val _kbTotalCount = MutableStateFlow(0)
    val kbTotalCount: StateFlow<Int> = _kbTotalCount.asStateFlow()

    private val _ftsMode = MutableStateFlow("fts5")
    val ftsMode: StateFlow<String> = _ftsMode.asStateFlow()

    private val _packImportBanner = MutableStateFlow<PackImportBanner?>(null)
    val packImportBanner: StateFlow<PackImportBanner?> = _packImportBanner.asStateFlow()

    private val _deviceSnapshot = MutableStateFlow(
        GgufValidator.inspectDeviceMemoryAndThermal(application)
    )
    val deviceSnapshot: StateFlow<DeviceMemorySnapshot> = _deviceSnapshot.asStateFlow()

    private var generationJob: Job? = null

    init {
        viewModelScope.launch(Dispatchers.IO) {
            db.ensurePackSeeded()
            _ftsMode.value = db.ftsMode
            _kbTotalCount.value = db.getArticleCount()
            _kbFavoriteSlugs.value = db.getFavoriteSlugs()
        }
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

    fun importKnowledgePackFromUri(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val fileName = resolveFileName(uri) ?: "knowledge_pack.json"
                if (!fileName.endsWith(".json", ignoreCase = true)) {
                    _packImportBanner.value = PackImportBanner(
                        isSuccess = false,
                        messageEn = "Please select a valid .json knowledge pack file.",
                        messageAr = "يرجى اختيار ملف حزمة معرفة بصيغة .json صالحة."
                    )
                    return@launch
                }

                val rawJson = app.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                    it.readText()
                } ?: throw IllegalStateException("Cannot read selected JSON file.")

                val res = db.importKnowledgePackFromJson(rawJson, fileName)
                res.onSuccess { count ->
                    _kbTotalCount.value = db.getArticleCount()
                    refreshKnowledgeBase()
                    _packImportBanner.value = PackImportBanner(
                        isSuccess = true,
                        messageEn = "Imported $count topics from $fileName successfully.",
                        messageAr = "تم استيراد $count موضوع من الملف $fileName بنجاح."
                    )
                }.onFailure { err ->
                    _packImportBanner.value = PackImportBanner(
                        isSuccess = false,
                        messageEn = "Pack import failed: ${err.message ?: "Invalid schema"}",
                        messageAr = "فشل استيراد الحزمة: ${err.message ?: "تنسيق غير صالح"}"
                    )
                }
            } catch (t: Throwable) {
                _packImportBanner.value = PackImportBanner(
                    isSuccess = false,
                    messageEn = "Error reading JSON file: ${t.message ?: "Unknown"}",
                    messageAr = "خطأ أثناء قراءة الملف: ${t.message ?: "غير معروف"}"
                )
            }
        }
    }

    fun clearPackImportBanner() {
        _packImportBanner.value = null
    }

    private fun resolveFileName(uri: Uri): String? {
        app.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst()) return c.getString(0)
        }
        return uri.lastPathSegment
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

    fun selectKbSection(section: KbSection?) {
        _kbSection.value = section
        val currentCat = _kbCategory.value
        if (section != null && currentCat != null && currentCat.section != section) {
            _kbCategory.value = null
        }
        refreshKnowledgeBase()
    }

    fun selectKbCategory(category: KbCategory?) {
        _kbCategory.value = category
        refreshKnowledgeBase()
    }

    fun selectKbFilterMode(mode: LibraryFilterMode) {
        _kbFilterMode.value = mode
        refreshKnowledgeBase()
    }

    fun toggleFavorite(slug: String) {
        viewModelScope.launch(Dispatchers.IO) {
            db.toggleFavorite(slug)
            _kbFavoriteSlugs.value = db.getFavoriteSlugs()
            if (_kbFilterMode.value == LibraryFilterMode.FAVORITES) {
                refreshKnowledgeBase()
            }
        }
    }

    fun recordArticleView(slug: String) {
        viewModelScope.launch(Dispatchers.IO) {
            db.recordRecentView(slug)
            if (_kbFilterMode.value == LibraryFilterMode.RECENT) {
                refreshKnowledgeBase()
            }
        }
    }

    private fun refreshKnowledgeBase() {
        viewModelScope.launch(Dispatchers.IO) {
            val query = _kbQuery.value
            val section = _kbSection.value
            val category = _kbCategory.value
            val mode = _kbFilterMode.value

            val results = db.searchKnowledgeBase(
                query = query,
                section = section,
                category = category,
                filterMode = mode,
                limit = 100
            )

            // If user typed an Arabic/abbreviation query and SQL FTS/LIKE missed normalized variants,
            // fall back to RagEngine semantic ranking within the active filters
            val finalResults = if (query.isNotBlank() && results.isEmpty()) {
                val pool = db.searchKnowledgeBase(
                    query = "",
                    section = section,
                    category = category,
                    filterMode = mode,
                    limit = 350
                )
                RagEngine.retrieveRelevantArticles(
                    query = query,
                    candidates = pool,
                    maxResults = 30,
                    minScoreThreshold = 3.5
                ).map { it.article }
            } else {
                results
            }

            _kbArticles.value = finalResults
            _kbTotalCount.value = db.getArticleCount()
            _ftsMode.value = db.ftsMode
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
                    val candidates = db.getAllArticlesForRag(limit = 350)
                    RagEngine.retrieveRelevantArticles(
                        query = text,
                        candidates = candidates,
                        maxResults = 3,
                        minScoreThreshold = 6.0
                    ).map { it.article }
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
