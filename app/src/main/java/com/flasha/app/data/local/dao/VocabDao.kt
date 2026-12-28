package com.flasha.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.flasha.app.data.local.entity.VocabWordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface VocabDao {

    @Query("SELECT * FROM vocab_words ORDER BY LOWER(word) ASC")
    fun observeAll(): Flow<List<VocabWordEntity>>

    @Query(
        """
        SELECT * FROM vocab_words
        WHERE LOWER(word) LIKE '%' || LOWER(:query) || '%'
           OR LOWER(meaning) LIKE '%' || LOWER(:query) || '%'
           OR LOWER(definition) LIKE '%' || LOWER(:query) || '%'
           OR LOWER(synonyms) LIKE '%' || LOWER(:query) || '%'
           OR LOWER(category) LIKE '%' || LOWER(:query) || '%'
        ORDER BY LOWER(word) ASC
        """
    )
    fun search(query: String): Flow<List<VocabWordEntity>>

    @Query("SELECT COUNT(*) FROM vocab_words")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(words: List<VocabWordEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWord(word: VocabWordEntity): Long

    @Query("UPDATE vocab_words SET is_learned = :learned, last_studied_at = :timestamp WHERE id = :wordId")
    suspend fun setLearned(wordId: Long, learned: Boolean, timestamp: Long)

    @Query("UPDATE vocab_words SET is_favorite = :favorite WHERE id = :wordId")
    suspend fun setFavorite(wordId: Long, favorite: Boolean)

    @Query("UPDATE vocab_words SET is_learned = 0, last_studied_at = 0")
    suspend fun resetAllProgress()
}
