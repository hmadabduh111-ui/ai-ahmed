package com.electromind.ai.data

import org.json.JSONArray
import org.json.JSONObject

data class KnowledgeParseResult(
    val packName: String,
    val articles: List<KnowledgeArticle>
)

object KnowledgeJsonParser {

    fun parseJson(
        rawJson: String,
        defaultPackName: String = "local_pack",
        isCustomImported: Boolean = false
    ): Result<KnowledgeParseResult> {
        val trimmed = rawJson.trim()
        if (trimmed.isEmpty()) {
            return Result.failure(IllegalArgumentException("Knowledge pack JSON is empty."))
        }

        return try {
            val packName: String
            val array: JSONArray

            when {
                trimmed.startsWith("[") -> {
                    packName = defaultPackName
                    array = JSONArray(trimmed)
                }
                trimmed.startsWith("{") -> {
                    val root = JSONObject(trimmed)
                    packName = root.optString("packName", defaultPackName).ifBlank { defaultPackName }
                    array = root.optJSONArray("articles")
                        ?: return Result.failure(
                            IllegalArgumentException("JSON object must contain an 'articles' array.")
                        )
                }
                else -> {
                    return Result.failure(
                        IllegalArgumentException("Invalid JSON format. Expected an array or pack object.")
                    )
                }
            }

            if (array.length() == 0) {
                return Result.failure(IllegalArgumentException("Knowledge pack contains zero articles."))
            }

            val parsed = mutableListOf<KnowledgeArticle>()
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i)
                    ?: return Result.failure(IllegalArgumentException("Item at index $i is not a JSON object."))
                val article = parseArticleObject(obj, i, isCustomImported)
                parsed += article
            }

            Result.success(KnowledgeParseResult(packName = packName, articles = parsed))
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }

    private fun parseArticleObject(
        obj: JSONObject,
        index: Int,
        isCustomImported: Boolean
    ): KnowledgeArticle {
        val slug = obj.optString("slug", "").trim()
        require(slug.isNotEmpty()) { "Article at index $index is missing 'slug'." }

        val rawTitleEn = obj.optString("titleEn", "").trim()
        val rawTitleAr = obj.optString("titleAr", "").trim()
        require(rawTitleEn.isNotEmpty() || rawTitleAr.isNotEmpty()) {
            "Article '$slug' must provide 'titleEn' or 'titleAr'."
        }

        val rawSummaryEn = obj.optString("summaryEn", "").trim()
        val rawSummaryAr = obj.optString("summaryAr", "").trim()
        require(rawSummaryEn.isNotEmpty() || rawSummaryAr.isNotEmpty()) {
            "Article '$slug' must provide 'summaryEn' or 'summaryAr'."
        }

        val category = KbCategory.fromKey(obj.optString("category", ""))
        val sectionRaw = obj.optString("section", "").trim()
        val section = if (sectionRaw.isNotEmpty()) KbSection.fromKey(sectionRaw) else category.section

        return KnowledgeArticle(
            slug = slug,
            section = section,
            category = category,
            titleEn = rawTitleEn.ifEmpty { rawTitleAr },
            titleAr = rawTitleAr.ifEmpty { rawTitleEn },
            symbolText = obj.optString("symbolText", "").trim(),
            illustrationKey = obj.optString("illustrationKey", "ic").trim().ifEmpty { "ic" },
            aliases = obj.optString("aliases", "").trim(),
            summaryEn = rawSummaryEn.ifEmpty { rawSummaryAr },
            summaryAr = rawSummaryAr.ifEmpty { rawSummaryEn },
            principleEn = obj.optString("principleEn", "").trim(),
            principleAr = obj.optString("principleAr", "").trim(),
            typesEn = obj.optString("typesEn", "").trim(),
            typesAr = obj.optString("typesAr", "").trim(),
            pinsEn = obj.optString("pinsEn", "").trim(),
            pinsAr = obj.optString("pinsAr", "").trim(),
            specsEn = obj.optString("specsEn", "").trim(),
            specsAr = obj.optString("specsAr", "").trim(),
            usesEn = obj.optString("usesEn", "").trim(),
            usesAr = obj.optString("usesAr", "").trim(),
            faultsEn = obj.optString("faultsEn", "").trim(),
            faultsAr = obj.optString("faultsAr", "").trim(),
            testingEn = obj.optString("testingEn", "").trim(),
            testingAr = obj.optString("testingAr", "").trim(),
            examplesEn = obj.optString("examplesEn", "").trim(),
            examplesAr = obj.optString("examplesAr", "").trim(),
            similarEn = obj.optString("similarEn", "").trim(),
            similarAr = obj.optString("similarAr", "").trim(),
            sources = obj.optString("sources", "").trim(),
            confidenceNoteEn = obj.optString("confidenceNoteEn", "").trim(),
            confidenceNoteAr = obj.optString("confidenceNoteAr", "").trim(),
            isCustomImported = isCustomImported
        )
    }
}
