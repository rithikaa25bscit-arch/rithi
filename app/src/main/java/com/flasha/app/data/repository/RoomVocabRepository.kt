package com.flasha.app.data.repository

import com.flasha.app.data.local.VocabSeedData
import com.flasha.app.data.local.dao.SearchHistoryDao
import com.flasha.app.data.local.dao.VocabDao
import com.flasha.app.data.local.entity.SearchHistoryEntity
import com.flasha.app.data.local.entity.VocabWordEntity
import com.flasha.app.domain.model.VocabWord
import com.flasha.app.domain.repository.VocabRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomVocabRepository(
    private val vocabDao: VocabDao,
    private val searchHistoryDao: SearchHistoryDao
) : VocabRepository {

    override fun observeAllWords(): Flow<List<VocabWord>> {
        return vocabDao.observeAll().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun searchWords(query: String): Flow<List<VocabWord>> {
        return vocabDao.search(query).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun observeSearchHistory(): Flow<List<String>> {
        return searchHistoryDao.observeRecent().map { list ->
            list.map { it.query }
        }
    }

    override suspend fun ensureSeeded() {
        if (vocabDao.count() == 0) {
            vocabDao.insertAll(VocabSeedData.defaultWords())
        }
    }

    override suspend fun addWord(word: VocabWord): Long {
        return vocabDao.insertWord(word.toEntity())
    }

    override suspend fun importWords(words: List<VocabWord>) {
        vocabDao.insertAll(words.map { it.toEntity() })
    }

    override suspend fun setLearned(wordId: Long, learned: Boolean) {
        val timestamp = if (learned) System.currentTimeMillis() else 0L
        vocabDao.setLearned(wordId, learned, timestamp)
    }

    override suspend fun setFavorite(wordId: Long, favorite: Boolean) {
        vocabDao.setFavorite(wordId, favorite)
    }

    override suspend fun recordSearch(query: String) {
        val clean = query.trim()
        if (clean.length < 2) return
        searchHistoryDao.upsert(
            SearchHistoryEntity(
                query = clean,
                searchedAt = System.currentTimeMillis()
            )
        )
    }

    override suspend fun deleteSearchEntry(query: String) {
        searchHistoryDao.deleteByQuery(query)
    }

    override suspend fun clearSearchHistory() {
        searchHistoryDao.clearAll()
    }

    private fun VocabWordEntity.toDomain(): VocabWord = VocabWord(
        id = id,
        word = word,
        phonetic = phonetic,
        partOfSpeech = partOfSpeech,
        meaning = meaning,
        definition = definition,
        synonyms = synonyms,
        antonyms = antonyms,
        exampleSentence = exampleSentence,
        category = category,
        difficulty = difficulty,
        isLearned = isLearned,
        isFavorite = isFavorite,
        lastStudiedAt = lastStudiedAt
    )

    private fun VocabWord.toEntity(): VocabWordEntity = VocabWordEntity(
        id = id,
        word = word.trim(),
        phonetic = phonetic.trim(),
        partOfSpeech = partOfSpeech.trim(),
        meaning = meaning.trim(),
        definition = definition.trim().ifBlank { meaning.trim() },
        synonyms = synonyms.trim(),
        antonyms = antonyms.trim(),
        exampleSentence = exampleSentence.trim(),
        category = category.trim().ifBlank { "Custom" },
        difficulty = difficulty.coerceIn(1, 3),
        isLearned = isLearned,
        isFavorite = isFavorite,
        lastStudiedAt = lastStudiedAt
    )
}
