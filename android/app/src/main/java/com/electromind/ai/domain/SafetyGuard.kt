package com.electromind.ai.domain

import com.electromind.ai.data.KnowledgeArticle

data class SafetyAssessment(
    val isHighVoltageHazard: Boolean,
    val hazardWarningEn: String? = null,
    val hazardWarningAr: String? = null,
    val missingInfoHintsEn: List<String> = emptyList(),
    val missingInfoHintsAr: List<String> = emptyList()
)

object SafetyGuard {

    private val highVoltageKeywords = listOf(
        // English
        "220v", "230v", "240v", "110v", "120v", "380v", "400v",
        "mains", "ac outlet", "wall socket", "breaker panel", "circuit breaker",
        "distribution board", "three phase", "3-phase", "microwave transformer",
        "microwave capacitor", "crt flyback", "high voltage", "live wire",
        "hot wire", "neon sign transformer", "inverter output", "kilovolt", "kv",
        // Arabic
        "كهرباء المنزل", "كهرباء المنازل", "فيش الحائط", "قاطع الكهرباء",
        "لوحة التوزيع", "جهد عالي", "الجهد العالي", "ضغط عالي", "220 فولت",
        "230 فولت", "110 فولت", "380 فولت", "ثلاثي الطور", "3 فاز",
        "مكثف الميكروويف", "محول الميكروويف", "سلك حي", "تيار متردد منزلي",
        "مفتاح القاطع", "طبلون"
    )

    private val diagnosticKeywords = listOf(
        "not working", "dead", "no power", "short", "overheating", "smoke", "burned",
        "لا يعمل", "ميت", "شورت", "قصر", "سخونة", "احتراق", "عطل", "مشكلة", "فاصل"
    )

    fun assess(query: String): SafetyAssessment {
        val lower = query.lowercase()
        val isHazard = highVoltageKeywords.any { lower.contains(it) }
        val needsMeasurements = diagnosticKeywords.any { lower.contains(it) } &&
            !Regex("""\d+(\.\d+)?\s*(v|volt|a|amp|ma|ohm|ω|فولت|أمبير|أوم)""").containsMatchIn(lower)

        return SafetyAssessment(
            isHighVoltageHazard = isHazard,
            hazardWarningEn = if (isHazard) {
                "HIGH-VOLTAGE SAFETY NOTICE: Mains AC and high-voltage circuits carry lethal shock and arc-flash risks. ElectroMind AI will not provide live-wire work instructions. Disconnect power completely, verify zero energy safely, or consult a certified electrician."
            } else null,
            hazardWarningAr = if (isHazard) {
                "تنبيه سلامة (جهد عالٍ): دوائر كهرباء المنازل والجهد العالي تشكل خطراً مميتاً بالصعق الكهربائي. لن يقدم التطبيق تعليمات للعمل على خطوط حية. افصل المصدر تماماً أو استعن بفني كهربائي مؤهل."
            } else null,
            missingInfoHintsEn = if (needsMeasurements) {
                listOf(
                    "Supply voltage rating (e.g., 5V, 12V DC) and measured rail voltage",
                    "Visible damage (swollen capacitor, burnt resistor, blown fuse)",
                    "Behavior under load vs no-load"
                )
            } else emptyList(),
            missingInfoHintsAr = if (needsMeasurements) {
                listOf(
                    "جهد التغذية المتوقع وقراءة الملتيميتر الفعلية (V)",
                    "أي تلف ظاهري (مكثف منتفخ، مقاومة محترقة، فيوز تالف)",
                    "سلوك الجهاز بدون حمل مقارنةً مع وجود حمل"
                )
            } else emptyList()
        )
    }

    fun buildQwenChatMlPrompt(
        userQuery: String,
        historyPairs: List<Pair<String, String>>,
        kbArticles: List<KnowledgeArticle>,
        assessment: SafetyAssessment,
        isArabicUi: Boolean
    ): String {
        val sb = StringBuilder()

        sb.append("<|im_start|>system\n")
        sb.append(
            """
            You are ElectroMind AI, an offline educational electronics and electrical diagnostics assistant.
            STRICT RULES:
            1. Never fabricate multimeter readings, measurements, or test results.
            2. Never claim that you physically inspected or tested the user's device.
            3. Explicitly separate CONFIRMED FACTS from DIAGNOSTIC PROBABILITIES / HYPOTHESES.
            4. If key measurements or component details are missing, politely ask the user for them.
            5. NEVER give step-by-step instructions to work on live mains AC (110V-400V), breaker panels, or high-voltage capacitors; warn the user to hire a qualified technician.
            6. Answer clearly and concisely in the user's language (${if (isArabicUi) "Arabic or matching user language" else "English or matching user language"}).
            """.trimIndent()
        )

        if (assessment.isHighVoltageHazard) {
            sb.append("\n\nCRITICAL SAFETY OVERRIDE: The user mentioned high voltage or mains electricity. Refuse any unsafe live-work instructions and advise hiring a certified electrician.")
        }

        if (kbArticles.isNotEmpty()) {
            sb.append("\n\nLOCAL KNOWLEDGE BASE REFERENCES (use as verified technical grounding):\n")
            kbArticles.take(3).forEachIndexed { idx, article ->
                sb.append("[Ref ${idx + 1}] ${article.titleEn} / ${article.titleAr}\n")
                sb.append("${article.summaryEn}\n")
                if (article.diagnosticsEn.isNotBlank()) {
                    sb.append("Diagnostics: ${article.diagnosticsEn}\n")
                }
            }
        }
        sb.append("<|im_end|>\n")

        // Include up to 2 recent turns to fit comfortably in mobile n_ctx
        historyPairs.takeLast(2).forEach { (userTurn, assistantTurn) ->
            sb.append("<|im_start|>user\n").append(userTurn).append("<|im_end|>\n")
            if (assistantTurn.isNotBlank()) {
                sb.append("<|im_start|>assistant\n").append(assistantTurn).append("<|im_end|>\n")
            }
        }

        sb.append("<|im_start|>user\n").append(userQuery).append("<|im_end|>\n")
        sb.append("<|im_start|>assistant\n")
        return sb.toString()
    }
}
