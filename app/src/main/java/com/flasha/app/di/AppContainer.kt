package com.flasha.app.di

import android.content.Context
import com.flasha.app.data.datastore.SessionPreferences
import com.flasha.app.data.local.FlashaDatabase
import com.flasha.app.data.repository.LocalAuthRepository
import com.flasha.app.data.repository.RoomFlashItemRepository
import com.flasha.app.domain.repository.AuthRepository
import com.flasha.app.domain.repository.FlashItemRepository

class AppContainer(context: Context) {
    private val database: FlashaDatabase = FlashaDatabase.getInstance(context)
    val sessionPreferences: SessionPreferences = SessionPreferences(context)

    val authRepository: AuthRepository = LocalAuthRepository(
        userDao = database.userDao(),
        sessionPreferences = sessionPreferences
    )

    val flashItemRepository: FlashItemRepository = RoomFlashItemRepository(
        flashItemDao = database.flashItemDao()
    )
}
