package com.flasha.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.flasha.app.data.datastore.SessionPreferences
import com.flasha.app.data.local.dao.SearchHistoryDao
import com.flasha.app.data.local.dao.VocabDao
import com.flasha.app.domain.repository.AuthRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val authRepository: AuthRepository,
    private val sessionPreferences: SessionPreferences,
    private val vocabDao: VocabDao,
    private val searchHistoryDao: SearchHistoryDao
) : ViewModel() {

    val darkModeEnabled: StateFlow<Boolean> = authRepository.darkModeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    val themeMode: StateFlow<String> = sessionPreferences.themeModeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "system")

    val textSize: StateFlow<String> = sessionPreferences.textSizeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "normal")

    val speechSpeed: StateFlow<String> = sessionPreferences.speechSpeedFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "normal")

    val notificationsEnabled: StateFlow<Boolean> = sessionPreferences.notificationsEnabledFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), true)

    val reminderHour: StateFlow<Int> = sessionPreferences.reminderHourFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 19)

    val reminderMinute: StateFlow<Int> = sessionPreferences.reminderMinuteFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    val goalReminderEnabled: StateFlow<Boolean> = sessionPreferences.goalReminderEnabledFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), true)

    val challengeReminderEnabled: StateFlow<Boolean> = sessionPreferences.challengeReminderEnabledFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), true)

    val learningLevel: StateFlow<String> = sessionPreferences.learningLevelFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "Beginner")

    val dailyGoal: StateFlow<Int> = sessionPreferences.dailyGoalFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 8)

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            sessionPreferences.setThemeMode(if (enabled) "dark" else "light")
        }
    }

    fun setThemeMode(mode: String) {
        viewModelScope.launch {
            sessionPreferences.setThemeMode(mode)
        }
    }

    fun setTextSize(size: String) {
        viewModelScope.launch {
            sessionPreferences.setTextSize(size)
        }
    }

    fun setSpeechSpeed(speed: String) {
        viewModelScope.launch {
            sessionPreferences.setSpeechSpeed(speed)
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            sessionPreferences.setNotificationsEnabled(enabled)
        }
    }

    fun setDailyGoal(goal: Int) {
        viewModelScope.launch {
            sessionPreferences.setDailyGoal(goal)
        }
    }

    fun setReminderTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            sessionPreferences.setReminderTime(hour, minute)
        }
    }

    fun setGoalReminderEnabled(enabled: Boolean) {
        viewModelScope.launch {
            sessionPreferences.setGoalReminderEnabled(enabled)
        }
    }

    fun setChallengeReminderEnabled(enabled: Boolean) {
        viewModelScope.launch {
            sessionPreferences.setChallengeReminderEnabled(enabled)
        }
    }

    fun updateProfile(fullName: String, level: String, goal: Int) {
        viewModelScope.launch {
            sessionPreferences.updateProfile(fullName, level, goal)
        }
    }

    fun clearSearchHistory() {
        viewModelScope.launch {
            searchHistoryDao.clearAll()
        }
    }

    fun resetProgress() {
        viewModelScope.launch {
            vocabDao.resetAllProgress()
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
        }
    }
}
