package com.flasha.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.flasha.app.data.local.entity.FlashItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FlashItemDao {

    @Query("SELECT * FROM flash_items WHERE user_id = :userId ORDER BY created_at DESC")
    fun observeForUser(userId: Long): Flow<List<FlashItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: FlashItemEntity): Long

    @Query("UPDATE flash_items SET is_completed = :completed WHERE id = :itemId")
    suspend fun setCompleted(itemId: Long, completed: Boolean)

    @Delete
    suspend fun delete(item: FlashItemEntity)

    @Query("DELETE FROM flash_items WHERE id = :itemId")
    suspend fun deleteById(itemId: Long)
}
