package com.flasha.app.domain.repository

import com.flasha.app.domain.model.FlashItem
import kotlinx.coroutines.flow.Flow

interface FlashItemRepository {
    fun observeItems(userId: Long): Flow<List<FlashItem>>
    suspend fun addItem(userId: Long, title: String, description: String): Long
    suspend fun toggleCompleted(itemId: Long, completed: Boolean)
    suspend fun deleteItem(itemId: Long)
}
