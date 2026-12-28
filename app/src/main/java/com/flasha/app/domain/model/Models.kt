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
