package com.flasha.app.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.flasha.app.domain.model.AuthSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.flashaDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "flasha_preferences"
)

class SessionPreferences(private val context: Context) {

    private object Keys {
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val IS_GUEST = booleanPreferencesKey("is_guest")
        val USER_ID = longPreferencesKey("user_id")
        val FULL_NAME = stringPreferencesKey("full_name")
        val EMAIL = stringPreferencesKey("email")
        val REMEMBER_ME = booleanPreferencesKey("remember_me")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val FLASHCARD_INDEX = intPreferencesKey("flashcard_index")
        val FLASHCARD_SHUFFLED = booleanPreferencesKey("flashcard_shuffled")
        val LEARNING_MODE = stringPreferencesKey("learning_mode")
        val DIFFICULTY_FILTER = intPreferencesKey("difficulty_filter")
        val LEARNING_LEVEL = stringPreferencesKey("learning_level")
        val DAILY_GOAL = intPreferencesKey("daily_goal")
        val THEME_MODE = stringPreferencesKey("theme_mode") // "system", "light", "dark"
        val TEXT_SIZE = stringPreferencesKey("text_size") // "small", "normal", "large"
        val SPEECH_SPEED = stringPreferencesKey("speech_speed") // "slow", "normal", "fast"
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
        val GOAL_REMINDER_ENABLED = booleanPreferencesKey("goal_reminder_enabled")
        val CHALLENGE_REMINDER_ENABLED = booleanPreferencesKey("challenge_reminder_enabled")
    }

    val sessionFlow: Flow<AuthSession> = context.flashaDataStore.data.map { prefs ->
        val loggedIn = prefs[Keys.IS_LOGGED_IN] ?: false
        val isGuest = prefs[Keys.IS_GUEST] ?: false
        val userId = prefs[Keys.USER_ID]
        AuthSession(
            isLoggedIn = loggedIn && (userId != null || isGuest),
            isGuest = isGuest,
            userId = userId,
            fullName = prefs[Keys.FULL_NAME].orEmpty(),
            email = prefs[Keys.EMAIL].orEmpty(),
            rememberMe = prefs[Keys.REMEMBER_ME] ?: false
        )
    }

    val darkModeFlow: Flow<Boolean> = context.flashaDataStore.data.map { prefs ->
        prefs[Keys.DARK_MODE] ?: false
    }

    val onboardingCompletedFlow: Flow<Boolean> = context.flashaDataStore.data.map { prefs ->
        prefs[Keys.ONBOARDING_COMPLETED] ?: false
    }

    val flashcardIndexFlow: Flow<Int> = context.flashaDataStore.data.map { prefs ->
        prefs[Keys.FLASHCARD_INDEX] ?: 0
    }

    val flashcardShuffledFlow: Flow<Boolean> = context.flashaDataStore.data.map { prefs ->
        prefs[Keys.FLASHCARD_SHUFFLED] ?: false
    }

    val learningModeFlow: Flow<String> = context.flashaDataStore.data.map { prefs ->
        prefs[Keys.LEARNING_MODE] ?: "all"
    }

    val difficultyFilterFlow: Flow<Int> = context.flashaDataStore.data.map { prefs ->
        prefs[Keys.DIFFICULTY_FILTER] ?: 0
    }

    val learningLevelFlow: Flow<String> = context.flashaDataStore.data.map { prefs ->
        prefs[Keys.LEARNING_LEVEL] ?: "Beginner"
    }

    val dailyGoalFlow: Flow<Int> = context.flashaDataStore.data.map { prefs ->
        prefs[Keys.DAILY_GOAL] ?: 8
    }

    val themeModeFlow: Flow<String> = context.flashaDataStore.data.map { prefs ->
        prefs[Keys.THEME_MODE] ?: "system"
    }

    val textSizeFlow: Flow<String> = context.flashaDataStore.data.map { prefs ->
        prefs[Keys.TEXT_SIZE] ?: "normal"
    }

    val speechSpeedFlow: Flow<String> = context.flashaDataStore.data.map { prefs ->
        prefs[Keys.SPEECH_SPEED] ?: "normal"
    }

    val notificationsEnabledFlow: Flow<Boolean> = context.flashaDataStore.data.map { prefs ->
        prefs[Keys.NOTIFICATIONS_ENABLED] ?: true
    }

    val reminderHourFlow: Flow<Int> = context.flashaDataStore.data.map { prefs ->
        prefs[Keys.REMINDER_HOUR] ?: 19
    }

    val reminderMinuteFlow: Flow<Int> = context.flashaDataStore.data.map { prefs ->
        prefs[Keys.REMINDER_MINUTE] ?: 0
    }

