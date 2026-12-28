package com.flasha.app

import android.app.Application
import com.flasha.app.di.AppContainer

class FlashaApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
