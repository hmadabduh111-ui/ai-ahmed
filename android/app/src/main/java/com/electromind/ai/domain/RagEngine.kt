package com.electromind.ai.domain

import com.electromind.ai.data.KnowledgeArticle

data class RagMatch(
    val article: KnowledgeArticle,
    val score: Double,
    val matchedTerms: List<String>
)

object RagEngine {

    private val arabicDiacriticsRegex = Regex("""[\u064B-\u065F\u0670\u0640]""")
    private val nonWordRegex = Regex("""[^\p{L}\p{N}]+""")

    private val preservedShortTechTokens = setOf(
        "ic", "r", "c", "l", "v", "a", "dc", "ac", "rc", "lc", "tv", "ir",
        "555", "7805", "317", "431", "led", "bjt", "fet", "esr", "lcr",
        "psu", "pcb", "pwm", "ldo", "npn", "pnp", "smd", "usb", "op",
        "vcc", "gnd", "mos", "igbt", "pmic", "smps", "ntc", "ptc", "ldr",
        "mov", "dmm", "vds", "vgs", "vce", "kvl", "kcl", "ol", "pd", "qc"
    )

    private val stopWords = setOf(
        // English
        "the", "and", "for", "with", "that", "this", "from", "what", "how",
        "why", "when", "where", "which", "who", "are", "was", "were", "can",
        "could", "should", "would", "does", "did", "have", "has", "had",
        "about", "into", "your", "you", "my", "our", "me", "explain", "tell",
        "check", "test", "please", "help", "need", "want", "not", "but",
        // Arabic (already normalized: ة->ه, أ/إ/آ->ا, ى->ي)
        "ما", "هو", "هي", "هم", "هل", "كيف", "لماذا", "متي", "اين", "كم",
        "عن", "في", "من", "الي", "علي", "مع", "هذا", "هذه", "ذلك", "تلك",
        "التي", "الذي", "الذين", "او", "و", "ثم", "ان", "كان", "يكون",
        "اشرح", "عرف", "اريد", "ممكن", "لو", "سمحت", "لي", "عندي", "لدي",
        "بشكل", "مفصل", "بالتفصيل", "عملي", "طريقه", "كيف", "افحص", "فحص"
    )

    // Bilingual domain term bridges so Arabic/English mixed queries hit high precision
    private val bilingualExpansions: Map<String, List<String>> = mapOf(
        "مقاومه" to listOf("resistor", "ohm", "resistance"),
        "المقاومه" to listOf("resistor", "ohm"),
        "المقاومات" to listOf("resistor", "resistors"),
        "مكثف" to listOf("capacitor", "esr", "capacitance"),
        "المكثف" to listOf("capacitor", "esr"),
        "المكثفات" to listOf("capacitor", "capacitors", "esr"),
        "دايود" to listOf("diode", "zener", "schottky", "rectifier"),
        "الدايود" to listOf("diode", "rectifier"),
        "زينر" to listOf("zener", "diode"),
        "شوتكي" to listOf("schottky", "diode"),
        "قنطره" to listOf("bridge", "rectifier"),
        "موسفت" to listOf("mosfet", "gate", "drain", "source"),
        "الموسفت" to listOf("mosfet", "gate", "drain", "source"),
        "ترانزستور" to listOf("transistor", "bjt", "mosfet", "npn", "pnp"),
        "الترانزستور" to listOf("transistor", "bjt", "mosfet"),
        "ملف" to listOf("inductor", "coil", "choke"),
        "محول" to listOf("transformer", "smps"),
        "فيوز" to listOf("fuse"),
        "ريليه" to listOf("relay"),
        "كريستاله" to listOf("crystal", "oscillator"),
        "منظم" to listOf("regulator", "ldo", "buck", "boost"),
        "شاحن" to listOf("charger", "charging", "usb"),
        "شحن" to listOf("charging", "charger", "battery"),
        "بطاريه" to listOf("battery", "bms", "li-ion"),
        "شاشه" to listOf("display", "monitor", "backlight", "tv"),
        "اضاءه" to listOf("backlight", "led", "lighting"),
        "صوت" to listOf("audio", "speaker", "amplifier"),
        "سخونه" to listOf("overheating", "thermal", "heat"),
        "حراره" to listOf("overheating", "thermal", "ntc"),
        "ملتيميتر" to listOf("multimeter", "dmm"),
        "اوسيلوسكوب" to listOf("oscilloscope"),
        "اوم" to listOf("ohm", "ohms"),
        "كيرشوف" to listOf("kirchhoff", "kvl", "kcl"),
        "قصر" to listOf("short", "fault"),
        "شورت" to listOf("short", "fault"),
        "فاصل" to listOf("no power", "dead", "fault")
    )

    fun normalizeText(input: String): String {
        if (input.isBlank()) return ""
        val noDiacritics = arabicDiacriticsRegex.replace(input, "")
        val sb = StringBuilder(noDiacritics.length)
        for (ch in noDiacritics) {
            sb.append(
                when (ch) {
                    'أ', 'إ', 'آ', 'ٱ' -> 'ا'
                    'ة' -> 'ه'
                    'ى' -> 'ي'
                    'ؤ' -> 'و'
                    'ئ' -> 'ي'
                    else -> ch.lowercaseChar()
                }
            )
        }
        return sb.toString()
    }

