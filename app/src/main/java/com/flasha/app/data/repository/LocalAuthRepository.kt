package com.flasha.app.data.repository

import com.flasha.app.data.datastore.SessionPreferences
import com.flasha.app.data.local.dao.UserDao
import com.flasha.app.data.local.entity.UserEntity
import com.flasha.app.data.security.PasswordHasher
import com.flasha.app.domain.model.AuthResult
import com.flasha.app.domain.model.AuthSession
import com.flasha.app.domain.model.User
import com.flasha.app.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow

class LocalAuthRepository(
    private val userDao: UserDao,
    private val sessionPreferences: SessionPreferences
) : AuthRepository {

    override val sessionFlow: Flow<AuthSession> = sessionPreferences.sessionFlow
    override val darkModeFlow: Flow<Boolean> = sessionPreferences.darkModeFlow
    override val onboardingCompletedFlow: Flow<Boolean> = sessionPreferences.onboardingCompletedFlow

    override suspend fun register(
        fullName: String,
        email: String,
        password: String
    ): AuthResult<User> {
        val cleanName = fullName.trim()
        val cleanEmail = email.trim().lowercase()

        val existing = userDao.findByEmail(cleanEmail)
        if (existing != null) {
            return AuthResult.Error("An account with this email already exists.")
        }

        val salt = PasswordHasher.generateSalt()
        val hash = PasswordHasher.hashPassword(password, salt)

        val newId = userDao.insertUser(
            UserEntity(
                fullName = cleanName,
                email = cleanEmail,
                passwordHash = hash,
                passwordSalt = salt
            )
        )

        sessionPreferences.saveSession(
            userId = newId,
            fullName = cleanName,
            email = cleanEmail,
            rememberMe = true
        )

        return AuthResult.Success(
            User(
                id = newId,
                fullName = cleanName,
                email = cleanEmail,
                createdAt = System.currentTimeMillis()
            )
        )
    }

    override suspend fun login(
        email: String,
        password: String,
        rememberMe: Boolean
    ): AuthResult<User> {
        val cleanEmail = email.trim().lowercase()
        val user = userDao.findByEmail(cleanEmail)
            ?: return AuthResult.Error("No account found for $cleanEmail.")

        val valid = PasswordHasher.verifyPassword(
            password = password,
            salt = user.passwordSalt,
            expectedHash = user.passwordHash
        )
        if (!valid) {
            return AuthResult.Error("Incorrect password. Please try again.")
        }

        sessionPreferences.saveSession(
            userId = user.id,
            fullName = user.fullName,
            email = user.email,
            rememberMe = rememberMe
        )

        return AuthResult.Success(user.toDomain())
    }

    override suspend fun resetPassword(
        email: String,
        newPassword: String
    ): AuthResult<Unit> {
        val cleanEmail = email.trim().lowercase()
        val existing = userDao.findByEmail(cleanEmail)
            ?: return AuthResult.Error("No account found for $cleanEmail.")

        val salt = PasswordHasher.generateSalt()
        val hash = PasswordHasher.hashPassword(newPassword, salt)
        userDao.updatePassword(existing.email, hash, salt)
        return AuthResult.Success(Unit)
    }

    override suspend fun continueAsGuest(displayName: String): AuthResult<User> {
        val guestEmail = "guest@flasha.local"
        val cleanName = displayName.trim().ifBlank { "Guest Learner" }
        val existing = userDao.findByEmail(guestEmail)

        val userId = existing?.id ?: run {
            val randomSalt = PasswordHasher.generateSalt()
            val lockedHash = PasswordHasher.hashPassword(
                password = PasswordHasher.generateSalt(),
                salt = randomSalt
            )
            userDao.insertUser(
                UserEntity(
                    fullName = cleanName,
                    email = guestEmail,
                    passwordHash = lockedHash,
                    passwordSalt = randomSalt
                )
            )
        }

        sessionPreferences.saveSession(
            userId = userId,
            fullName = cleanName,
            email = "Offline guest mode",
            rememberMe = false,
            isGuest = true
        )

        return AuthResult.Success(
            User(
                id = userId,
                fullName = cleanName,
                email = "Offline guest mode",
                createdAt = existing?.createdAt ?: System.currentTimeMillis()
            )
        )
    }

    override suspend fun logout() {
        sessionPreferences.clearSession()
    }

    override suspend fun setDarkMode(enabled: Boolean) {
        sessionPreferences.setDarkMode(enabled)
    }

    override suspend fun setOnboardingCompleted(completed: Boolean) {
        sessionPreferences.setOnboardingCompleted(completed)
    }

    private fun UserEntity.toDomain(): User = User(
        id = id,
        fullName = fullName,
        email = email,
        createdAt = createdAt
    )
}