    val goalReminderEnabledFlow: Flow<Boolean> = context.flashaDataStore.data.map { prefs ->
        prefs[Keys.GOAL_REMINDER_ENABLED] ?: true
    }

    val challengeReminderEnabledFlow: Flow<Boolean> = context.flashaDataStore.data.map { prefs ->
        prefs[Keys.CHALLENGE_REMINDER_ENABLED] ?: true
    }

    suspend fun saveSession(
        userId: Long,
        fullName: String,
        email: String,
        rememberMe: Boolean,
        isGuest: Boolean = false
    ) {
        context.flashaDataStore.edit { prefs ->
            prefs[Keys.IS_LOGGED_IN] = true
            prefs[Keys.IS_GUEST] = isGuest
            prefs[Keys.USER_ID] = userId
            prefs[Keys.FULL_NAME] = fullName
            prefs[Keys.EMAIL] = email
            prefs[Keys.REMEMBER_ME] = rememberMe
        }
    }

    suspend fun clearSession() {
        context.flashaDataStore.edit { prefs ->
            val remember = prefs[Keys.REMEMBER_ME] ?: false
            val savedEmail = prefs[Keys.EMAIL].orEmpty()
            prefs[Keys.IS_LOGGED_IN] = false
            prefs[Keys.IS_GUEST] = false
            prefs.remove(Keys.USER_ID)
            prefs.remove(Keys.FULL_NAME)
            if (!remember) {
                prefs.remove(Keys.EMAIL)
            } else {
                prefs[Keys.EMAIL] = savedEmail
            }
        }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.flashaDataStore.edit { prefs ->
            prefs[Keys.DARK_MODE] = enabled
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.flashaDataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_COMPLETED] = completed
        }
    }

    suspend fun saveFlashcardProgress(index: Int, shuffled: Boolean) {
        context.flashaDataStore.edit { prefs ->
            prefs[Keys.FLASHCARD_INDEX] = index.coerceAtLeast(0)
            prefs[Keys.FLASHCARD_SHUFFLED] = shuffled
        }
    }

    suspend fun saveLearningMode(modeId: String, difficultyFilter: Int) {
        context.flashaDataStore.edit { prefs ->
            prefs[Keys.LEARNING_MODE] = modeId
            prefs[Keys.DIFFICULTY_FILTER] = difficultyFilter.coerceIn(0, 3)
            prefs[Keys.FLASHCARD_INDEX] = 0
        }
    }

    suspend fun updateProfile(fullName: String, learningLevel: String, dailyGoal: Int) {
        context.flashaDataStore.edit { prefs ->
            val cleanName = fullName.trim()
            if (cleanName.isNotBlank()) {
                prefs[Keys.FULL_NAME] = cleanName
            }
            prefs[Keys.LEARNING_LEVEL] = learningLevel.ifBlank { "Beginner" }
            prefs[Keys.DAILY_GOAL] = dailyGoal.coerceIn(1, 50)
        }
    }

    suspend fun setThemeMode(mode: String) {
        context.flashaDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode
            prefs[Keys.DARK_MODE] = mode == "dark"
        }
    }

    suspend fun setTextSize(size: String) {
        context.flashaDataStore.edit { prefs ->
            prefs[Keys.TEXT_SIZE] = size
        }
    }

    suspend fun setSpeechSpeed(speed: String) {
        context.flashaDataStore.edit { prefs ->
            prefs[Keys.SPEECH_SPEED] = speed
        }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.flashaDataStore.edit { prefs ->
            prefs[Keys.NOTIFICATIONS_ENABLED] = enabled
        }
    }

    suspend fun setDailyGoal(goal: Int) {
        context.flashaDataStore.edit { prefs ->
            prefs[Keys.DAILY_GOAL] = goal.coerceIn(1, 50)
        }
    }

    suspend fun setReminderTime(hour: Int, minute: Int) {
        context.flashaDataStore.edit { prefs ->
            prefs[Keys.REMINDER_HOUR] = hour.coerceIn(0, 23)
            prefs[Keys.REMINDER_MINUTE] = minute.coerceIn(0, 59)
        }
    }

    suspend fun setGoalReminderEnabled(enabled: Boolean) {
        context.flashaDataStore.edit { prefs ->
            prefs[Keys.GOAL_REMINDER_ENABLED] = enabled
        }
    }

    suspend fun setChallengeReminderEnabled(enabled: Boolean) {
        context.flashaDataStore.edit { prefs ->
            prefs[Keys.CHALLENGE_REMINDER_ENABLED] = enabled
        }
    }
}
