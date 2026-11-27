package com.strength.app

import android.app.Application
import com.strength.app.di.AppContainer

class StrengthApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
