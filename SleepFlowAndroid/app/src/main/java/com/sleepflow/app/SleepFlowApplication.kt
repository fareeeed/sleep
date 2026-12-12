package com.sleepflow.app

import android.app.Application
import com.sleepflow.app.di.AppContainer

class SleepFlowApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
