package com.dualspace.app.core

import android.app.Application
import com.dualspace.app.BuildConfig
import com.dualspace.app.core.util.FileLoggingTree
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber

@HiltAndroidApp
class DualSpaceApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        }
        Timber.plant(FileLoggingTree(applicationContext))
        Timber.d("DualSpaceApplication initialized")
    }
}
