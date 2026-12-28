package com.flasha.app.data.repository

import com.flasha.app.data.local.VocabSeedData
import com.flasha.app.data.local.dao.VocabDao
import com.flasha.app.data.local.entity.VocabWordEntity
import com.flasha.app.domain.model.VocabWord
import com.flasha.app.domain.repository.VocabRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomVocabRepository(
    private val vocabDao: VocabDao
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

    override suspend fun ensureSeeded() {
        if (vocabDao.count() == 0) {
            vocabDao.insertAll(VocabSeedData.defaultWords())
        }
    }

    override suspend fun setLearned(wordId: Long, learned: Boolean) {
        val timestamp = if (learned) System.currentTimeMillis() else 0L
        vocabDao.setLearned(wordId, learned, timestamp)
    }

    override suspend fun setFavorite(wordId: Long, favorite: Boolean) {
        vocabDao.setFavorite(wordId, favorite)
    }

    private fun VocabWordEntity.toDomain(): VocabWord = VocabWord(
        id = id,
        word = word,
        phonetic = phonetic,
        partOfSpeech = partOfSpeech,
        meaning = meaning,
        exampleSentence = exampleSentence,
        category = category,
        difficulty = difficulty,
        isLearned = isLearned,
        isFavorite = isFavorite,
        lastStudiedAt = lastStudiedAt
    )
}
