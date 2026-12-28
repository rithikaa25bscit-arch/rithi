package com.flasha.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.flasha.app.data.local.entity.CompletedSentenceEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CompletedSentenceDao {

    @Query("SELECT * FROM completed_sentences ORDER BY created_at DESC LIMIT 30")
    fun observeAll(): Flow<List<CompletedSentenceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: CompletedSentenceEntity): Long

    @Query("DELETE FROM completed_sentences WHERE id = :id")
    suspend fun deleteById(id: Long)
}
