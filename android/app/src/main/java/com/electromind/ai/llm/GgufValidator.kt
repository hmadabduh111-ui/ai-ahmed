package com.electromind.ai.llm

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.PowerManager
import java.io.File
import java.io.InputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder

data class GgufValidationResult(
    val isValid: Boolean,
    val version: Int = 0,
    val fileSizeBytes: Long = 0L,
    val errorEn: String? = null,
    val errorAr: String? = null,
    val warningEn: String? = null,
    val warningAr: String? = null
)

data class DeviceMemorySnapshot(
    val availableMb: Long,
    val totalMb: Long,
    val isLowMemory: Boolean,
    val thermalStatusLabelEn: String,
    val thermalStatusLabelAr: String,
    val shouldThrottleThreads: Boolean
)

object GgufValidator {
    private const val GGUF_MAGIC = 0x46554747 // "GGUF" little-endian
    private const val MIN_SIZE_BYTES = 1024L * 1024L // 1 MB minimum sanity check
    private const val TARGET_MAX_BYTES = 550L * 1024L * 1024L // ~500MB phone target

    fun validateStreamHeader(input: InputStream, expectedSizeBytes: Long): GgufValidationResult {
        val header = ByteArray(8)
        var readTotal = 0
        while (readTotal < 8) {
            val r = input.read(header, readTotal, 8 - readTotal)
            if (r <= 0) break
            readTotal += r
        }
        return validateHeaderBytes(header, readTotal, expectedSizeBytes)
    }

    fun validateFile(file: File): GgufValidationResult {
        if (!file.exists() || !file.isFile) {
            return GgufValidationResult(
                isValid = false,
                errorEn = "Model file does not exist.",
                errorAr = "ملف النموذج غير موجود."
            )
        }
        val size = file.length()
        return file.inputStream().use { stream ->
            validateStreamHeader(stream, size)
        }
    }

    fun validateHeaderBytes(
        header: ByteArray,
        bytesRead: Int,
        fileSizeBytes: Long
    ): GgufValidationResult {
        if (bytesRead < 8) {
            return GgufValidationResult(
                isValid = false,
                fileSizeBytes = fileSizeBytes,
                errorEn = "File is too small or unreadable to be a valid GGUF model.",
                errorAr = "الملف صغير جداً أو غير قابل للقراءة ولا يمثل نموذج GGUF صالحاً."
            )
        }

        val buffer = ByteBuffer.wrap(header, 0, 8).order(ByteOrder.LITTLE_ENDIAN)
        val magic = buffer.int
        val version = buffer.int

        if (magic != GGUF_MAGIC) {
            return GgufValidationResult(
                isValid = false,
                fileSizeBytes = fileSizeBytes,
                errorEn = "Invalid file signature: not a GGUF model (missing GGUF magic header).",
                errorAr = "توقيع الملف غير صحيح: هذا الملف ليس بصيغة GGUF صالحة."
            )
        }

        if (version !in 1..3) {
            return GgufValidationResult(
                isValid = false,
                version = version,
                fileSizeBytes = fileSizeBytes,
                errorEn = "Unsupported GGUF format version ($version).",
                errorAr = "إصدار صيغة GGUF غير مدعوم ($version)."
            )
        }

        if (fileSizeBytes in 1 until MIN_SIZE_BYTES) {
            return GgufValidationResult(
                isValid = false,
                version = version,
                fileSizeBytes = fileSizeBytes,
                errorEn = "GGUF file looks truncated (< 1 MB).",
                errorAr = "يبدو أن ملف GGUF تالف أو ناقص (أقل من 1 ميجابايت)."
            )
        }

        val tooLargeForTarget = fileSizeBytes > TARGET_MAX_BYTES
        return GgufValidationResult(
            isValid = true,
            version = version,
            fileSizeBytes = fileSizeBytes,
            warningEn = if (tooLargeForTarget) {
                "Model exceeds 500 MB (${fileSizeBytes / (1024 * 1024)} MB). Qwen2.5-0.5B-Instruct Q4_0 (<500 MB) is recommended to prevent low-memory termination."
            } else null,
            warningAr = if (tooLargeForTarget) {
                "حجم الملف يتجاوز 500 MB (${fileSizeBytes / (1024 * 1024)} MB). يُنصح بـ Qwen2.5-0.5B-Instruct Q4_0 (<500 MB) لتجنب نقص الذاكرة."
            } else null
        )
    }

    fun inspectDeviceMemoryAndThermal(context: Context): DeviceMemorySnapshot {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am.getMemoryInfo(memInfo)

        val availMb = memInfo.availMem / (1024L * 1024L)
        val totalMb = memInfo.totalMem / (1024L * 1024L)

        var thermalEn = "Normal"
        var thermalAr = "طبيعية"
        var throttle = false

        val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            when (pm.currentThermalStatus) {
                PowerManager.THERMAL_STATUS_NONE,
                PowerManager.THERMAL_STATUS_LIGHT -> {
                    thermalEn = "Normal"
                    thermalAr = "طبيعية"
                }
                PowerManager.THERMAL_STATUS_MODERATE -> {
                    thermalEn = "Warm (throttling recommended)"
                    thermalAr = "دافئة (يُفضّل تقليل الخيوط)"
                    throttle = true
                }
                else -> {
                    thermalEn = "Hot (thermal guard active)"
                    thermalAr = "ساخنة (حماية الحرارة مفعّلة)"
                    throttle = true
                }
            }
        }

        return DeviceMemorySnapshot(
            availableMb = availMb,
            totalMb = totalMb,
            isLowMemory = memInfo.lowMemory || availMb < 600L,
            thermalStatusLabelEn = thermalEn,
            thermalStatusLabelAr = thermalAr,
            shouldThrottleThreads = throttle || memInfo.lowMemory
        )
    }
}