    fun extractKeywords(query: String): List<String> {
        val norm = normalizeText(query)
        if (norm.isBlank()) return emptyList()

        val rawTokens = norm.split(nonWordRegex).filter { it.isNotBlank() }
        val collected = linkedSetOf<String>()

        for (tok in rawTokens) {
            if (tok in stopWords) continue
            if (tok.length >= 2 || tok in preservedShortTechTokens) {
                collected += tok
                // Strip leading Arabic "ال" or "و/ب/ل" prefix for better stem recall
                if (tok.length > 4 && tok.startsWith("ال")) {
                    collected += tok.removePrefix("ال")
                }
                bilingualExpansions[tok]?.forEach { expanded ->
                    collected += expanded
                }
            }
        }
        return collected.toList()
    }

    fun retrieveRelevantArticles(
        query: String,
        candidates: List<KnowledgeArticle>,
        maxResults: Int = 3,
        minScoreThreshold: Double = 6.0
    ): List<RagMatch> {
        if (query.isBlank() || candidates.isEmpty()) return emptyList()
        val normQuery = normalizeText(query).trim()
        val keywords = extractKeywords(query)
        if (keywords.isEmpty()) return emptyList()

        val matches = candidates.mapNotNull { article ->
            scoreArticle(normQuery, keywords, article)
        }
            .filter { it.score >= minScoreThreshold }
            .sortedByDescending { it.score }
            .take(maxResults)

        return matches
    }

    private fun scoreArticle(
        normQuery: String,
        keywords: List<String>,
        article: KnowledgeArticle
    ): RagMatch? {
        val titleField = normalizeText("${article.titleEn} ${article.titleAr}")
        val aliasField = normalizeText(article.aliases)
        val summaryField = normalizeText("${article.summaryEn} ${article.summaryAr}")
        val faultsTestingField = normalizeText(
            "${article.faultsEn} ${article.faultsAr} ${article.testingEn} ${article.testingAr}"
        )
        val bodyField = normalizeText(
            "${article.principleEn} ${article.principleAr} " +
                "${article.typesEn} ${article.typesAr} " +
                "${article.pinsEn} ${article.pinsAr} " +
                "${article.specsEn} ${article.specsAr} " +
                "${article.usesEn} ${article.usesAr} " +
                "${article.examplesEn} ${article.examplesAr} " +
                "${article.similarEn} ${article.similarAr}"
        )

        var score = 0.0
        val matched = linkedSetOf<String>()

        if (normQuery.length >= 3 && (titleField.contains(normQuery) || aliasField.contains(normQuery))) {
            score += 12.0
        }

        val aliasTokens = aliasField.split(nonWordRegex).filter { it.isNotBlank() }.toSet()

        for (kw in keywords) {
            var hit = false
            if (kw in aliasTokens) {
                score += 9.0
                hit = true
            } else if (aliasField.containsWordOrTech(kw)) {
                score += 6.5
                hit = true
            }

            if (titleField.containsWordOrTech(kw)) {
                score += 7.0
                hit = true
            }

            if (summaryField.containsWordOrTech(kw)) {
                score += 3.5
                hit = true
            }

            if (faultsTestingField.containsWordOrTech(kw)) {
                score += 3.0
                hit = true
            }

            if (bodyField.containsWordOrTech(kw)) {
                score += 1.75
                hit = true
            }

            if (hit) matched += kw
        }

        if (matched.isEmpty()) return null

        val coverageBonus = (matched.size.toDouble() / keywords.size.coerceAtLeast(1)) * 4.0
        val total = score + coverageBonus
        return RagMatch(article = article, score = total, matchedTerms = matched.toList())
    }

    private fun String.containsWordOrTech(kw: String): Boolean {
        if (kw.length <= 2) {
            return Regex("""(?:^|[^\p{L}\p{N}])${Regex.escape(kw)}(?:$|[^\p{L}\p{N}])""")
                .containsMatchIn(this)
        }
        return this.contains(kw)
    }

    fun formatArticlesForPrompt(
        articles: List<KnowledgeArticle>,
        isArabicUi: Boolean
    ): String {
        if (articles.isEmpty()) return ""
        val sb = StringBuilder()
        articles.take(3).forEachIndexed { idx, art ->
            sb.append("[Ref ${idx + 1}] ${art.titleEn} | ${art.titleAr}\n")
            sb.append("Function: ${if (isArabicUi) art.summaryAr else art.summaryEn}\n")
            val principle = if (isArabicUi) art.principleAr else art.principleEn
            if (principle.isNotBlank()) sb.append("Principle: ${principle.take(260)}\n")
            val pins = if (isArabicUi) art.pinsAr else art.pinsEn
            if (pins.isNotBlank()) sb.append("Pins/Specs: ${pins.take(220)}\n")
            val testing = if (isArabicUi) art.testingAr else art.testingEn
            if (testing.isNotBlank()) sb.append("Safe Testing: ${testing.take(260)}\n")
            val faults = if (isArabicUi) art.faultsAr else art.faultsEn
            if (faults.isNotBlank()) sb.append("Faults: ${faults.take(260)}\n")
            val note = if (isArabicUi) art.confidenceNoteAr else art.confidenceNoteEn
            if (note.isNotBlank()) sb.append("Accuracy Note: ${note.take(180)}\n")
            sb.append("\n")
        }
        return sb.toString().trim()
    }
}
