package com.flasha.app.data.remote

import com.flasha.app.domain.model.VocabWord
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * Integration layer for the public Free Dictionary API
 * (https://api.dictionaryapi.dev/api/v2/entries/en/{word}).
 *
 * Offline-first: DictionaryScreen queries the local Room database immediately.
 * Call [fetchWordDefinition] when network permission is enabled and the user wants
 * to expand the local dataset from the online dictionary API.
 */
object DictionaryApiService {

    private const val BASE_URL = "https://api.dictionaryapi.dev/api/v2/entries/en/"

    suspend fun fetchWordDefinition(rawWord: String): Result<VocabWord> =
        withContext(Dispatchers.IO) {
            runCatching {
                val encoded = URLEncoder.encode(rawWord.trim().lowercase(), "UTF-8")
                val url = URL("$BASE_URL$encoded")
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 5_000
                    readTimeout = 5_000
                }
                try {
                    val code = conn.responseCode
                    if (code !in 200..299) {
                        error("Word not found online (HTTP $code).")
                    }
                    val body = conn.inputStream.bufferedReader().use { it.readText() }
                    parseFirstEntry(body, rawWord.trim())
                } finally {
                    conn.disconnect()
                }
            }
        }

    internal fun parseFirstEntry(jsonBody: String, fallbackWord: String): VocabWord {
        val root = JSONArray(jsonBody)
        val entry = root.getJSONObject(0)
        val word = entry.optString("word", fallbackWord).replaceFirstChar { it.uppercase() }
        val phonetic = entry.optString("phonetic", "")
        val meanings = entry.optJSONArray("meanings")
        val firstMeaning = meanings?.optJSONObject(0)
        val partOfSpeech = firstMeaning?.optString("partOfSpeech", "Noun")
            ?.replaceFirstChar { it.uppercase() } ?: "Noun"
        val definitions = firstMeaning?.optJSONArray("definitions")
        val firstDef = definitions?.optJSONObject(0)
        val definitionText = firstDef?.optString("definition", "No definition available.")
            ?: "No definition available."
        val example = firstDef?.optString("example", "")?.ifBlank {
            "Use \"$word\" in a sentence to remember its meaning."
        } ?: "Use \"$word\" in a sentence to remember its meaning."

        val synonyms = firstMeaning?.optJSONArray("synonyms")?.toCommaString().orEmpty()
        val antonyms = firstMeaning?.optJSONArray("antonyms")?.toCommaString().orEmpty()

        return VocabWord(
            id = 0L,
            word = word,
            phonetic = phonetic,
            partOfSpeech = partOfSpeech,
            meaning = definitionText,
            definition = definitionText,
            synonyms = synonyms,
            antonyms = antonyms,
            exampleSentence = example,
            category = "Custom",
            difficulty = 2,
            isLearned = false,
            isFavorite = false,
            lastStudiedAt = 0L
        )
    }

    private fun JSONArray.toCommaString(): String {
        val list = mutableListOf<String>()
        for (i in 0 until minOf(length(), 5)) {
            val value = optString(i)
            if (value.isNotBlank()) list.add(value.replaceFirstChar { it.uppercase() })
        }
        return list.joinToString(", ")
    }
}
