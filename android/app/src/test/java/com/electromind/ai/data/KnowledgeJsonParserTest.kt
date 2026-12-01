package com.electromind.ai.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class KnowledgeJsonParserTest {

    @Test
    fun parsesPackObjectWithAllFields() {
        val json = """
            {
              "packName": "expansion_test",
              "articles": [
                {
                  "slug": "comp-zener-test",
                  "section": "COMPONENTS",
                  "category": "SEMICONDUCTORS",
                  "titleEn": "Zener Diode",
                  "titleAr": "دايود الزينر",
                  "symbolText": "─|>|─ (Zener)",
                  "illustrationKey": "diode",
                  "aliases": "zener, 1N4733, breakdown",
                  "summaryEn": "Maintains constant reverse breakdown reference voltage.",
                  "summaryAr": "يثبت الجهد في الانحياز العكسي عند جهد الانهيار المحدد.",
                  "sources": "IEC / ONSemi Datasheet"
                }
              ]
            }
        """.trimIndent()

        val result = KnowledgeJsonParser.parseJson(json, isCustomImported = true)
        assertTrue(result.isSuccess)
        val pack = result.getOrThrow()
        assertEquals("expansion_test", pack.packName)
        assertEquals(1, pack.articles.size)
        val article = pack.articles.first()
        assertEquals("comp-zener-test", article.slug)
        assertEquals(KbSection.COMPONENTS, article.section)
        assertEquals(KbCategory.SEMICONDUCTORS, article.category)
        assertTrue(article.isCustomImported)
    }

    @Test
    fun rejectsMalformedOrMissingRequiredFields() {
        val emptyResult = KnowledgeJsonParser.parseJson("   ")
        assertTrue(emptyResult.isFailure)

        val missingSlug = KnowledgeJsonParser.parseJson("""[{"titleEn":"Test","summaryEn":"S"}]""")
        assertTrue(missingSlug.isFailure)

        val invalidSyntax = KnowledgeJsonParser.parseJson("{not valid json")
        assertTrue(invalidSyntax.isFailure)
    }
}
