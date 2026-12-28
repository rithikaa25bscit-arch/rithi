package com.flasha.app.domain.repository

import com.flasha.app.domain.model.VocabWord
import kotlinx.coroutines.flow.Flow

interface VocabRepository {
    fun observeAllWords(): Flow<List<VocabWord>>
    fun searchWords(query: String): Flow<List<VocabWord>>
    suspend fun ensureSeeded()
    suspend fun setLearned(wordId: Long, learned: Boolean)
    suspend fun setFavorite(wordId: Long, favorite: Boolean)
}
