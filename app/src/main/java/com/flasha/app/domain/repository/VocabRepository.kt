package com.flasha.app.domain.repository

import com.flasha.app.domain.model.VocabWord
import kotlinx.coroutines.flow.Flow

interface VocabRepository {
    fun observeAllWords(): Flow<List<VocabWord>>
    fun searchWords(query: String): Flow<List<VocabWord>>
    fun observeSearchHistory(): Flow<List<String>>
    suspend fun ensureSeeded()
    suspend fun addWord(word: VocabWord): Long
    suspend fun importWords(words: List<VocabWord>)
    suspend fun setLearned(wordId: Long, learned: Boolean)
    suspend fun setFavorite(wordId: Long, favorite: Boolean)
    suspend fun recordSearch(query: String)
    suspend fun deleteSearchEntry(query: String)
    suspend fun clearSearchHistory()
}
