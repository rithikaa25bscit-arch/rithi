package com.flasha.app.domain.repository

import com.flasha.app.domain.model.AuthResult
import com.flasha.app.domain.model.AuthSession
import com.flasha.app.domain.model.User
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val sessionFlow: Flow<AuthSession>
    val darkModeFlow: Flow<Boolean>
    val onboardingCompletedFlow: Flow<Boolean>

    suspend fun register(
        fullName: String,
        email: String,
        password: String
    ): AuthResult<User>

    suspend fun login(
        email: String,
        password: String,
        rememberMe: Boolean
    ): AuthResult<User>

    suspend fun resetPassword(
        email: String,
        newPassword: String
    ): AuthResult<Unit>

    suspend fun continueAsGuest(displayName: String): AuthResult<User>

    suspend fun logout()
    suspend fun setDarkMode(enabled: Boolean)
    suspend fun setOnboardingCompleted(completed: Boolean)
}
