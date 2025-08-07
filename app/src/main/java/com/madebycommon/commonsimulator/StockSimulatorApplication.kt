package com.madebycommon.commonsimulator

import android.app.Application
import com.madebycommon.commonsimulator.di.AppContainer

class StockSimulatorApplication : Application() {
    lateinit var container: AppContainer
        private set
    
    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}