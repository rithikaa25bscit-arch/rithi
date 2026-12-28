package com.flasha.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.flasha.app.data.local.entity.DailyChallengeHistoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyChallengeDao {

    @Query("SELECT * FROM daily_challenge_history ORDER BY date_key DESC LIMIT 30")
    fun observeHistory(): Flow<List<DailyChallengeHistoryEntity>>

    @Query("SELECT * FROM daily_challenge_history WHERE date_key = :dateKey LIMIT 1")
    fun observeByDate(dateKey: String): Flow<DailyChallengeHistoryEntity?>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIfAbsent(entry: DailyChallengeHistoryEntity): Long
}
