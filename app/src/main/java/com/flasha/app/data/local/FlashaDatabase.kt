package com.flasha.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.flasha.app.data.local.dao.CompletedSentenceDao
import com.flasha.app.data.local.dao.DailyChallengeDao
import com.flasha.app.data.local.dao.FlashItemDao
import com.flasha.app.data.local.dao.SearchHistoryDao
import com.flasha.app.data.local.dao.UserDao
import com.flasha.app.data.local.dao.VocabDao
import com.flasha.app.data.local.entity.CompletedSentenceEntity
import com.flasha.app.data.local.entity.DailyChallengeHistoryEntity
import com.flasha.app.data.local.entity.FlashItemEntity
import com.flasha.app.data.local.entity.SearchHistoryEntity
import com.flasha.app.data.local.entity.UserEntity
import com.flasha.app.data.local.entity.VocabWordEntity

@Database(
    entities = [
        UserEntity::class,
        FlashItemEntity::class,
        VocabWordEntity::class,
        SearchHistoryEntity::class,
        CompletedSentenceEntity::class,
        DailyChallengeHistoryEntity::class
    ],
    version = 6,
    exportSchema = false
)
abstract class FlashaDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun flashItemDao(): FlashItemDao
    abstract fun vocabDao(): VocabDao
    abstract fun searchHistoryDao(): SearchHistoryDao
    abstract fun completedSentenceDao(): CompletedSentenceDao
    abstract fun dailyChallengeDao(): DailyChallengeDao

    companion object {
        private const val DB_NAME = "flasha.db"

        @Volatile
        private var instance: FlashaDatabase? = null

        fun getInstance(context: Context): FlashaDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    FlashaDatabase::class.java,
                    DB_NAME
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
