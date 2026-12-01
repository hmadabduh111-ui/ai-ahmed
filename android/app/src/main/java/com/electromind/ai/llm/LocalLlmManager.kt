package com.electromind.ai.llm

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.electromind.ai.data.KnowledgeArticle
import com.electromind.ai.domain.SafetyAssessment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

sealed interface ModelState {
    data object Unloaded : ModelState
    data class Importing(val progressPercent: Int) : ModelState
    data class Loading(val fileName: String) : ModelState
    data class Ready(val fileName: String, val filePath: String, val sizeMb: Long) : ModelState
    data class Error(val messageEn: String, val messageAr: String) : ModelState
}

class LocalLlmManager(private val context: Context) {

    private val _modelState = MutableStateFlow<ModelState>(ModelState.Unloaded)
    val modelState: StateFlow<ModelState> = _modelState.asStateFlow()

    private val modelsDir: File
        get() = File(context.filesDir, "models").apply { if (!exists()) mkdirs() }

    suspend fun importAndLoadFromUri(
        uri: Uri,
        nCtx: Int,
        nThreads: Int
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val fileName = resolveDisplayName(uri) ?: "model.gguf"
            if (!fileName.endsWith(".gguf", ignoreCase = true)) {
                val err = ModelState.Error(
                    "Selected file must have a .gguf extension.",
                    "يجب أن يكون الملف المختار بامتداد .gguf."
                )
                _modelState.value = err
                return@withContext Result.failure(IllegalArgumentException(err.messageEn))
            }

            // Validate header directly from URI before copying hundreds of MB
            val fileSize = resolveFileSize(uri)
            val headerCheck = context.contentResolver.openInputStream(uri)?.use { stream ->
                GgufValidator.validateStreamHeader(stream, fileSize)
            } ?: return@withContext Result.failure(IllegalStateException("Cannot open file stream"))

            if (!headerCheck.isValid) {
                val err = ModelState.Error(
                    headerCheck.errorEn ?: "Invalid GGUF file.",
                    headerCheck.errorAr ?: "ملف GGUF غير صالح."
                )
                _modelState.value = err
                return@withContext Result.failure(IllegalArgumentException(err.messageEn))
            }

            // Check storage space before copying
            val usableBytes = modelsDir.usableSpace
            if (fileSize > 0 && usableBytes < fileSize + 64L * 1024L * 1024L) {
                val err = ModelState.Error(
                    "Insufficient internal storage to import model.",
                    "لا توجد مساحة تخزين داخلية كافية لاستيراد النموذج."
                )
                _modelState.value = err
                return@withContext Result.failure(IllegalStateException(err.messageEn))
            }

            // Replace older imported models to keep storage lean on mobile devices
            modelsDir.listFiles()?.forEach { old -> old.delete() }
            val destFile = File(modelsDir, fileName)

            _modelState.value = ModelState.Importing(0)
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    val buffer = ByteArray(64 * 1024)
                    var copied = 0L
                    var lastPercent = -1
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        output.write(buffer, 0, read)
                        copied += read
                        if (fileSize > 0) {
                            val pct = ((copied * 100) / fileSize).toInt().coerceIn(0, 100)
                            if (pct != lastPercent) {
                                lastPercent = pct
                                _modelState.value = ModelState.Importing(pct)
                            }
                        }
                    }
                    output.flush()
                }
            } ?: throw IllegalStateException("Cannot read selected file")

            loadModelFile(destFile, nCtx, nThreads)
        } catch (t: Throwable) {
            val msg = t.message ?: "Unknown import error"
            _modelState.value = ModelState.Error(msg, "تعذر استيراد النموذج: $msg")
            Result.failure(t)
        }
    }

    suspend fun loadModelFile(
        file: File,
        nCtx: Int,
        nThreads: Int
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val validation = GgufValidator.validateFile(file)
            if (!validation.isValid) {
                _modelState.value = ModelState.Error(
                    validation.errorEn ?: "Invalid GGUF file",
                    validation.errorAr ?: "ملف GGUF غير صالح"
                )
                return@withContext Result.failure(IllegalArgumentException(validation.errorEn))
            }

            val memSnapshot = GgufValidator.inspectDeviceMemoryAndThermal(context)
            if (memSnapshot.availableMb < 320L) {
                val err = ModelState.Error(
                    "Available RAM (${memSnapshot.availableMb} MB) is too low to load the model safely. Close background apps first.",
                    "الذاكرة المتاحة (${memSnapshot.availableMb} MB) منخفضة جداً لتحميل النموذج بأمان. أغلق التطبيقات بالخلفية أولاً."
                )
                _modelState.value = err
                return@withContext Result.failure(OutOfMemoryError(err.messageEn))
            }

            if (!LlamaBridge.isNativeReady()) {
                val err = ModelState.Error(
                    LlamaBridge.nativeLoadError ?: "Native inference engine not built.",
                    "محرك الاستدلال المحلي غير متاح في هذه النسخة."
                )
                _modelState.value = err
                return@withContext Result.failure(UnsatisfiedLinkError(err.messageEn))
            }

            _modelState.value = ModelState.Loading(file.name)
            val safeThreads = if (memSnapshot.shouldThrottleThreads) minOf(nThreads, 2) else nThreads
            val code = LlamaBridge.nativeLoadModel(file.absolutePath, nCtx, safeThreads)
            if (code != 0) {
                val err = ModelState.Error(
                    "llama.cpp failed to initialize model (code $code). Ensure it is Qwen2.5 GGUF Q4_0.",
                    "تعذر تهيئة النموذج (رمز $code). تأكد أنه بصيغة Qwen2.5 GGUF Q4_0."
                )
                _modelState.value = err
                return@withContext Result.failure(IllegalStateException(err.messageEn))
            }

            val sizeMb = file.length() / (1024L * 1024L)
            _modelState.value = ModelState.Ready(file.name, file.absolutePath, sizeMb)
            Result.success(file.absolutePath)
        } catch (oom: OutOfMemoryError) {
            LlamaBridge.nativeUnloadModel()
            _modelState.value = ModelState.Error(
                "Out of memory while loading model. Use a smaller Q4_0 model or lower context size.",
                "نفدت الذاكرة أثناء تحميل النموذج. استخدم نموذج Q4_0 أصغر أو قلّل حجم السياق."
            )
            Result.failure(oom)
        } catch (t: Throwable) {
            _modelState.value = ModelState.Error(
                t.message ?: "Failed to load model",
                "فشل تحميل النموذج: ${t.message ?: ""}"
            )
            Result.failure(t)
        }
    }

    fun getStoredModelFile(): File? {
        return modelsDir.listFiles()?.firstOrNull { it.isFile && it.name.endsWith(".gguf", true) }
    }

    suspend fun unloadModel() = withContext(Dispatchers.IO) {
        if (LlamaBridge.isNativeReady()) {
            LlamaBridge.nativeUnloadModel()
        }
        _modelState.value = ModelState.Unloaded
    }

    suspend fun deleteStoredModel() = withContext(Dispatchers.IO) {
        unloadModel()
        modelsDir.listFiles()?.forEach { it.delete() }
    }

    fun stopGeneration() {
        if (LlamaBridge.isNativeReady()) {
            LlamaBridge.nativeCancelGeneration()
        }
    }

    fun generateStream(
        prompt: String,
        maxTokens: Int = 512,
        temperature: Float = 0.35f
    ): Flow<String> = flow {
        if (!LlamaBridge.isNativeReady() || !LlamaBridge.nativeIsLoaded()) {
            return@flow
        }

        val channel = Channel<String>(Channel.UNLIMITED)

        val callback = object : LlamaStreamCallback {
            override fun onTokenBytes(bytes: ByteArray) {
                val text = String(bytes, Charsets.UTF_8)
                channel.trySend(text)
            }
        }

        var resultCode = 0
        val thread = Thread {
            resultCode = try {
                LlamaBridge.nativeGenerate(prompt, maxTokens, temperature, callback)
            } catch (_: Throwable) {
                -99
            } finally {
                channel.close()
            }
        }
        thread.start()

        for (chunk in channel) {
            emit(chunk)
        }
        thread.join()

        if (resultCode < 0) {
            emit("\n\n[Generation interrupted: error code $resultCode]")
        }
    }.flowOn(Dispatchers.IO)

    fun buildOfflineKnowledgeFallback(
        query: String,
        kbArticles: List<KnowledgeArticle>,
        assessment: SafetyAssessment,
        isArabicUi: Boolean
    ): String {
        val sb = StringBuilder()
        if (assessment.isHighVoltageHazard) {
            sb.append(if (isArabicUi) assessment.hazardWarningAr else assessment.hazardWarningEn)
            sb.append("\n\n")
        }

        if (kbArticles.isNotEmpty()) {
            sb.append(
                if (isArabicUi) {
                    "معلومات مؤكدة من موسوعة ElectroMind المحلية (بدون نموذج GGUF محمّل):\n\n"
                } else {
                    "Confirmed Reference from Local Encyclopedia (No GGUF Model Loaded):\n\n"
                }
            )
            kbArticles.take(2).forEach { art ->
                sb.append("• ").append(if (isArabicUi) art.titleAr else art.titleEn).append("\n")
                sb.append(if (isArabicUi) art.summaryAr else art.summaryEn).append("\n")
                val principle = if (isArabicUi) art.principleAr else art.principleEn
                if (principle.isNotBlank()) {
                    sb.append(if (isArabicUi) "مبدأ العمل: " else "Principle: ")
                    sb.append(principle).append("\n")
                }
                val pins = if (isArabicUi) art.pinsAr else art.pinsEn
                if (pins.isNotBlank()) {
                    sb.append(if (isArabicUi) "الأطراف: " else "Pinout: ")
                    sb.append(pins).append("\n")
                }
                val faults = if (isArabicUi) art.faultsAr else art.faultsEn
                if (faults.isNotBlank()) {
                    sb.append(if (isArabicUi) "الأعطال المحتملة: " else "Likely Faults: ")
                    sb.append(faults).append("\n")
                }
                val testing = if (isArabicUi) art.testingAr else art.testingEn
                if (testing.isNotBlank()) {
                    sb.append(if (isArabicUi) "الفحص الآمن: " else "Safe Testing: ")
                    sb.append(testing).append("\n")
                }
                val note = if (isArabicUi) art.confidenceNoteAr else art.confidenceNoteEn
                if (note.isNotBlank()) {
                    sb.append(if (isArabicUi) "ملاحظة دقة: " else "Accuracy Note: ")
                    sb.append(note).append("\n")
                }
                sb.append("\n")
            }
        } else {
            sb.append(
                if (isArabicUi) {
                    "لا يوجد نموذج GGUF محمّل حالياً، ولم يتم العثور على مقال مطابق تماماً في قاعدة المعرفة لسؤالك: \"$query\". يمكنك تحميل ملف Qwen2.5-0.5B-Instruct Q4_0 من الإعدادات أو تصفح موسوعة الإلكترونيات."
                } else {
                    "No GGUF model is currently loaded, and no strict match was found in the local Encyclopedia for: \"$query\". Load a Qwen2.5-0.5B-Instruct Q4_0 GGUF file in Settings or explore the Electronics Encyclopedia."
                }
            )
            sb.append("\n\n")
        }

        val hints = if (isArabicUi) assessment.missingInfoHintsAr else assessment.missingInfoHintsEn
        if (hints.isNotEmpty()) {
            sb.append(if (isArabicUi) "معلومات مطلوبة لتضييق الاحتمالات:\n" else "Missing details needed to narrow probabilities:\n")
            hints.forEach { sb.append("- ").append(it).append("\n") }
        }
        return sb.toString().trim()
    }

    private fun resolveDisplayName(uri: Uri): String? {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst()) {
                return c.getString(0)
            }
        }
        return uri.lastPathSegment
    }

    private fun resolveFileSize(uri: Uri): Long {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { c ->
            if (c.moveToFirst() && !c.isNull(0)) {
                return c.getLong(0)
            }
        }
        return -1L
    }
}
