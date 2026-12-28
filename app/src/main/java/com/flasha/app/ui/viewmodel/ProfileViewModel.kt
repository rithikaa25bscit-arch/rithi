package com.flasha.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.flasha.app.data.datastore.SessionPreferences
import com.flasha.app.domain.repository.AuthRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val authRepository: AuthRepository,
    private val sessionPreferences: SessionPreferences
) : ViewModel() {

    val darkModeEnabled: StateFlow<Boolean> = authRepository.darkModeFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = false
        )

    val learningLevel: StateFlow<String> = sessionPreferences.learningLevelFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "Beginner")

    val dailyGoal: StateFlow<Int> = sessionPreferences.dailyGoalFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 8)

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            authRepository.setDarkMode(enabled)
        }
    }

    fun updateProfile(fullName: String, level: String, goal: Int) {
        viewModelScope.launch {
            sessionPreferences.updateProfile(fullName, level, goal)
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
        }
    }
}
