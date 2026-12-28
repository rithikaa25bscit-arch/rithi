package com.flasha.app.data.local

import android.content.Context
import com.flasha.app.domain.model.VocabWord
import org.json.JSONArray
import org.json.JSONObject

data class ImportResult(
    val words: List<VocabWord>,
    val skippedCount: Int,
    val errorMessage: String? = null
)

/**
 * Parses expandable vocabulary datasets from JSON arrays or bundled asset packs.
 * Missing optional fields are left blank instead of inventing placeholder definitions or examples.
 */
object VocabularyImporter {

    private const val BUNDLED_EXPANSION_ASSET = "vocab_expansion_pack.json"

    fun loadBundledExpansionPack(context: Context): ImportResult {
        return runCatching {
            val raw = context.assets.open(BUNDLED_EXPANSION_ASSET)
                .bufferedReader()
                .use { it.readText() }
            parseJsonDataset(raw)
        }.getOrElse { error ->
            ImportResult(
                words = emptyList(),
                skippedCount = 0,
                errorMessage = "Could not load offline expansion pack: ${error.localizedMessage ?: "unknown error"}"
            )
        }
    }

    fun parseJsonDataset(rawJson: String): ImportResult {
        val trimmed = rawJson.trim()
        if (trimmed.isEmpty()) {
            return ImportResult(emptyList(), 0, "Paste a JSON array of vocabulary entries to import.")
        }

        return runCatching {
            val array = JSONArray(trimmed)
            val parsed = mutableListOf<VocabWord>()
            var skipped = 0

            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i)
                if (obj == null) {
                    skipped++
                    continue
                }
                val entry = parseObject(obj)
                if (entry == null) {
                    skipped++
                } else {
                    parsed.add(entry)
                }
            }

            ImportResult(words = parsed, skippedCount = skipped)
        }.getOrElse { error ->
            ImportResult(
                words = emptyList(),
                skippedCount = 0,
                errorMessage = "Invalid JSON format: ${error.localizedMessage ?: "expected a JSON array"}"
            )
        }
    }

    private fun parseObject(obj: JSONObject): VocabWord? {
        val word = obj.optString("word", "").trim().replaceFirstChar { it.uppercase() }
        if (word.isBlank()) return null

        val definition = obj.optString("definition", "").trim()
        val meaning = obj.optString("meaning", "")
            .ifBlank { obj.optString("simpleMeaning", "") }
            .trim()

        // Never invent a definition or meaning if neither is supplied.
        if (definition.isBlank() && meaning.isBlank()) return null

        val phonetic = obj.optString("phonetic", "").trim()
        val partOfSpeech = obj.optString("partOfSpeech", "").trim()
        val example = obj.optString("example", "")
            .ifBlank { obj.optString("exampleSentence", "") }
            .trim()
        val synonyms = obj.optStringOrArray("synonyms")
        val antonyms = obj.optStringOrArray("antonyms")
        val category = obj.optString("category", "").trim().ifBlank { "Imported" }
        val difficulty = obj.optInt("difficulty", 2).coerceIn(1, 3)

        return VocabWord(
            id = 0L,
            word = word,
            phonetic = phonetic,
            partOfSpeech = partOfSpeech,
            meaning = meaning.ifBlank { definition },
            definition = definition.ifBlank { meaning },
            synonyms = synonyms,
            antonyms = antonyms,
            exampleSentence = example,
            category = category,
            difficulty = difficulty,
            isLearned = false,
            isFavorite = false,
            lastStudiedAt = 0L
        )
    }

    private fun JSONObject.optStringOrArray(key: String): String {
        val arr = optJSONArray(key)
        if (arr != null) {
            val items = mutableListOf<String>()
            for (i in 0 until arr.length()) {
                val value = arr.optString(i).trim()
                if (value.isNotBlank()) items.add(value)
            }
            return items.joinToString(", ")
        }
        return optString(key, "").trim()
    }
}
