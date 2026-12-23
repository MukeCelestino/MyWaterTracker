package com.example.mywatertracker

import android.app.Application
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class WaterApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        Volume.loadUnit(this)
    }

    val db by lazy { AppDatabase.getInstance(this) }

    /** Outlives any single activity, so writes finish even if the screen closes. */
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
}
