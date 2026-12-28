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

enum class LearningMode(
    val id: String,
    val title: String,
    val subtitle: String
) {
    ALL("all", "All Words", "Browse the entire vocabulary deck"),
    BEGINNER("beginner", "Beginner", "Core everyday words to start strong"),
    INTERMEDIATE("intermediate", "Intermediate", "Build fluency and precision"),
    ADVANCED("advanced", "Advanced", "High-impact expressive vocabulary"),
    DAILY_VOCABULARY("daily", "Daily Vocabulary", "Curated words picked for today"),
    REVISION("revision", "Revision", "Review words you've already learned"),
    RANDOM_WORD("random", "Random Word", "Surprise shuffle for active recall");

    companion object {
        fun fromId(id: String): LearningMode =
            entries.find { it.id == id } ?: ALL
    }
}
