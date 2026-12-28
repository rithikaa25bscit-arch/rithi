package com.flasha.app.data.repository

import com.flasha.app.data.local.dao.FlashItemDao
import com.flasha.app.data.local.entity.FlashItemEntity
import com.flasha.app.domain.model.FlashItem
import com.flasha.app.domain.repository.FlashItemRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomFlashItemRepository(
    private val flashItemDao: FlashItemDao
) : FlashItemRepository {

    override fun observeItems(userId: Long): Flow<List<FlashItem>> {
        return flashItemDao.observeForUser(userId).map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun addItem(userId: Long, title: String, description: String): Long {
        return flashItemDao.insert(
            FlashItemEntity(
                userId = userId,
                title = title.trim(),
                description = description.trim()
            )
        )
    }

    override suspend fun toggleCompleted(itemId: Long, completed: Boolean) {
        flashItemDao.setCompleted(itemId, completed)
    }

    override suspend fun deleteItem(itemId: Long) {
        flashItemDao.deleteById(itemId)
    }

    private fun FlashItemEntity.toDomain(): FlashItem = FlashItem(
        id = id,
        userId = userId,
        title = title,
        description = description,
        isCompleted = isCompleted,
        createdAt = createdAt
    )
}
