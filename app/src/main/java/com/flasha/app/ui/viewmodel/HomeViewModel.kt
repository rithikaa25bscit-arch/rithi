package com.flasha.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.flasha.app.domain.model.FlashItem
import com.flasha.app.domain.repository.AuthRepository
import com.flasha.app.domain.repository.FlashItemRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(
    private val authRepository: AuthRepository,
    private val flashItemRepository: FlashItemRepository
) : ViewModel() {

    val items: StateFlow<List<FlashItem>> = authRepository.sessionFlow
        .flatMapLatest { session ->
            val uid = session.userId
            if (session.isLoggedIn && uid != null) {
                flashItemRepository.observeItems(uid)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun addItem(userId: Long, title: String, description: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
            flashItemRepository.addItem(userId, title, description)
        }
    }

    fun toggleCompleted(item: FlashItem) {
        viewModelScope.launch {
            flashItemRepository.toggleCompleted(item.id, !item.isCompleted)
        }
    }

    fun deleteItem(itemId: Long) {
        viewModelScope.launch {
            flashItemRepository.deleteItem(itemId)
        }
    }
}
