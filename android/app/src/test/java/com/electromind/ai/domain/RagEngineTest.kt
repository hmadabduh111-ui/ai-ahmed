package com.electromind.ai.domain

import com.electromind.ai.data.KbCategory
import com.electromind.ai.data.KbSection
import com.electromind.ai.data.KnowledgeArticle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RagEngineTest {

    private val sampleArticles = listOf(
        KnowledgeArticle(
            slug = "comp-mosfet",
            section = KbSection.COMPONENTS,
            category = KbCategory.SEMICONDUCTORS,
            titleEn = "Power Transistors: MOSFET, JFET & IGBT",
            titleAr = "ترانزستورات القدرة: MOSFET و JFET و IGBT",
            aliases = "MOSFET, N-Channel, P-Channel, Gate, Drain, Source, JFET, IGBT",
            summaryEn = "Voltage-controlled power switching transistors with very low RDS(on).",
            summaryAr = "ترانزستورات تبديل قدرة يتم التحكم فيها بالجهد مع مقاومة تشغيل منخفضة.",
            faultsEn = "Gate-Drain-Source dead short under overvoltage or overheating.",
            faultsAr = "قصر كامل بين البوابة والمصرف والمصدر بسبب الجهد الزائد أو الحرارة.",
            testingEn = "Discharge Gate to Source before diode-mode multimeter test.",
            testingAr = "فرّغ البوابة للمصدر قبل فحص الدايود الداخلي بالملتيميتر."
        ),
        KnowledgeArticle(
            slug = "comp-electrolytic-esr",
            section = KbSection.COMPONENTS,
            category = KbCategory.PASSIVES,
            titleEn = "Electrolytic Capacitors & ESR Diagnostics",
            titleAr = "المكثفات الإلكتروليتية والمقاومة المكافئة ESR",
            aliases = "capacitor, electrolytic, ESR, uF, ripple, bulging",
            summaryEn = "High capacitance polarized capacitors used for DC bus smoothing.",
            summaryAr = "مكثفات مستقطبة ذات سعة عالية لتنعيم الجهد المستمر.",
            faultsEn = "Electrolyte dry-out raises ESR and causes SMPS voltage ripple.",
            faultsAr = "جفاف المحلول يرفع ESR ويسبب تموج الجهد وتعثر الإقلاع.",
            testingEn = "Discharge safely first, then check capacitance and ESR.",
            testingAr = "فرغ المكثف بأمان ثم افحص السعة وESR."
        ),
        KnowledgeArticle(
            slug = "ic-555-opamp",
            section = KbSection.COMPONENTS,
            category = KbCategory.ICS,
            titleEn = "Core Analog & Digital ICs: Timer 555 & Op-Amps",
            titleAr = "الدوائر المتكاملة الأساسية: مؤقت 555 ومضخم العمليات",
            aliases = "IC, 555, NE555, Op-Amp, LM358, Logic IC",
            summaryEn = "Timing, waveform generation, comparison, and analog amplification ICs.",
            summaryAr = "دوائر متكاملة للتوقيت وتوليد النبضات وتكبير الإشارات.",
            faultsEn = "Missing VCC or shorted output pin disables oscillation.",
            faultsAr = "غياب التغذية أو قصر الخرج يوقف التذبذب."
        )
    )

    @Test
    fun normalizesArabicFormsAndPreservesTechnicalCodes() {
        val keywords = RagEngine.extractKeywords("ما هو فحص الموسفت MOSFET وقراءة ESR في IC 555؟")
        assertTrue(keywords.contains("mosfet"))
        assertTrue(keywords.contains("esr"))
        assertTrue(keywords.contains("ic"))
        assertTrue(keywords.contains("555"))
    }

    @Test
    fun retrievesStrictlyRelevantArticleForArabicOrAbbreviationQuery() {
        val mosfetMatches = RagEngine.retrieveRelevantArticles(
            query = "كيف أفحص الموسفت بالملتيميتر؟",
            candidates = sampleArticles
        )
        assertEquals(1, mosfetMatches.size)
        assertEquals("comp-mosfet", mosfetMatches.first().article.slug)

        val esrMatches = RagEngine.retrieveRelevantArticles(
            query = "مشكلة ارتفاع ESR في المكثف",
            candidates = sampleArticles
        )
        assertTrue(esrMatches.isNotEmpty())
        assertEquals("comp-electrolytic-esr", esrMatches.first().article.slug)
    }

    @Test
    fun rejectsUnrelatedQueriesWithZeroReferences() {
        val unrelatedEnglish = RagEngine.retrieveRelevantArticles(
            query = "How do I cook spaghetti pasta with tomato sauce?",
            candidates = sampleArticles
        )
        assertTrue("Unrelated English query should produce no fake references", unrelatedEnglish.isEmpty())

        val unrelatedArabic = RagEngine.retrieveRelevantArticles(
            query = "ما هي أفضل وصفة لطبخ الكبسة بالدجاج؟",
            candidates = sampleArticles
        )
        assertTrue("Unrelated Arabic query should produce no fake references", unrelatedArabic.isEmpty())
    }
}
