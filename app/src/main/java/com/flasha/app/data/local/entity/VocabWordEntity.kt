package com.flasha.app.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "vocab_words",
    indices = [
        Index(value = ["word"], unique = true),
        Index(value = ["category"])
    ]
)
data class VocabWordEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val word: String,
    val phonetic: String,
    @ColumnInfo(name = "part_of_speech")
    val partOfSpeech: String,
    val meaning: String,
    val definition: String = meaning,
    val synonyms: String = "",
    val antonyms: String = "",
    @ColumnInfo(name = "example_sentence")
    val exampleSentence: String,
    val category: String,
    val difficulty: Int = 1,
    @ColumnInfo(name = "is_learned")
    val isLearned: Boolean = false,
    @ColumnInfo(name = "is_favorite")
    val isFavorite: Boolean = false,
    @ColumnInfo(name = "last_studied_at")
    val lastStudiedAt: Long = 0L
)
