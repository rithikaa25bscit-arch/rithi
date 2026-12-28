package com.flasha.app.domain.model

data class User(
    val id: Long,
    val fullName: String,
    val email: String,
    val createdAt: Long
)

data class AuthSession(
    val isLoggedIn: Boolean = false,
    val isGuest: Boolean = false,
    val userId: Long? = null,
    val fullName: String = "",
    val email: String = "",
    val rememberMe: Boolean = false
)

data class FlashItem(
    val id: Long,
    val userId: Long,
    val title: String,
    val description: String,
    val isCompleted: Boolean,
    val createdAt: Long
)

sealed interface AuthResult<out T> {
    data class Success<T>(val data: T) : AuthResult<T>
    data class Error(val message: String) : AuthResult<Nothing>
}

data class VocabWord(
    val id: Long,
    val word: String,
    val phonetic: String,
    val partOfSpeech: String,
    val meaning: String,
    val definition: String = meaning,
    val synonyms: String = "",
    val antonyms: String = "",
    val exampleSentence: String,
    val category: String,
    val difficulty: Int,
    val isLearned: Boolean,
    val isFavorite: Boolean,
    val lastStudiedAt: Long
) {
    val synonymList: List<String>
        get() = synonyms.split(",").map { it.trim() }.filter { it.isNotBlank() }

    val antonymList: List<String>
        get() = antonyms.split(",").map { it.trim() }.filter { it.isNotBlank() }
}

data class CategoryProgress(
    val name: String,
    val totalCount: Int,
    val learnedCount: Int
) {
    val progressFraction: Float
        get() = if (totalCount == 0) 0f else learnedCount.toFloat() / totalCount.toFloat()
}

data class DailyChallenge(
    val word: VocabWord,
    val options: List<String>,
    val correctMeaning: String
)
