package com.flasha.app.data.auth

import android.content.Context
import com.flasha.app.domain.model.AuthResult

/**
 * Detects whether Firebase is configured in this build (google-services.json + FirebaseApp).
 * When Firebase isn't configured, FLASHA gracefully falls back to its local Room + PBKDF2
 * authentication and offline guest access.
 */
object FirebaseAuthConfig {

    private const val GOOGLE_APP_ID_RES = "google_app_id"

    fun isConfigured(context: Context): Boolean {
        val resId = context.resources.getIdentifier(
            GOOGLE_APP_ID_RES,
            "string",
            context.packageName
        )
        return resId != 0
    }

    /**
     * Hook for delegating email/password operations to FirebaseAuth once the
     * `com.google.firebase:firebase-auth` dependency and `google-services.json` are added.
     */
    fun statusSummary(context: Context): String {
        return if (isConfigured(context)) {
            "Firebase Authentication configured"
        } else {
            "Offline local auth active (add google-services.json to enable Firebase)"
        }
    }

    suspend fun sendPasswordResetIfConfigured(
        context: Context,
        email: String
    ): AuthResult<Unit>? {
        if (!isConfigured(context)) return null
        // When Firebase Auth SDK is added, replace this stub with FirebaseAuth.getInstance()
        // .sendPasswordResetEmail(email).await().
        return AuthResult.Error("Firebase SDK dependency is not yet enabled in Gradle.")
    }
}
