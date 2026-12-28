package com.flasha.app

import com.flasha.app.data.security.PasswordHasher
import com.flasha.app.domain.model.CategoryProgress
import com.flasha.app.domain.model.LearningMode
import com.flasha.app.domain.model.VocabWord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FlashaCoreTest {

    @Test
    fun passwordHasherNeverStoresPlaintextAndVerifiesProperly() {
        val salt = PasswordHasher.generateSalt()
        val password = "StrongPassword123!"
        val hash = PasswordHasher.hashPassword(password, salt)

        assertNotEquals(password, hash)
        assertTrue(PasswordHasher.verifyPassword(password, salt, hash))
        assertFalse(PasswordHasher.verifyPassword("WrongPassword", salt, hash))
    }

    @Test
    fun passwordHasherUsesUniqueSalts() {
        val saltA = PasswordHasher.generateSalt()
        val saltB = PasswordHasher.generateSalt()
        val hashA = PasswordHasher.hashPassword("SamePass", saltA)
        val hashB = PasswordHasher.hashPassword("SamePass", saltB)

        assertNotEquals(saltA, saltB)
        assertNotEquals(hashA, hashB)
    }

    @Test
    fun categoryProgressHandlesZeroTotalSafely() {
        val empty = CategoryProgress(name = "Empty", totalCount = 0, learnedCount = 0)
        assertEquals(0f, empty.progressFraction, 0.0001f)

        val half = CategoryProgress(name = "Business", totalCount = 4, learnedCount = 2)
        assertEquals(0.5f, half.progressFraction, 0.0001f)
    }

    @Test
    fun vocabWordSplitsSynonymsAndAntonymsCleanly() {
        val word = VocabWord(
            id = 1L,
            word = "Eloquent",
            phonetic = "/ˈel.ə.kwənt/",
            partOfSpeech = "Adjective",
            meaning = "Fluent and persuasive.",
            synonyms = " Articulate , Graceful ,  ",
            antonyms = "",
            exampleSentence = "She gave an eloquent speech.",
            category = "Communication",
            difficulty = 2,
            isLearned = false,
            isFavorite = false,
            lastStudiedAt = 0L
        )
        assertEquals(listOf("Articulate", "Graceful"), word.synonymList)
        assertEquals(emptyList<String>(), word.antonymList)
    }

    @Test
    fun learningModeFromIdFallsBackToAll() {
        assertEquals(LearningMode.BEGINNER, LearningMode.fromId("beginner"))
        assertEquals(LearningMode.DAILY_VOCABULARY, LearningMode.fromId("daily"))
        assertEquals(LearningMode.ALL, LearningMode.fromId("non_existent_mode"))
    }
}
